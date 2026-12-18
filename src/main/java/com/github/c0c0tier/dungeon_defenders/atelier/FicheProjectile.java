package com.github.c0c0tier.dungeon_defenders.atelier;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;

/**
 * Repris de {@code fiche/FicheProjectile.java} de l'Atelier. A projectile sheet: {@code data/dungeon_defenders/atelier_projectiles/<id>.json}. Each one gets its own entity type
 * ({@code dungeon_defenders:projectile_<id>}), fired by the monsters whose {@code tir} names it. Its GeckoLib model is optional:
 * without one, the projectile is only its trail of particles (a fireball, a magic bolt). Format documented in CLAUDE.md
 * ("Projectiles").
 *
 * @param vitesse launch speed, in blocks per tick (vanilla arrow of a skeleton: 1.6)
 * @param gravite fall per tick, in blocks per tick (arrow 0.05, snowball 0.03, 0 for a straight shot)
 * @param duree seconds before it vanishes if it hits nothing
 */
public record FicheProjectile(String id, String nom, Optional<Identifier> modele, Optional<Identifier> animations,
        Optional<String> animation, Optional<Identifier> texture, float echelle, float taille, float vitesse, float gravite,
        float duree, Optional<String> trainee, Impact impact) {

    public static final Codec<FicheProjectile> CODEC = RecordCodecBuilder.create(i -> i.group(
            Fields.required("id", Codec.STRING).forGetter(FicheProjectile::id),
            Fields.required("nom", Codec.STRING).forGetter(FicheProjectile::nom),
            Fields.maybe("modele", Identifier.CODEC).forGetter(FicheProjectile::modele),
            Fields.maybe("animations", Identifier.CODEC).forGetter(FicheProjectile::animations),
            Fields.maybe("animation", Codec.STRING).forGetter(FicheProjectile::animation),
            Fields.maybe("texture", Identifier.CODEC).forGetter(FicheProjectile::texture),
            Fields.optional("echelle", ExtraCodecs.POSITIVE_FLOAT, 1.0F).forGetter(FicheProjectile::echelle),
            Fields.optional("taille", ExtraCodecs.POSITIVE_FLOAT, 0.25F).forGetter(FicheProjectile::taille),
            Fields.optional("vitesse", ExtraCodecs.POSITIVE_FLOAT, 1.6F).forGetter(FicheProjectile::vitesse),
            Fields.optional("gravite", ExtraCodecs.NON_NEGATIVE_FLOAT, 0.03F).forGetter(FicheProjectile::gravite),
            Fields.optional("duree", ExtraCodecs.POSITIVE_FLOAT, 5.0F).forGetter(FicheProjectile::duree),
            Fields.maybe("trainee", Codec.STRING).forGetter(FicheProjectile::trainee),
            Fields.optional("impact", Impact.CODEC, Impact.NONE).forGetter(FicheProjectile::impact)
    ).apply(i, FicheProjectile::new));

    /** Entity type name of a projectile: {@code atelier:projectile_<id>}, apart from the monsters ({@code atelier:<id>}). */
    public static String typeName(String id) {
        return "projectile_" + id;
    }

    /**
     * What happens where it lands: an effect, and an explosion of radius {@code explosion} (0: none; creeper 3,
     * TNT 4). It never breaks blocks unless {@code casse_blocs} (then like a creeper: only if mobGriefing allows it).
     */
    public record Impact(Optional<String> effet, float explosion, boolean feu, boolean casseBlocs) {
        public static final Impact NONE = new Impact(Optional.empty(), 0, false, false);
        public static final Codec<Impact> CODEC = RecordCodecBuilder.create(i -> i.group(
                Fields.maybe("effet", Codec.STRING).forGetter(Impact::effet),
                Fields.optional("explosion", ExtraCodecs.NON_NEGATIVE_FLOAT, 0.0F).forGetter(Impact::explosion),
                Fields.optional("feu", Codec.BOOL, false).forGetter(Impact::feu),
                Fields.optional("casse_blocs", Codec.BOOL, false).forGetter(Impact::casseBlocs)
        ).apply(i, Impact::new));
    }
}
