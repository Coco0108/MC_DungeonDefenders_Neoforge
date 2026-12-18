package com.github.c0c0tier.dungeon_defenders.network;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

// Client → serveur : « Modéliser des maps » dans le menu de départ. Le serveur revérifie les droits (MapEditor#enter).
public record EnterEditorPayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<EnterEditorPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "enter_editor"));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnterEditorPayload> STREAM_CODEC =
            StreamCodec.unit(new EnterEditorPayload());

    @Override
    public Type<EnterEditorPayload> type() {
        return TYPE;
    }
}
