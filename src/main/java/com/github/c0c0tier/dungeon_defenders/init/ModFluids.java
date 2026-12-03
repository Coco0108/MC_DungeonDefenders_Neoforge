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

/**
 * Les vrais liquides des maps : deux eaux, qui remplacent les blocs de décor « eau » (jardins_eau et puits_eau) à la
 * pose d'une map (voir MapWater). Elles coulent, se répand, se nage et noie comme l'eau vanilla, mais
 * les sources ne se recréent pas toutes seules (pas de source infinie : une fuite reste bornée), et il n'y a ni seau
 * ni item : c'est du décor de map, pas une ressource.
 *
 * Elles sont dans le tag de fluide {@code minecraft:water} (data/minecraft/tags/fluid/water.json), d'où la nage, la
 * noyade, l'extinction et le chemin des monstres. Rendu client : voir DungeonDefendersModClient.
 */
public final class ModFluids {

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, DungeonDefendersMod.MODID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, DungeonDefendersMod.MODID);

    /** L'eau des ruisseaux et bassins (aspect de jardins_eau) et celle du puits (aspect de puits_eau, translucide). */
    public static final Water MAP_WATER = water("map_water");
    public static final Water WELL_WATER = water("well_water");

    /** Un liquide « eau » complet : mêmes règles pour tous, seul l'aspect change. */
    public static final class Water {
        private DeferredHolder<FluidType, FluidType> type;
        private DeferredHolder<Fluid, BaseFlowingFluid.Source> source;
        private DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flowing;
        private DeferredBlock<LiquidBlock> block;

        public Fluid source() {
            return this.source.get();
        }

        public Fluid flowing() {
            return this.flowing.get();
        }

        public LiquidBlock block() {
            return this.block.get();
        }

        private BaseFlowingFluid.Properties properties() {
            return new BaseFlowingFluid.Properties(this.type, this.source, this.flowing)
                    .block(this.block).slopeFindDistance(4).levelDecreasePerBlock(1).tickRate(5);
        }
    }

    private static Water water(String id) {
        Water water = new Water();
        water.type = FLUID_TYPES.register(id, () -> new FluidType(FluidType.Properties.create()
                .descriptionId("fluid.dungeon_defenders." + id)
                .canSwim(true).canDrown(true).canExtinguish(true).canHydrate(true)
                .canConvertToSource(false).supportsBoating(true).canPushEntity(true)
                .fallDistanceModifier(0.0F).motionScale(0.014D)
                .sound(net.neoforged.neoforge.common.SoundAction.get("bucket_fill"),
                        net.minecraft.sounds.SoundEvents.BUCKET_FILL)
                .sound(net.neoforged.neoforge.common.SoundAction.get("bucket_empty"),
                        net.minecraft.sounds.SoundEvents.BUCKET_EMPTY)));
        water.source = FLUIDS.register(id, () -> new BaseFlowingFluid.Source(water.properties()));
        water.flowing = FLUIDS.register(id + "_flowing", () -> new BaseFlowingFluid.Flowing(water.properties()));
        water.block = ModBlocks.BLOCKS.registerBlock(id,
                props -> new LiquidBlock((net.minecraft.world.level.material.FlowingFluid) water.source.get(), props),
                () -> BlockBehaviour.Properties.of().replaceable().noCollision().strength(100.0F).noLootTable()
                        .pushReaction(PushReaction.DESTROY).liquid());
        return water;
    }

    public static void register(IEventBus modEventBus) {
        FLUID_TYPES.register(modEventBus);
        FLUIDS.register(modEventBus);
    }

    private ModFluids() {
    }
}
