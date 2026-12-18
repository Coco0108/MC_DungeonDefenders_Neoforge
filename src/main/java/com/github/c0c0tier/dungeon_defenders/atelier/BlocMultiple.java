package com.github.c0c0tier.dungeon_defenders.atelier;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A {@code modele} block that fills several blocks (a 3 × 2 fireplace): its shape has a {@code par_bloc} (docs in
 * CLAUDE.md "Blocs"). The anchor ({@code partie=0}) carries the whole model, the other parts draw nothing and only have
 * their own boxes, for selection and collision. Like a bed: placed only where every part fits, facing the player;
 * removing any part removes them all (each part checks its neighbours of the same block, so the removal spreads), and
 * only the anchor drops the item (its loot table). Structures rotate it (the offsets turn with {@code facing}) and mirror
 * it as far as its parts are symmetric.
 *
 * <p>Repris de {@code objet/BlocMultiple.java} de l'Atelier ; en plus, un obstacle pour le pathfinding, comme
 * {@link BlocModele}.
 */
public class BlocMultiple extends Block {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    private final IntegerProperty partie;
    private final List<Partie> parties;
    private final Map<Direction, VoxelShape[]> shapes = new EnumMap<>(Direction.class);

    public BlocMultiple(BlockBehaviour.Properties properties, List<Partie> parties) {
        // Before super(): createBlockStateDefinition, called by the Block constructor, needs the number of parts.
        this.partie = IntegerProperty.create("partie", 0, parties.size() - 1);
        this.parties = parties;
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(partie, 0));
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            shapes.put(facing, parties.stream().map(p -> p.boites().stream().map(b -> BlocModeleOriente.turn(b, facing))
                    .map(b -> Block.box(b[0], b[1], b[2], b[3], b[4], b[5])).reduce(Shapes.empty(), Shapes::or).optimize())
                    .toArray(VoxelShape[]::new));
        }
    }

    /** Where part {@code index} is from the anchor, its offset turned like the model ({@link BlocModeleOriente#turn}). */
    private BlockPos offset(int index, Direction facing) {
        Partie p = parties.get(index);
        int x = p.dx();
        int z = p.dz();
        int turns = Math.floorMod(facing.get2DDataValue() - Direction.NORTH.get2DDataValue(), 4);
        for (int i = 0; i < turns; i++) {
            int t = x;
            x = -z;
            z = t;
        }
        return new BlockPos(x, p.dy(), z);
    }

    private int index(BlockPos offset, Direction facing) {
        for (int i = 0; i < parties.size(); i++) {
            if (offset(i, facing).equals(offset)) {
                return i;
            }
        }
        return -1;
    }

    private BlockPos anchor(BlockState state, BlockPos pos) {
        return pos.subtract(offset(state.getValue(partie), state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, partie);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        for (int i = 1; i < parties.size(); i++) {
            BlockPos at = pos.offset(offset(i, facing));
            if (level.isOutsideBuildHeight(at) || !level.getBlockState(at).canBeReplaced(context)
                    || !level.getWorldBorder().isWithinBounds(at)) {
                return null;
            }
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack itemStack) {
        super.setPlacedBy(level, pos, state, by, itemStack);
        if (!level.isClientSide()) {
            // From the anchor outwards (the parts are sorted by height): each one is placed next to one already there.
            for (int i = 1; i < parties.size(); i++) {
                level.setBlock(pos.offset(offset(i, state.getValue(FACING))), state.setValue(partie, i), Block.UPDATE_ALL);
            }
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        Direction facing = state.getValue(FACING);
        int expected = index(neighbourPos.subtract(anchor(state, pos)), facing);
        if (expected >= 0 && !(neighbourState.is(this) && neighbourState.getValue(FACING) == facing
                && neighbourState.getValue(partie) == expected)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // In creative, breaking a part must not drop the item from the anchor (as a bed's head).
        if (!level.isClientSide() && player.preventsBlockDrops() && state.getValue(partie) != 0) {
            BlockPos anchorPos = anchor(state, pos);
            BlockState anchorState = level.getBlockState(anchorPos);
            if (anchorState.is(this) && anchorState.getValue(partie) == 0) {
                level.setBlock(anchorPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                level.levelEvent(player, 2001, anchorPos, Block.getId(anchorState));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.get(state.getValue(FACING))[state.getValue(partie)];
    }

    /** Comme BlocModele : chaque partie a une forme, les monstres ne la traversent pas. */
    @Override
    protected boolean isPathfindable(BlockState state, net.minecraft.world.level.pathfinder.PathComputationType type) {
        return type == net.minecraft.world.level.pathfinder.PathComputationType.LAND ? false : super.isPathfindable(state, type);
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    /**
     * Mirrored, the model can only turn: the part that lands at the mirrored offset is the one that would be there once
     * turned. A part with no such twin (an asymmetric block) keeps its index.
     */
    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        Direction facing = state.getValue(FACING);
        Direction mirrored = mirror.mirror(facing);
        BlockPos o = offset(state.getValue(partie), facing);
        BlockPos target = new BlockPos(mirror == Mirror.FRONT_BACK ? -o.getX() : o.getX(), o.getY(),
                mirror == Mirror.LEFT_RIGHT ? -o.getZ() : o.getZ());
        int twin = index(target, mirrored);
        return state.setValue(FACING, mirrored).setValue(partie, twin >= 0 ? twin : state.getValue(partie));
    }
}
