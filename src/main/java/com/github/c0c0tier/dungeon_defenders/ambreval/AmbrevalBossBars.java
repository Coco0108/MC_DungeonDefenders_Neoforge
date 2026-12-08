package com.github.c0c0tier.dungeon_defenders.ambreval;

import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Les barres de boss (en haut de l'écran) des boss en vie : une par boss, montrée à tous les joueurs du monde (une
 * seule partie à la fois). Mise à jour par le goal du boss, retirée quand il quitte le monde (mort, nettoyage).
 */
public final class AmbrevalBossBars {

    private static final Map<UUID, ServerBossEvent> BARS = new HashMap<>();

    private AmbrevalBossBars() {
    }

    public static void update(ServerLevel level, LivingEntity boss) {
        ServerBossEvent bar = BARS.computeIfAbsent(boss.getUUID(), id -> new ServerBossEvent(id, boss.getDisplayName(),
                BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10));
        bar.setProgress(Math.clamp(boss.getHealth() / boss.getMaxHealth(), 0.0F, 1.0F));
        for (ServerPlayer player : level.players()) {
            bar.addPlayer(player);
        }
    }

    public static void remove(UUID boss) {
        ServerBossEvent bar = BARS.remove(boss);
        if (bar != null) {
            bar.removeAllPlayers();
        }
    }
}
