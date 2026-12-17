package com.github.c0c0tier.dungeon_defenders.build;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Serveur → client : les deux coins de la sélection, pour en dessiner le contour. */
public record BuildSelectionPayload(BlockPos first, BlockPos second) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<BuildSelectionPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "build_selection"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BuildSelectionPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BuildSelectionPayload::first,
            BlockPos.STREAM_CODEC, BuildSelectionPayload::second,
            BuildSelectionPayload::new);

    @Override
    public Type<BuildSelectionPayload> type() {
        return TYPE;
    }
}
