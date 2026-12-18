package com.github.c0c0tier.dungeon_defenders.network;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

// Serveur → client à la connexion d'un joueur qui peut modéliser des maps : ouvre le menu de départ (Jouer / Modéliser
// des maps). Aucun champ ; le handler vit côté client uniquement (DungeonDefendersModClient).
public record OpenStartMenuPayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OpenStartMenuPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "open_start_menu"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenStartMenuPayload> STREAM_CODEC =
            StreamCodec.unit(new OpenStartMenuPayload());

    @Override
    public Type<OpenStartMenuPayload> type() {
        return TYPE;
    }
}
