package com.github.c0c0tier.dungeon_defenders.network;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import com.github.c0c0tier.dungeon_defenders.MapEditor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

// Client → serveur : une action de l'interface de l'éditeur (voir MapEditor.Action). L'argument est l'identifiant
// d'une map (LOAD_BASE) ou le nom tapé (SAVE_AS). Tout est revérifié côté serveur.
public record MapEditorActionPayload(MapEditor.Action action, String argument) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MapEditorActionPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "map_editor_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MapEditorActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.idMapper(index -> MapEditor.Action.values()[index], MapEditor.Action::ordinal), MapEditorActionPayload::action,
            ByteBufCodecs.stringUtf8(256), MapEditorActionPayload::argument,
            MapEditorActionPayload::new);

    @Override
    public Type<MapEditorActionPayload> type() {
        return TYPE;
    }
}
