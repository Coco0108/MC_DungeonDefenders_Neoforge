package com.github.c0c0tier.dungeon_defenders.build;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;

/** Serveur → client : le contenu de la bibliothèque de morceaux, pour l'onglet des menus. */
public record PieceListPayload(List<Piece> pieces) implements CustomPacketPayload {

    /** Un morceau : son identifiant, sa taille, et s'il est livré avec le mod (verrouillé). */
    public record Piece(String id, int x, int y, int z, boolean locked) {
        private static final StreamCodec<RegistryFriendlyByteBuf, Piece> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Piece::id,
                ByteBufCodecs.VAR_INT, Piece::x,
                ByteBufCodecs.VAR_INT, Piece::y,
                ByteBufCodecs.VAR_INT, Piece::z,
                ByteBufCodecs.BOOL, Piece::locked,
                Piece::new);
    }

    public static final CustomPacketPayload.Type<PieceListPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "piece_list"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PieceListPayload> STREAM_CODEC =
            Piece.STREAM_CODEC.apply(ByteBufCodecs.list()).map(PieceListPayload::new, PieceListPayload::pieces);

    @Override
    public Type<PieceListPayload> type() {
        return TYPE;
    }
}
