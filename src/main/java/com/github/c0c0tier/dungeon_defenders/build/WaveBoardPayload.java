package com.github.c0c0tier.dungeon_defenders.build;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.network.SpawnerConfigPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * Serveur → client : tout ce qu'il faut au tableau des vagues de l'éditeur. Les spawners de la map (nom, plage de
 * vagues, composition), le nombre de vagues, le multiplicateur réel de chaque vague (difficulté choisie et montée par
 * vague : ce que la partie ferait sortir), et un plan vu de dessus de la zone, une couleur de carte par case.
 */
public record WaveBoardPayload(int waveCount, List<Float> multipliers, List<Spawner> spawners, List<BlockPos> crystals,
                               int originX, int originZ, int cell, int columns, int rows, byte[] colors)
        implements CustomPacketPayload {

    /** Un spawner : sa position, son nom, et ses réglages (ceux de {@link SpawnerConfigPayload}). */
    public record Spawner(BlockPos pos, String name, int interval, int radius, int start, int end, int step,
                          List<SpawnerConfigPayload.Entry> entries) {
        private static final StreamCodec<RegistryFriendlyByteBuf, Spawner> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Spawner::pos,
                ByteBufCodecs.stringUtf8(48), Spawner::name,
                ByteBufCodecs.VAR_INT, Spawner::interval,
                ByteBufCodecs.VAR_INT, Spawner::radius,
                ByteBufCodecs.VAR_INT, Spawner::start,
                ByteBufCodecs.VAR_INT, Spawner::end,
                ByteBufCodecs.VAR_INT, Spawner::step,
                SpawnerConfigPayload.Entry.STREAM_CODEC.apply(ByteBufCodecs.list()), Spawner::entries,
                Spawner::new);
    }

    public static final CustomPacketPayload.Type<WaveBoardPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "wave_board"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WaveBoardPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, WaveBoardPayload::waveCount,
            ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list()), WaveBoardPayload::multipliers,
            Spawner.STREAM_CODEC.apply(ByteBufCodecs.list()), WaveBoardPayload::spawners,
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()), WaveBoardPayload::crystals,
            ByteBufCodecs.VAR_INT, WaveBoardPayload::originX,
            ByteBufCodecs.VAR_INT, WaveBoardPayload::originZ,
            ByteBufCodecs.VAR_INT, WaveBoardPayload::cell,
            ByteBufCodecs.VAR_INT, WaveBoardPayload::columns,
            ByteBufCodecs.VAR_INT, WaveBoardPayload::rows,
            ByteBufCodecs.BYTE_ARRAY, WaveBoardPayload::colors,
            WaveBoardPayload::new);

    @Override
    public Type<WaveBoardPayload> type() {
        return TYPE;
    }
}
