package com.github.c0c0tier.dungeon_defenders.init;

import com.github.c0c0tier.dungeon_defenders.DungeonDefendersMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * Les vrais liquides des maps. Premier : l'eau de map, qui remplace les blocs de décor « eau » (puits_eau,
 * jardins_eau) à la pose d'une map (voir MapWater). Elle coule, se répand, se nage et noie comme l'eau vanilla, mais
 * les sources ne se recréent pas toutes seules (pas de source infinie : une fuite reste bornée), et il n'y a ni seau
 * ni item : c'est du décor de map, pas une ressource.
 *
 * Elle est dans le tag de fluide {@code minecraft:water} (data/minecraft/tags/fluid/water.json), d'où la nage, la
 * noyade, l'extinction et le chemin des monstres. Rendu client : voir DungeonDefendersModClient.
 */
public final class ModFluids {

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, DungeonDefendersMod.MODID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, DungeonDefendersMod.MODID);

    public static final DeferredHolder<FluidType, FluidType> MAP_WATER_TYPE = FLUID_TYPES.register("map_water",
            () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("fluid.dungeon_defenders.map_water")
                    .canSwim(true).canDrown(true).canExtinguish(true).canHydrate(true)
                    .canConvertToSource(false).supportsBoating(true).canPushEntity(true)
                    .fallDistanceModifier(0.0F).motionScale(0.014D)
                    .sound(net.neoforged.neoforge.common.SoundAction.get("bucket_fill"),
                            net.minecraft.sounds.SoundEvents.BUCKET_FILL)
                    .sound(net.neoforged.neoforge.common.SoundAction.get("bucket_empty"),
                            net.minecraft.sounds.SoundEvents.BUCKET_EMPTY)));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> MAP_WATER = FLUIDS.register("map_water",
            () -> new BaseFlowingFluid.Source(properties()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> MAP_WATER_FLOWING = FLUIDS.register(
            "map_water_flowing", () -> new BaseFlowingFluid.Flowing(properties()));

    public static final DeferredBlock<LiquidBlock> MAP_WATER_BLOCK = ModBlocks.BLOCKS.registerBlock("map_water",
            props -> new LiquidBlock(MAP_WATER.get(), props),
            () -> BlockBehaviour.Properties.of().replaceable().noCollision().strength(100.0F).noLootTable()
                    .pushReaction(PushReaction.DESTROY).liquid());

    private static BaseFlowingFluid.Properties properties() {
        Supplier<FluidType> type = MAP_WATER_TYPE;
        return new BaseFlowingFluid.Properties(type, MAP_WATER, MAP_WATER_FLOWING)
                .block(MAP_WATER_BLOCK).slopeFindDistance(4).levelDecreasePerBlock(1).tickRate(5);
    }

    public static void register(IEventBus modEventBus) {
        FLUID_TYPES.register(modEventBus);
        FLUIDS.register(modEventBus);
    }

    private ModFluids() {
    }
}
