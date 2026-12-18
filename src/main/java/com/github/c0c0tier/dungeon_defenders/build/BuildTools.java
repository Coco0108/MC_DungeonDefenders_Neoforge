package com.github.c0c0tier.dungeon_defenders.build;

import com.github.c0c0tier.dungeon_defenders.build.BuildSession.Change;
import com.github.c0c0tier.dungeon_defenders.build.BuildSession.Clip;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Les opérations de construction : remplir, remplacer, vider, copier-coller, symétrie, formes. Chacune garde de quoi
 * être annulée. Les blocs avec contenu (coffres...) ne sont pas conservés par l'annulation ni par le copier-coller :
 * seul l'état du bloc l'est.
 */
public final class BuildTools {

    /** Plafond de blocs touchés par une opération, pour ne pas figer le serveur. */
    public static final int MAX_BLOCKS = 1_000_000;

    static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private BuildTools() {
    }

    public static class Refused extends Exception {
        public Refused(String key) {
            super(key);
        }
    }

    /** Des blocs au choix, avec un poids chacun (« 70%herbe, 20%terre »). */
    public record Palette(List<BlockState> states, int[] weights) {
        BlockState pick(RandomSource random) {
            int total = 0;
            for (int weight : this.weights) {
                total += weight;
            }
            int roll = random.nextInt(Math.max(1, total));
            for (int i = 0; i < this.weights.length; i++) {
                roll -= this.weights[i];
                if (roll < 0) {
                    return this.states.get(i);
                }
            }
            return this.states.get(0);
        }

        public static Palette single(BlockState state) {
            return new Palette(List.of(state), new int[] {1});
        }
    }

    /** Une série de modifications en cours : elle retient l'état d'origine de chaque bloc touché. */
    private static final class Edit {
        private final ServerLevel level;
        private final Map<BlockPos, BlockState> before = new HashMap<>();

        Edit(ServerLevel level) {
            this.level = level;
        }

        void set(BlockPos pos, BlockState state) throws Refused {
            BlockState old = this.level.getBlockState(pos);
            if (old == state) {
                return;
            }
            if (this.before.size() >= MAX_BLOCKS) {
                throw new Refused("too_many");
            }
            this.before.putIfAbsent(pos.immutable(), old);
            this.level.setBlock(pos, state, FLAGS);
        }

        int count() {
            return this.before.size();
        }

        /** Garde la modification pour l'annuler ; rend le nombre de blocs changés. */
        int commit(BuildSession session) {
            if (this.before.isEmpty()) {
                return 0;
            }
            Change change = new Change(this.before.keySet().toArray(BlockPos[]::new),
                    this.before.values().toArray(BlockState[]::new));
            session.undo.addLast(change);
            while (session.undo.size() > BuildSession.MAX_UNDO) {
                session.undo.removeFirst();
            }
            session.redo.clear();
            return this.before.size();
        }
    }

