package com.github.c0c0tier.dungeon_defenders;

import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.Set;

/**
 * Les règles de l'éditeur de maps, partagées par le serveur (qui les applique) et le client (qui grise les boutons) :
 * les maps de campagne se reprennent comme base, jamais on n'y enregistre ; une nouvelle map va dans le pack
 * {@value MapShare#DEFAULT_PACK}. Aucune classe cliente ici : le serveur dédié charge ce fichier.
 */
public final class MapEditorRules {

    /** Les packs de campagne : en lecture seule pour l'éditeur (base seulement). */
    private static final Set<String> CAMPAIGN_PACKS = Set.of(DungeonDefendersMod.MODID, "dungeon_defenders_ambreval");

    public static final int MAX_NAME_LENGTH = 40;

    private MapEditorRules() {
    }

    public static boolean isCampaign(Identifier structureId) {
        return CAMPAIGN_PACKS.contains(structureId.getNamespace());
    }

    /**
     * L'identifiant d'une map à partir du nom tapé : minuscules, chiffres et tirets bas ({@code Mon château} devient
     * {@code mes_maps:map/mon_chateau}), ou null si rien d'utilisable.
     */
    public static @Nullable Identifier userMapId(String typed) {
        String slug = java.text.Normalizer.normalize(typed.strip().toLowerCase(Locale.ROOT), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        if (slug.length() > MAX_NAME_LENGTH) {
            slug = slug.substring(0, MAX_NAME_LENGTH).replaceAll("_+$", "");
        }
        return slug.isEmpty() ? null : Identifier.fromNamespaceAndPath(MapShare.DEFAULT_PACK, "map/" + slug);
    }
}
