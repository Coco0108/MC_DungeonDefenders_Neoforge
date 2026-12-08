package com.github.c0c0tier.dungeon_defenders.ability;

import com.github.c0c0tier.dungeon_defenders.ambreval.AmberFreeze;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Sort 1 de la Résinière (Ambreval) : « Coulée d'ambre ». Une gerbe d'ambre devant elle : tous les monstres dans un cône
// de 7 blocs sont figés 3 s (ni pas ni coup), sauf les boss. Pas de dégâts : il prépare le terrain aux tours.
//
// Toutes les valeurs sont des valeurs de test, à ajuster en jeu.
public final class AmberFlowAbility implements BurstAbility {

    public static final AmberFlowAbility INSTANCE = new AmberFlowAbility();

    private static final int MANA_COST = 50;
    private static final int COOLDOWN_TICKS = 240;
    private static final double RANGE = 7.0D;
    private static final double HALF_ANGLE_COS = Math.cos(Math.toRadians(35.0D));
    private static final int FREEZE_TICKS = 60;

    private AmberFlowAbility() {
    }

    @Override
    public Component displayName() {
        return Component.translatable("dungeon_defenders.ability.amber_flow");
    }

    @Override
    public Item icon() {
        return Items.HONEY_BOTTLE;
    }

    @Override
    public int manaCost() {
        return MANA_COST;
    }

    @Override
    public int cooldownTicks() {
        return COOLDOWN_TICKS;
    }

    @Override
    public void activate(ServerPlayer player) {
        ServerLevel level = player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().multiply(1, 0, 1).normalize();
        level.playSound(null, player.blockPosition(), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.PLAYERS, 1.0F, 0.6F);
        for (int i = 1; i <= 7; i++) {
            Vec3 at = eye.add(look.scale(i)).subtract(0, 0.8D, 0);
            level.sendParticles(ParticleTypes.DRIPPING_HONEY, at.x, at.y, at.z, 6, i * 0.15D, 0.2D, i * 0.15D, 0.0D);
        }
        for (Monster monster : level.getEntitiesOfClass(Monster.class, new AABB(player.blockPosition()).inflate(RANGE))) {
            Vec3 to = monster.position().subtract(player.position()).multiply(1, 0, 1);
            double distance = to.length();
            if (distance <= RANGE && (distance < 1.0D || to.normalize().dot(look) >= HALF_ANGLE_COS)) {
                AmberFreeze.freeze(monster, FREEZE_TICKS);
            }
        }
    }
}
