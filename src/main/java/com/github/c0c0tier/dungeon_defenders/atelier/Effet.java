package com.github.c0c0tier.dungeon_defenders.atelier;

import java.util.List;
import java.util.Optional;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A visual effect: {@code data/dungeon_defenders/atelier_effets/<id>.json} (repris de {@code fiche/Effet.java} de l'Atelier), bursts of vanilla particles and an optional sound. Used by
 * the particle keyframes of animations (their {@code effect} is the effect id), by shots and by projectiles (trail,
 * impact). Format documented in CLAUDE.md ("Effets visuels").
 */
public record Effet(String id, List<Emission> particules, Optional<Identifier> son, float volume) {
    public static final Codec<Effet> CODEC = RecordCodecBuilder.create(i -> i.group(
            Fields.required("id", Codec.STRING).forGetter(Effet::id),
            Fields.required("particules", Emission.CODEC.listOf()).forGetter(Effet::particules),
            Fields.maybe("son", Identifier.CODEC).forGetter(Effet::son),
            Fields.optional("volume", ExtraCodecs.POSITIVE_FLOAT, 1.0F).forGetter(Effet::volume)
    ).apply(i, Effet::new));

    /**
     * Lets colors of particle options be written "#rrggbb" or "#aarrggbb" (vanilla wants a number or [r, g, b]): rewrites
     * them in the JSON before decoding.
     */
    public static JsonElement prepare(JsonElement json) {
        if (json instanceof JsonObject effet && effet.get("particules") instanceof JsonArray list) {
            for (JsonElement emission : list) {
                if (emission instanceof JsonObject object && object.get("particule") instanceof JsonObject options) {
                    for (String key : options.keySet()) {
                        // Opaque unless the alpha is given: "flash" reads it (ARGB), dust ignores it.
                        if (options.get(key) instanceof JsonPrimitive value && value.isString()
                                && value.getAsString().matches("#([0-9a-fA-F]{2})?[0-9a-fA-F]{6}")) {
                            String hex = value.getAsString().substring(1);
                            options.addProperty(key, Integer.parseUnsignedInt(hex.length() == 6 ? "ff" + hex : hex, 16));
                        }
                    }
                }
            }
        }
        return json;
    }

    /** Plays the effect for every player around, from the server. */
    public void play(ServerLevel level, Vec3 at) {
        for (Emission emission : particules) {
            Vec3 spread = emission.dispersion();
            level.sendParticles(emission.particule(), at.x, at.y, at.z, emission.nombre(), spread.x, spread.y, spread.z,
                    emission.vitesse());
        }
        sound().ifPresent(sound -> level.playSound(null, at.x, at.y, at.z, sound, SoundSource.HOSTILE, volume, 1.0F));
    }

    /**
     * Plays the effect on this client only: what {@link #play} sends, spread out the way the client spreads a particle
     * packet (ClientPacketListener#handleParticleEvent).
     */
    public void playLocally(Level level, Vec3 at) {
        RandomSource random = level.getRandom();
        for (Emission emission : particules) {
            Vec3 spread = emission.dispersion();
            double speed = emission.vitesse();
            if (emission.nombre() == 0) {
                // Count 0 is vanilla's "one particle moving along the spread": the spread is then a direction.
                level.addParticle(emission.particule(), at.x, at.y, at.z, spread.x * speed, spread.y * speed, spread.z * speed);
            }
            for (int n = 0; n < emission.nombre(); n++) {
                level.addParticle(emission.particule(), at.x + random.nextGaussian() * spread.x,
                        at.y + random.nextGaussian() * spread.y, at.z + random.nextGaussian() * spread.z,
                        random.nextGaussian() * speed, random.nextGaussian() * speed, random.nextGaussian() * speed);
            }
        }
        sound().ifPresent(sound -> level.playLocalSound(at.x, at.y, at.z, sound, SoundSource.HOSTILE, volume, 1.0F, false));
    }

    private Optional<SoundEvent> sound() {
        return son.flatMap(BuiltInRegistries.SOUND_EVENT::getOptional);
    }

    /**
     * One burst: {@code nombre} particles scattered around the point ({@code dispersion}: spread in blocks, one value or
     * [x, y, z]) with a random speed of about {@code vitesse}. Same meaning as the arguments of the /particle command.
     */
    public record Emission(ParticleOptions particule, int nombre, Vec3 dispersion, float vitesse) {
        /** A particle written as its id ("minecraft:flame") or, with options, as in vanilla ({"type": "minecraft:dust", ...}). */
        private static final Codec<ParticleOptions> PARTICLE = new Codec<>() {
            @Override
            public <T> DataResult<Pair<ParticleOptions, T>> decode(DynamicOps<T> ops, T input) {
                Optional<String> name = ops.getStringValue(input).result();
                if (name.isEmpty()) {
                    return ParticleTypes.CODEC.decode(ops, input);
                }
                Identifier id = Identifier.tryParse(name.get());
                ParticleType<?> type = id == null ? null : BuiltInRegistries.PARTICLE_TYPE.getValue(id);
                if (type == null) {
                    return DataResult.error(() -> "particule inconnue « " + name.get() + " » (liste : commande /particle)");
                }
                if (!(type instanceof ParticleOptions simple)) {
                    return DataResult.error(() -> "la particule « " + id + " » a des options : l'écrire {\"type\": \"" + id + "\", …}");
                }
                return DataResult.success(Pair.of(simple, ops.empty()));
            }

            @Override
            public <T> DataResult<T> encode(ParticleOptions input, DynamicOps<T> ops, T prefix) {
                return ParticleTypes.CODEC.encode(input, ops, prefix);
            }
        };
        private static final Codec<Vec3> SPREAD = Codec.either(ExtraCodecs.NON_NEGATIVE_FLOAT, Vec3.CODEC)
                .xmap(either -> either.map(d -> new Vec3(d, d, d), v -> v), Either::right);

        public static final Codec<Emission> CODEC = RecordCodecBuilder.create(i -> i.group(
                Fields.required("particule", PARTICLE).forGetter(Emission::particule),
                Fields.optional("nombre", ExtraCodecs.NON_NEGATIVE_INT, 1).forGetter(Emission::nombre),
                Fields.optional("dispersion", SPREAD, Vec3.ZERO).forGetter(Emission::dispersion),
                Fields.optional("vitesse", ExtraCodecs.NON_NEGATIVE_FLOAT, 0.0F).forGetter(Emission::vitesse)
        ).apply(i, Emission::new));
    }
}
