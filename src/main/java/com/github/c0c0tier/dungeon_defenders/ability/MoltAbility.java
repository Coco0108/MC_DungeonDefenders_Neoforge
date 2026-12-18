package com.github.c0c0tier.dungeon_defenders.ability;

import com.github.c0c0tier.dungeon_defenders.block.entity.MoltShellBlockEntity;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.github.c0c0tier.dungeon_defenders.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// Sort 2 de la Résinière (Ambreval) : « Mue ». Elle laisse sa carapace là où elle est : les monstres alentour la
// prennent pour cible avant tout le reste (le palier de provocation, voir AiAttackTarget), pendant qu'elle repart plus
// vite (Vitesse II). Maintenu : la carapace tient tant que la touche l'est, 5 s au plus, puis se brise. Une mue par
// pression.
//
// Toutes les valeurs sont des valeurs de test, à ajuster en jeu.
public final class MoltAbility implements ChannelAbility {

    public static final MoltAbility INSTANCE = new MoltAbility();

    private static final int MANA_COST_PER_TICK = 1;
    private static final int MAX_TICKS = 100;
    private static final int EFFECT_DURATION_TICKS = 5;

    /** Le dernier tick de canalisation de chaque joueur, et le tick où sa mue en cours a commencé. */
    private final Map<UUID, long[]> channels = new HashMap<>();

    private MoltAbility() {
    }

    @Override
    public Component displayName() {
        return Component.translatable("dungeon_defenders.ability.molt");
    }

    @Override
    public Item icon() {
        return Items.HONEYCOMB;
    }

    @Override
    public int manaCostPerTick() {
        return MANA_COST_PER_TICK;
    }

    @Override
    public boolean canContinue(ServerPlayer player, @Nullable BlockPos target) {
        if (player.getData(ModAttachments.MANA) < MANA_COST_PER_TICK) {
            return false;
        }
        long now = player.level().getGameTime();
        long[] channel = this.channels.get(player.getUUID());
        // Même pression que le tick précédent, et la mue a fait son temps : on s'arrête jusqu'à la prochaine pression.
        boolean continuing = channel != null && now - channel[0] <= 2;
        return !continuing || now - channel[1] < MAX_TICKS;
    }

    @Override
    public void applyTick(ServerPlayer player, @Nullable BlockPos target) {
        ServerLevel level = player.level();
        long now = level.getGameTime();
        long[] channel = this.channels.get(player.getUUID());
        if (channel == null || now - channel[0] > 2) {
            channel = new long[] {now, now};
            this.channels.put(player.getUUID(), channel);
            BlockPos at = player.blockPosition();
            if (level.getBlockState(at).canBeReplaced()) {
                level.setBlock(at, ModBlocks.MOLT_SHELL.get().defaultBlockState(), Block.UPDATE_ALL);
                level.playSound(null, at, SoundEvents.ARMADILLO_SCUTE_DROP, SoundSource.PLAYERS, 1.0F, 0.8F);
            }
            if (level.getBlockEntity(at) instanceof MoltShellBlockEntity shell) {
                shell.start(player.getUUID(), now + MAX_TICKS);
            }
        }
        channel[0] = now;
        MoltShellBlockEntity.keepAlive(level, player.getUUID(), now + EFFECT_DURATION_TICKS);
        player.setData(ModAttachments.MANA, player.getData(ModAttachments.MANA) - MANA_COST_PER_TICK);
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, EFFECT_DURATION_TICKS, 1), null);
    }
}
