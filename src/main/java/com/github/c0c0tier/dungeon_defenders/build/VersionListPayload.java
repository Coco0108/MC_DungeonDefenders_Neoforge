package com.github.c0c0tier.dungeon_defenders.build;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;

/** Serveur → client : les versions gardées de la map en cours d'édition, la plus récente d'abord. */
public record VersionListPayload(List<Version> versions) implements CustomPacketPayload {

    /** {@code file} : le nom du fichier (ce qu'on renvoie pour restaurer) ; {@code stamp} : « 20261223-141500 » ; {@code reason} : auto, manuel, avant. */
    public record Version(String file, String stamp, String reason) {
        private static final StreamCodec<RegistryFriendlyByteBuf, Version> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Version::file,
                ByteBufCodecs.STRING_UTF8, Version::stamp,
                ByteBufCodecs.STRING_UTF8, Version::reason,
                Version::new);
    }

    public static final CustomPacketPayload.Type<VersionListPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(DungeonDefendersMod.MODID, "version_list"));

    public static final StreamCodec<RegistryFriendlyByteBuf, VersionListPayload> STREAM_CODEC =
            Version.STREAM_CODEC.apply(ByteBufCodecs.list()).map(VersionListPayload::new, VersionListPayload::versions);

    @Override
    public Type<VersionListPayload> type() {
        return TYPE;
    }
}
