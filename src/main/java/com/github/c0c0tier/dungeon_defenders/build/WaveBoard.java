package com.github.c0c0tier.dungeon_defenders.build;

import com.github.c0c0tier.dungeon_defenders.MapEditor;
import com.github.c0c0tier.dungeon_defenders.MapInstance;
import com.github.c0c0tier.dungeon_defenders.AreaScan;
import com.github.c0c0tier.dungeon_defenders.block.entity.EterniaCrystalBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.MapConfigBlockEntity;
import com.github.c0c0tier.dungeon_defenders.block.entity.SpawnerBlockEntity;
import com.github.c0c0tier.dungeon_defenders.init.BalanceValue;
import com.github.c0c0tier.dungeon_defenders.init.GameBalance;
import com.github.c0c0tier.dungeon_defenders.init.GameDifficulty;
import com.github.c0c0tier.dungeon_defenders.init.MapDefinition;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.github.c0c0tier.dungeon_defenders.network.SpawnerConfigPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Le tableau des vagues de l'éditeur : réunit les spawners de la map en cours, le nombre de vagues, ce que la
 * difficulté choisie ferait sortir à chaque vague, et un plan vu de dessus pour les situer. Lecture seule : les
 * réglages d'un spawner passent toujours par {@code SpawnerConfigPayload}, revérifié par le serveur.
 */
public final class WaveBoard {

    /** Cases du plan dans la plus grande direction : au-delà, une case couvre plusieurs blocs. */
    private static final int MAX_CELLS = 128;

    private WaveBoard() {
    }

    public static void send(ServerPlayer player) {
        player.connection.send(collect(player.level().getServer().overworld()).toVanillaClientbound());
    }

    static WaveBoardPayload collect(ServerLevel level) {
        Vec3i size = new Vec3i(level.getData(ModAttachments.PLAYFIELD_SIZE_X), level.getData(ModAttachments.PLAYFIELD_SIZE_Y),
                level.getData(ModAttachments.PLAYFIELD_SIZE_Z));
        boolean placed = !level.getData(ModAttachments.CURRENT_MAP).isEmpty() && size.getX() > 0;
        BlockPos origin;
        if (placed) {
            origin = MapInstance.originOf(size);
        } else {
            int r = MapInstance.EDITOR_BLANK_RADIUS;
            origin = MapInstance.MAP_POS.offset(-r, -10, -r);
            size = new Vec3i(2 * r + 1, 130, 2 * r + 1);
        }
        int margin = MapInstance.EDIT_MARGIN;
        BlockPos min = origin.offset(-margin, -margin, -margin);
        BlockPos max = origin.offset(size).offset(margin - 1, margin - 1, margin - 1);

        List<WaveBoardPayload.Spawner> spawners = new ArrayList<>();
        List<BlockPos> crystals = new ArrayList<>();
        int waves = MapDefinition.DEFAULT_WAVE_COUNT;
        for (BlockEntity entity : AreaScan.blockEntities(level, min, max)) {
            if (entity instanceof SpawnerBlockEntity spawner) {
                List<SpawnerConfigPayload.Entry> entries = new ArrayList<>();
                spawner.getEntries().forEach(e -> entries.add(new SpawnerConfigPayload.Entry(e.enemy(), e.baseCount())));
                spawners.add(new WaveBoardPayload.Spawner(spawner.getBlockPos(), spawner.getSpawnerName(),
                        spawner.getIntervalTicks(), spawner.getSpawnRadius(), spawner.getWaveStart(), spawner.getWaveEnd(),
                        spawner.getWaveStep(), entries));
            } else if (entity instanceof MapConfigBlockEntity config) {
                waves = config.getWaveCount();
            } else if (entity instanceof EterniaCrystalBlockEntity) {
                crystals.add(entity.getBlockPos());
            }
        }
        // Un ordre stable (du nord-ouest au sud-est) : le tableau ne se mélange pas d'une ouverture à l'autre.
        spawners.sort(Comparator.comparingInt((WaveBoardPayload.Spawner s) -> s.pos().getZ()).thenComparingInt(s -> s.pos().getX())
                .thenComparingInt(s -> s.pos().getY()));

        List<Float> multipliers = new ArrayList<>();
        double difficulty = GameDifficulty.values()[level.getData(ModAttachments.DIFFICULTY)].multiplier(false);
        double perWave = GameBalance.get(BalanceValue.PER_WAVE_INCREASE, false);
        for (int wave = 1; wave <= waves; wave++) {
            multipliers.add((float) (difficulty * (1.0D + Math.max(0, wave - 1) * perWave)));
        }

        int cell = Math.max(1, (Math.max(size.getX(), size.getZ()) + MAX_CELLS - 1) / MAX_CELLS);
        int columns = (size.getX() + cell - 1) / cell;
        int rows = (size.getZ() + cell - 1) / cell;
        byte[] colors = new byte[columns * rows];
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                colors[row * columns + column] = (byte) sample(level, origin.getX() + column * cell + cell / 2,
                        origin.getZ() + row * cell + cell / 2);
            }
        }
        return new WaveBoardPayload(waves, multipliers, spawners, crystals, origin.getX(), origin.getZ(), cell, columns, rows, colors);
    }

    /** La couleur de carte du bloc le plus haut de la colonne, un peu éclaircie ou assombrie selon la pente vers le nord. */
    private static int sample(ServerLevel level, int x, int z) {
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
        if (top <= level.getMinY()) {
            return 0;
        }
        BlockPos pos = new BlockPos(x, top, z);
        BlockState state = level.getBlockState(pos);
        MapColor color = state.getMapColor(level, pos);
        if (color == MapColor.NONE) {
            return 0;
        }
        int north = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z - 1) - 1;
        MapColor.Brightness brightness = north > top ? MapColor.Brightness.LOW : north < top ? MapColor.Brightness.HIGH : MapColor.Brightness.NORMAL;
        return color.getPackedId(brightness) & 0xFF;
    }
}