    /** Fait {@code change} et retient ce qu'il a modifié dans {@code box}, pour l'annulation. */
    static int record(ServerLevel level, BuildSession session, BoundingBox box, Runnable change) throws Refused {
        if ((long) box.getXSpan() * box.getYSpan() * box.getZSpan() > MAX_BLOCKS) {
            throw new Refused("too_many");
        }
        Map<BlockPos, BlockState> before = new HashMap<>();
        BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())
                .forEach(pos -> before.put(pos.immutable(), level.getBlockState(pos)));
        change.run();
        Edit edit = new Edit(level);
        before.forEach((pos, old) -> {
            if (level.getBlockState(pos) != old) {
                edit.before.put(pos, old);
            }
        });
        return edit.commit(session);
    }

    static BoundingBox selection(BuildSession session) throws Refused {
        if (!session.hasSelection()) {
            throw new Refused("no_selection");
        }
        BoundingBox box = BoundingBox.fromCorners(session.first(), session.second());
        if ((long) box.getXSpan() * box.getYSpan() * box.getZSpan() > MAX_BLOCKS) {
            throw new Refused("too_many");
        }
        return box;
    }

    public static int fill(ServerLevel level, BuildSession session, Palette palette) throws Refused {
        return replace(level, session, state -> true, palette);
    }

    public static int clear(ServerLevel level, BuildSession session) throws Refused {
        return fill(level, session, Palette.single(Blocks.AIR.defaultBlockState()));
    }

    /** Remplace les blocs qui satisfont {@code which} dans la sélection. */
    public static int replace(ServerLevel level, BuildSession session, Predicate<BlockState> which, Palette palette)
            throws Refused {
        BoundingBox box = selection(session);
        Edit edit = new Edit(level);
        RandomSource random = RandomSource.create();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        try {
            for (int y = box.minY(); y <= box.maxY(); y++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    for (int x = box.minX(); x <= box.maxX(); x++) {
                        pos.set(x, y, z);
                        if (which.test(level.getBlockState(pos))) {
                            edit.set(pos, palette.pick(random));
                        }
                    }
                }
            }
        } finally {
            // Même interrompue (trop de blocs), l'opération déjà faite reste annulable.
            edit.commit(session);
        }
        return edit.count();
    }

    /** Copie la sélection ; {@code anchor} est le point de référence du collage (la position du joueur). */
    public static int copy(ServerLevel level, BuildSession session, BlockPos anchor) throws Refused {
        BoundingBox box = selection(session);
        int sx = box.getXSpan();
        int sy = box.getYSpan();
        int sz = box.getZSpan();
        BlockState[] states = new BlockState[sx * sy * sz];
        for (int y = 0; y < sy; y++) {
            for (int z = 0; z < sz; z++) {
                for (int x = 0; x < sx; x++) {
                    states[(y * sz + z) * sx + x] = level.getBlockState(new BlockPos(box.minX() + x, box.minY() + y, box.minZ() + z));
                }
            }
        }
        session.clipboard = new Clip(sx, sy, sz, states, new BlockPos(anchor.getX() - box.minX(), anchor.getY() - box.minY(), anchor.getZ() - box.minZ()));
        return states.length;
    }

    /** Colle le presse-papiers : son point de référence se pose sur {@code at}, après rotation et miroir. */
    public static int paste(ServerLevel level, BuildSession session, BlockPos at, Rotation rotation, Mirror mirror,
                            boolean withAir) throws Refused {
        Clip clip = session.clipboard;
        if (clip == null) {
            throw new Refused("empty_clipboard");
        }
        Edit edit = new Edit(level);
        BlockPos anchor = clip.anchor();
        BlockPos.MutableBlockPos target = new BlockPos.MutableBlockPos();
        try {
            for (int y = 0; y < clip.sizeY(); y++) {
                for (int z = 0; z < clip.sizeZ(); z++) {
                    for (int x = 0; x < clip.sizeX(); x++) {
                        BlockState state = clip.at(x, y, z);
                        if (state.isAir() && !withAir) {
                            continue;
                        }
                        // Décalage par rapport au point de référence, miroir puis rotation.
                        int dx = x - anchor.getX();
                        int dz = z - anchor.getZ();
                        if (mirror == Mirror.LEFT_RIGHT) {
                            dz = -dz;
                        } else if (mirror == Mirror.FRONT_BACK) {
                            dx = -dx;
                        }
                        int rx = dx;
                        int rz = dz;
                        switch (rotation) {
                            case CLOCKWISE_90 -> {
                                rx = -dz;
                                rz = dx;
                            }
                            case CLOCKWISE_180 -> {
                                rx = -dx;
                                rz = -dz;
                            }
                            case COUNTERCLOCKWISE_90 -> {
                                rx = dz;
                                rz = -dx;
                            }
                            default -> {
                            }
                        }
                        target.set(at.getX() + rx, at.getY() + y - anchor.getY(), at.getZ() + rz);
                        edit.set(target, state.mirror(mirror).rotate(rotation));
                    }
                }
            }
        } finally {
            edit.commit(session);
        }
        return edit.count();
    }

    /**
     * Symétrie : recopie la sélection retournée de l'autre côté de sa face ({@code axis} « x » ou « z »), contre elle.
     * Pratique pour bâtir une moitié de map et obtenir l'autre.
     */
    public static int mirrorBeside(ServerLevel level, BuildSession session, char axis) throws Refused {
        BoundingBox box = selection(session);
        Edit edit = new Edit(level);
        Mirror mirror = axis == 'x' ? Mirror.FRONT_BACK : Mirror.LEFT_RIGHT;
        try {
            for (int y = box.minY(); y <= box.maxY(); y++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    for (int x = box.minX(); x <= box.maxX(); x++) {
                        BlockState state = level.getBlockState(new BlockPos(x, y, z));
                        BlockPos target = axis == 'x'
                                ? new BlockPos(box.maxX() + 1 + (box.maxX() - x), y, z)
                                : new BlockPos(x, y, box.maxZ() + 1 + (box.maxZ() - z));
                        edit.set(target, state.mirror(mirror));
                    }
                }
            }
        } finally {
            edit.commit(session);
        }
        return edit.count();
    }

    /** Les quatre faces verticales de la sélection. */
    public static int walls(ServerLevel level, BuildSession session, Palette palette) throws Refused {
        BoundingBox box = selection(session);
        Edit edit = new Edit(level);
        RandomSource random = RandomSource.create();
        try {
            for (int y = box.minY(); y <= box.maxY(); y++) {
                for (int x = box.minX(); x <= box.maxX(); x++) {
                    edit.set(new BlockPos(x, y, box.minZ()), palette.pick(random));
                    edit.set(new BlockPos(x, y, box.maxZ()), palette.pick(random));
                }
                for (int z = box.minZ() + 1; z < box.maxZ(); z++) {
                    edit.set(new BlockPos(box.minX(), y, z), palette.pick(random));
                    edit.set(new BlockPos(box.maxX(), y, z), palette.pick(random));
                }
            }
        } finally {
            edit.commit(session);
        }
        return edit.count();
    }

    /** Une ligne d'un coin à l'autre de la sélection, épaisse de {@code 2 * radius + 1} blocs (chemins, rambardes). */
    public static int line(ServerLevel level, BuildSession session, int radius, Palette palette) throws Refused {
        selection(session);
        BlockPos from = session.first();
        BlockPos to = session.second();
        int steps = Math.max(1, Math.max(Math.abs(to.getX() - from.getX()),
                Math.max(Math.abs(to.getY() - from.getY()), Math.abs(to.getZ() - from.getZ()))));
        Edit edit = new Edit(level);
        RandomSource random = RandomSource.create();
        try {
            for (int i = 0; i <= steps; i++) {
                double t = (double) i / steps;
                BlockPos at = BlockPos.containing(from.getX() + 0.5D + (to.getX() - from.getX()) * t,
                        from.getY() + 0.5D + (to.getY() - from.getY()) * t, from.getZ() + 0.5D + (to.getZ() - from.getZ()) * t);
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        edit.set(at.offset(dx, 0, dz), palette.pick(random));
                    }
                }
            }
        } finally {
            edit.commit(session);
        }
        return edit.count();
    }

    /**
     * Répète la sélection {@code times} fois vers {@code direction}, collées les unes aux autres ({@code move} : la
     * déplace de {@code times} blocs au lieu de la répéter). La sélection suit.
     */
    public static int stack(ServerLevel level, BuildSession session, Direction direction, int times, boolean move)
            throws Refused {
        BoundingBox box = selection(session);
        long volume = (long) box.getXSpan() * box.getYSpan() * box.getZSpan();
        if (volume * (move ? 2 : times) > MAX_BLOCKS) {
            throw new Refused("too_many");
        }
        Map<BlockPos, BlockState> source = new HashMap<>();
        for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
            source.put(pos.immutable(), level.getBlockState(pos));
        }
        int span = switch (direction.getAxis()) {
            case X -> box.getXSpan();
            case Y -> box.getYSpan();
            case Z -> box.getZSpan();
        };
        Edit edit = new Edit(level);
        try {
            if (move) {
                for (BlockPos pos : source.keySet()) {
                    edit.set(pos, Blocks.AIR.defaultBlockState());
                }
                for (Map.Entry<BlockPos, BlockState> entry : source.entrySet()) {
                    edit.set(entry.getKey().relative(direction, times), entry.getValue());
                }
            } else {
                for (int i = 1; i <= times; i++) {
                    for (Map.Entry<BlockPos, BlockState> entry : source.entrySet()) {
                        edit.set(entry.getKey().relative(direction, i * span), entry.getValue());
                    }
                }
            }
        } finally {
            edit.commit(session);
        }
        if (move) {
            session.first = session.first.relative(direction, times);
            session.second = session.second.relative(direction, times);
        }
        return edit.count();
    }

    /** Habille le terrain de la sélection : herbe sur le dessus, trois blocs de terre, puis de la pierre. */
    public static int naturalize(ServerLevel level, BuildSession session) throws Refused {
        BoundingBox box = selection(session);
        Edit edit = new Edit(level);
        try {
            for (int x = box.minX(); x <= box.maxX(); x++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    int depth = 0;
                    for (int y = box.maxY(); y >= box.minY(); y--) {
                        BlockPos pos = new BlockPos(x, y, z);
                        if (level.getBlockState(pos).isAir()) {
                            depth = 0;
                            continue;
                        }
                        Block block = depth == 0 ? Blocks.GRASS_BLOCK : depth <= 3 ? Blocks.DIRT : Blocks.STONE;
                        edit.set(pos, block.defaultBlockState());
                        depth++;
                    }
                }
            }
        } finally {
            edit.commit(session);
        }
        return edit.count();
    }

    /** Adoucit le relief de la sélection : chaque colonne se rapproche de la hauteur moyenne de ses voisines. */
    public static int smooth(ServerLevel level, BuildSession session, int passes) throws Refused {
        BoundingBox box = selection(session);
        int sx = box.getXSpan();
        int sz = box.getZSpan();
        Edit edit = new Edit(level);
        try {
            for (int pass = 0; pass < passes; pass++) {
                int[][] top = new int[sx][sz];
                for (int x = 0; x < sx; x++) {
                    for (int z = 0; z < sz; z++) {
                        int y = box.maxY();
                        while (y >= box.minY() && level.getBlockState(new BlockPos(box.minX() + x, y, box.minZ() + z)).isAir()) {
                            y--;
                        }
                        top[x][z] = y;
                    }
                }
                for (int x = 0; x < sx; x++) {
                    for (int z = 0; z < sz; z++) {
                        if (top[x][z] < box.minY()) {
                            continue;
                        }
                        int sum = 0;
                        int count = 0;
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dz = -1; dz <= 1; dz++) {
                                int nx = x + dx;
                                int nz = z + dz;
                                if (nx >= 0 && nz >= 0 && nx < sx && nz < sz && top[nx][nz] >= box.minY()) {
                                    sum += top[nx][nz];
                                    count++;
                                }
                            }
                        }
                        int target = Math.round((float) sum / count);
                        BlockState surface = level.getBlockState(new BlockPos(box.minX() + x, top[x][z], box.minZ() + z));
                        for (int y = top[x][z] + 1; y <= target; y++) {
                            edit.set(new BlockPos(box.minX() + x, y, box.minZ() + z), surface);
                        }
                        for (int y = top[x][z]; y > target; y--) {
                            edit.set(new BlockPos(box.minX() + x, y, box.minZ() + z), Blocks.AIR.defaultBlockState());
                        }
                        if (target < top[x][z]) {
                            edit.set(new BlockPos(box.minX() + x, target, box.minZ() + z), surface);
                        }
                    }
                }
            }
        } finally {
            edit.commit(session);
        }
        return edit.count();
    }

    public enum Shape {
        SPHERE, CYLINDER
    }

    /** Une sphère ou un cylindre (axe vertical) de {@code radius}, posé sur {@code center} ; creux : seulement la coque. */
    public static int shape(ServerLevel level, BuildSession session, Shape shape, BlockPos center, int radius, int height,
                            boolean hollow, Palette palette) throws Refused {
        if (radius < 1 || radius > 64 || height < 1 || height > 256) {
            throw new Refused("bad_size");
        }
        Edit edit = new Edit(level);
        RandomSource random = RandomSource.create();
        double limit = (radius + 0.5D) * (radius + 0.5D);
        double inner = (radius - 0.5D) * (radius - 0.5D);
        int top = shape == Shape.SPHERE ? radius : height - 1;
        int bottom = shape == Shape.SPHERE ? -radius : 0;
        try {
            for (int dy = bottom; dy <= top; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    for (int dx = -radius; dx <= radius; dx++) {
                        double flat = dx * dx + dz * dz;
                        double distance = shape == Shape.SPHERE ? flat + (double) dy * dy : flat;
                        if (distance > limit) {
                            continue;
                        }
                        if (hollow) {
                            boolean capped = shape == Shape.CYLINDER && (dy == bottom || dy == top);
                            if (distance <= inner && !capped) {
                                continue;
                            }
                        }
                        edit.set(center.offset(dx, dy, dz), palette.pick(random));
                    }
                }
            }
        } finally {
            edit.commit(session);
        }
        return edit.count();
    }

    /** Défait les {@code count} dernières modifications ; rend le nombre de blocs rétablis. */
    public static int undo(ServerLevel level, BuildSession session, int count) {
        return step(level, session.undo, session.redo, count);
    }

    public static int redo(ServerLevel level, BuildSession session, int count) {
        return step(level, session.redo, session.undo, count);
    }

    private static int step(ServerLevel level, java.util.Deque<Change> from, java.util.Deque<Change> to, int count) {
        int blocks = 0;
        for (int i = 0; i < count && !from.isEmpty(); i++) {
            Change change = from.removeLast();
            // On range l'état actuel pour pouvoir défaire l'annulation.
            BlockState[] now = new BlockState[change.positions().length];
            for (int j = 0; j < now.length; j++) {
                now[j] = level.getBlockState(change.positions()[j]);
                level.setBlock(change.positions()[j], change.before()[j], FLAGS);
            }
            to.addLast(new Change(change.positions(), now));
            blocks += now.length;
        }
        return blocks;
    }
}
