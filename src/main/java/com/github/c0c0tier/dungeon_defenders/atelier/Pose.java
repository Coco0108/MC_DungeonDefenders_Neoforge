package com.github.c0c0tier.dungeon_defenders.atelier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Repris de {@code fiche/Pose.java} de l'Atelier (lecture seule là-bas), avec en plus la visée d'une tour : l'os de visée
 * reçoit un lacet et un tangage en plus de son animation, comme {@code TowerGeoRenderer} le fait au rendu.
 * <p>
 * Where the locators of a model are at a given moment of an animation: the muzzle of a gun when it fires, the fist of a
 * slam... The server needs it to launch a projectile from the right place, and GeckoLib only poses the model on the
 * client, while rendering. So this replays the pose from the exported files, the way Blockbench shows it: bones rotate
 * around their pivot (base rotation of the model plus the animated one, Euler order ZYX) and move by their animated
 * position, keyframes interpolated linearly (exact on keyframes; Molang expressions count as 0).
 * <p>
 * Coordinates are Blockbench's: pixels, front of the model towards -Z. The .geo.json and .animation.json are written in
 * Bedrock's convention, which mirrors X: positions have their X negated, rotations their X and Y.
 */
public final class Pose {
    private final Map<String, Bone> bones;
    private final Map<String, String> locatorBones;
    private final Map<String, Map<String, Channels>> animations;

    private Pose(Map<String, Bone> bones, Map<String, String> locatorBones, Map<String, Map<String, Channels>> animations) {
        this.bones = bones;
        this.locatorBones = locatorBones;
        this.animations = animations;
    }

    /** Pose of a model ({@code minecraft:geometry} of a .geo.json) with its animations (.animation.json, may be null). */
    public static Pose read(JsonObject geo, JsonObject animationFile) {
        Map<String, Bone> bones = new HashMap<>();
        Map<String, String> locatorBones = new HashMap<>();
        if (geo.get("minecraft:geometry") instanceof JsonArray geometries && !geometries.isEmpty()
                && geometries.get(0) instanceof JsonObject geometry && geometry.get("bones") instanceof JsonArray list) {
            for (JsonElement element : list) {
                if (!(element instanceof JsonObject bone) || !(bone.get("name") instanceof JsonElement name)) {
                    continue;
                }
                Map<String, Vector3f> locators = new HashMap<>();
                if (bone.get("locators") instanceof JsonObject entries) {
                    entries.asMap().forEach((locator, value) -> {
                        // A locator is [x, y, z], or {"offset": [x, y, z], "rotation": [...]} when it is rotated.
                        JsonElement offset = value instanceof JsonObject object ? object.get("offset") : value;
                        locators.put(locator, mirrorPosition(vector(offset)));
                        locatorBones.put(locator, name.getAsString());
                    });
                }
                bones.put(name.getAsString(), new Bone(bone.get("parent") instanceof JsonElement parent ? parent.getAsString() : null,
                        mirrorPosition(vector(bone.get("pivot"))), mirrorRotation(vector(bone.get("rotation"))), locators));
            }
        }
        Map<String, Map<String, Channels>> animations = new HashMap<>();
        if (animationFile != null && animationFile.get("animations") instanceof JsonObject all) {
            all.asMap().forEach((name, animation) -> {
                Map<String, Channels> channels = new HashMap<>();
                if (animation instanceof JsonObject object && object.get("bones") instanceof JsonObject animatedBones) {
                    animatedBones.asMap().forEach((bone, value) -> {
                        if (value instanceof JsonObject channel) {
                            channels.put(bone, new Channels(keyframes(channel.get("rotation"), true),
                                    keyframes(channel.get("position"), false)));
                        }
                    });
                }
                animations.put(name, channels);
            });
        }
        return new Pose(Map.copyOf(bones), Map.copyOf(locatorBones), Map.copyOf(animations));
    }

    /** Every locator name of the model. */
    public Set<String> locators() {
        return locatorBones.keySet();
    }

    /**
     * Position of a locator at {@code time} seconds into {@code animation} (null or unknown: the model at rest), in
     * Blockbench pixels; empty for an unknown locator.
     */
    public Optional<Vector3f> locator(String animation, String locator, float time) {
        return locator(animation, locator, time, null, 0.0F, 0.0F);
    }

    /**
     * Comme {@link #locator(String, String, float)}, l'os {@code aimBone} (s'il est donné) tourné en plus de {@code yaw}
     * autour de Y et de {@code pitch} autour de X (radians), comme le rendu tourne l'os de visée d'une tour.
     */
    public Optional<Vector3f> locator(String animation, String locator, float time, String aimBone, float yaw, float pitch) {
        String boneName = locatorBones.get(locator);
        if (boneName == null) {
            return Optional.empty();
        }
        Map<String, Channels> channels = animation == null ? Map.of() : animations.getOrDefault(animation, Map.of());
        Vector3f position = new Vector3f(bones.get(boneName).locators().get(locator));
        return Optional.of(transform(boneName, channels, time, new Aim(aimBone, yaw, pitch)).transformPosition(position));
    }

    /**
     * Position monde d'un point du modèle d'une tour (pixels Blockbench) : le modèle est dessiné devant au nord, posé au
     * centre du bas du bloc {@code x, y, z}, puis tourné de {@code facingYaw} degrés autour de +Y (nord 0, sud 180,
     * ouest 90, est -90, comme {@code GeoBlockRenderer}).
     */
    public static Vec3 toWorldBlock(Vector3f model, double x, double y, double z, float facingYaw) {
        Vec3 local = new Vec3(model.x(), model.y(), model.z()).scale(1.0F / 16.0F);
        return new Vec3(x + 0.5D, y, z + 0.5D).add(local.yRot(facingYaw * Mth.DEG_TO_RAD));
    }

