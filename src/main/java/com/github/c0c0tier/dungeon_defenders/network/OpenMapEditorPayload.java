package com.github.c0c0tier.dungeon_defenders.network;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.init.MapDefinition;
import net.minecraft.network.codec.ByteBufCodecs;

import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

// Serveur → client : ouvre (ou rafraîchit) l'interface de l'éditeur, avec la liste des maps (la découverte ne se fait que
// côté serveur, comme pour OpenMapSelectionPayload) et la map actuellement posée ("" dans le vide).
public record OpenMapEditorPayload(List<MapDefinition> maps, String currentMap) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OpenMapEditorPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "open_map_editor"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenMapEditorPayload> STREAM_CODEC = StreamCodec.composite(
            MapDefinition.STREAM_CODEC.apply(ByteBufCodecs.list()), OpenMapEditorPayload::maps,
            ByteBufCodecs.stringUtf8(256), OpenMapEditorPayload::currentMap,
            OpenMapEditorPayload::new);

    @Override
    public Type<OpenMapEditorPayload> type() {
        return TYPE;
    }
}
