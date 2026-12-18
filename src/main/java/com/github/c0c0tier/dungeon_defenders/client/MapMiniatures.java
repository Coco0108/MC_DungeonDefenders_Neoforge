package com.github.c0c0tier.dungeon_defenders.client;

import com.github.c0c0tier.dungeon_defenders.MapInstance;
import com.github.c0c0tier.dungeon_defenders.init.MapDefinition;
import com.github.c0c0tier.dungeon_defenders.init.ModAttachments;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// Minimap de la map en cours : l'image « terrain seul » et le repère fournis par l'Atelier
// (textures/gui/minimaps/<id>.png et textures/gui/maps/<id>.json, voir doc/ATELIER.md). Les maps
// créées en jeu n'en ont pas : le minimap s'efface alors. Résultat mémorisé par map (y compris l'absence).
public final class MapMiniatures {

    /** Taille de l'image de la minimap, en pixels. */
    public static final int IMAGE = 256;

    private static final Map<String, Optional<Frame>> CACHE = new HashMap<>();

    private MapMiniatures() {
    }

    /** Repère de l'image : 1 bloc = scale pixels, décalé de (offsetX, offsetZ) ; structure = taille en blocs (x, z). */
    public record Frame(Identifier texture, double scale, double offsetX, double offsetZ, int sizeX, int sizeZ) {

        /** Position dans l'image (0..256) d'un point du monde. */
        public double pixelX(double worldX) {
            return this.offsetX + (worldX - originX()) * this.scale;
        }

        public double pixelZ(double worldZ) {
            return this.offsetZ + (worldZ - originZ()) * this.scale;
        }

        // Même formule que MapInstance#originOf : la structure est centrée sur MAP_POS.
        private double originX() {
            return MapInstance.MAP_POS.getX() - this.sizeX / 2;
        }

        private double originZ() {
            return MapInstance.MAP_POS.getZ() - this.sizeZ / 2;
        }
    }

    /** Le repère de la map en cours, ou {@code null} à la taverne ou si la map n'a pas de minimap. */
    public static @Nullable Frame current(ClientLevel level) {
        String key = level.getData(ModAttachments.CURRENT_MAP);
        if (key.isEmpty()) {
            return null;
        }
        return CACHE.computeIfAbsent(key, MapMiniatures::load).orElse(null);
    }

    /** À vider quand les ressources se rechargent. */
    public static void clear() {
        CACHE.clear();
    }

    private static Optional<Frame> load(String key) {
        Identifier structure = Identifier.tryParse(key);
        if (structure == null || !MapDefinition.isMapStructure(structure)) {
            return Optional.empty();
        }
        String id = structure.getPath().substring(MapDefinition.STRUCTURE_PREFIX.length());
        Identifier json = Identifier.fromNamespaceAndPath(structure.getNamespace(), "textures/gui/maps/" + id + ".json");
        Identifier png = Identifier.fromNamespaceAndPath(structure.getNamespace(), "textures/gui/minimaps/" + id + ".png");
        var resources = Minecraft.getInstance().getResourceManager();
        if (resources.getResource(png).isEmpty()) {
            return Optional.empty();
        }
        try (BufferedReader reader = resources.openAsReader(json)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            var offset = root.getAsJsonArray("decalage");
            var size = root.getAsJsonArray("structure");
            return Optional.of(new Frame(png, root.get("echelle").getAsDouble(),
                    offset.get(0).getAsDouble(), offset.get(1).getAsDouble(),
                    size.get(0).getAsInt(), size.get(2).getAsInt()));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