    /**
     * World position of a model point given in Blockbench pixels, for an entity at {@code origin} turned to
     * {@code bodyYaw} and drawn at {@code scale}. The renderer turns the model by 180 - yaw: its front (-Z) faces where
     * the entity looks, so X and Z change sign.
     */
    public static Vec3 toWorld(Vector3f model, Vec3 origin, float bodyYaw, float scale) {
        Vec3 local = new Vec3(-model.x(), model.y(), -model.z()).scale(scale / 16.0F);
        return origin.add(local.yRot(-bodyYaw * Mth.DEG_TO_RAD));
    }

    private Matrix4f transform(String boneName, Map<String, Channels> channels, float time, Aim aim) {
        Bone bone = bones.get(boneName);
        Matrix4f matrix = bone.parent() != null && bones.containsKey(bone.parent())
                ? transform(bone.parent(), channels, time, aim) : new Matrix4f();
        Channels animated = channels.get(boneName);
        Vector3f rotation = new Vector3f(bone.rotation());
        if (animated != null) {
            matrix.translate(sample(animated.position(), time));
            rotation.add(sample(animated.rotation(), time));
        }
        if (boneName.equals(aim.bone())) {
            rotation.add(aim.pitch() * Mth.RAD_TO_DEG, aim.yaw() * Mth.RAD_TO_DEG, 0.0F);
        }
        return matrix.translate(bone.pivot())
                .rotateZ(rotation.z() * Mth.DEG_TO_RAD).rotateY(rotation.y() * Mth.DEG_TO_RAD).rotateX(rotation.x() * Mth.DEG_TO_RAD)
                .translate(-bone.pivot().x(), -bone.pivot().y(), -bone.pivot().z());
    }

    /** Value of a channel at {@code time}: linear between the keyframes around it, the first or last one outside. */
    private static Vector3f sample(NavigableMap<Float, Keyframe> keyframes, float time) {
        if (keyframes.isEmpty()) {
            return new Vector3f();
        }
        Map.Entry<Float, Keyframe> before = keyframes.floorEntry(time);
        Map.Entry<Float, Keyframe> after = keyframes.higherEntry(time);
        if (before == null) {
            return new Vector3f(after.getValue().pre());
        }
        if (after == null) {
            return new Vector3f(before.getValue().post());
        }
        float progress = (time - before.getKey()) / (after.getKey() - before.getKey());
        return new Vector3f(before.getValue().post()).lerp(after.getValue().pre(), progress);
    }

    /**
     * Keyframes of one channel: a constant ([x, y, z]), or a map of seconds to [x, y, z], {"vector": [...]} or
     * {"pre": ..., "post": ...} (a jump at that instant).
     */
    private static NavigableMap<Float, Keyframe> keyframes(JsonElement channel, boolean rotation) {
        NavigableMap<Float, Keyframe> out = new TreeMap<>();
        if (channel == null) {
            return out;
        }
        if (!(channel instanceof JsonObject times) || times.has("vector")) {
            Vector3f value = convert(keyframeValue(channel), rotation);
            out.put(0.0F, new Keyframe(value, value));
            return out;
        }
        times.asMap().forEach((time, keyframe) -> {
            try {
                float seconds = Float.parseFloat(time.trim());
                JsonElement pre = keyframe instanceof JsonObject object && object.has("pre") ? object.get("pre") : keyframe;
                JsonElement post = keyframe instanceof JsonObject object && object.has("post") ? object.get("post") : keyframe;
                out.put(seconds, new Keyframe(convert(keyframeValue(pre), rotation), convert(keyframeValue(post), rotation)));
            } catch (NumberFormatException e) {
                // An invalid instant is reported by Impact; it is simply skipped here.
            }
        });
        return out;
    }

    private static Vector3f keyframeValue(JsonElement keyframe) {
        return vector(keyframe instanceof JsonObject object ? object.get("vector") : keyframe);
    }

    private static Vector3f convert(Vector3f value, boolean rotation) {
        return rotation ? mirrorRotation(value) : mirrorPosition(value);
    }

    private static Vector3f mirrorPosition(Vector3f bedrock) {
        return new Vector3f(-bedrock.x(), bedrock.y(), bedrock.z());
    }

    private static Vector3f mirrorRotation(Vector3f bedrock) {
        return new Vector3f(-bedrock.x(), -bedrock.y(), bedrock.z());
    }

    /** [x, y, z] of numbers; anything else (missing, Molang expression) counts as 0. */
    private static Vector3f vector(JsonElement element) {
        float[] out = new float[3];
        if (element instanceof JsonArray array) {
            List<JsonElement> values = array.asList();
            for (int i = 0; i < Math.min(3, values.size()); i++) {
                JsonElement value = values.get(i);
                if (value.isJsonPrimitive()) {
                    try {
                        out[i] = Float.parseFloat(value.getAsString().trim());
                    } catch (NumberFormatException e) {
                        out[i] = 0;
                    }
                }
            }
        }
        return new Vector3f(out[0], out[1], out[2]);
    }

    /** L'os de visée et ses angles en plus (radians) ; {@code bone} null : aucun. */
    private record Aim(String bone, float yaw, float pitch) {
    }

    /** A bone at rest, in Blockbench coordinates. */
    private record Bone(String parent, Vector3f pivot, Vector3f rotation, Map<String, Vector3f> locators) {
    }

    /** Animated channels of one bone. */
    private record Channels(NavigableMap<Float, Keyframe> rotation, NavigableMap<Float, Keyframe> position) {
    }

    /** Value reached at a keyframe ({@code pre}) and value leaving it ({@code post}): equal unless the curve jumps. */
    private record Keyframe(Vector3f pre, Vector3f post) {
    }
}
