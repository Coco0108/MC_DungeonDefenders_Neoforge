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
    public static final Liquid MAP_WATER = water("map_water");
    public static final Liquid WELL_WATER = water("well_water");
    /**
     * Les liquides de décor des lieux, posés tels quels dans leurs structures. Ils ne blessent pas, ne noient pas et ne
     * sont pas dans le tag « eau » : on y marche et saute comme dans l'air (le jeu ne change le déplacement que pour l'eau et la
     * lave). Le métal fondu éclaire.
     */
    public static final Liquid MOLTEN_METAL = liquid("molten_metal", properties -> properties.canDrown(false)
            .canExtinguish(false).canHydrate(false).supportsBoating(false).lightLevel(15).motionScale(0.003D), 15);
    public static final Liquid GREEN_POTION = liquid("green_potion", ModFluids::potion, 0);
    public static final Liquid PURPLE_POTION = liquid("purple_potion", ModFluids::potion, 0);
    /** L'ambre coulant d'Ambreval (bloc {@code amber_flow}) : sans danger, comme les potions, et faiblement lumineux. */
    public static final Liquid AMBER = liquid("amber_flow", ModFluids::potion, 4);

    /** Un liquide : son type, sa source, son écoulement et son bloc. */
    public static final class Liquid {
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

    private static FluidType.Properties potion(FluidType.Properties properties) {
        return properties.canDrown(false).canExtinguish(true).canHydrate(false).supportsBoating(false).motionScale(0.014D);
    }

    private static Liquid water(String id) {
        return liquid(id, properties -> properties.canDrown(true).canExtinguish(true).canHydrate(true).supportsBoating(true)
                .motionScale(0.014D), 0);
    }

    private static Liquid liquid(String id, java.util.function.UnaryOperator<FluidType.Properties> character, int light) {
        Liquid liquid = new Liquid();
        liquid.type = FLUID_TYPES.register(id, () -> new FluidType(character.apply(FluidType.Properties.create()
                .descriptionId("fluid.dungeon_defenders." + id)
                .canSwim(true).canConvertToSource(false).canPushEntity(true).fallDistanceModifier(0.0F)
                .sound(net.neoforged.neoforge.common.SoundAction.get("bucket_fill"),
                        net.minecraft.sounds.SoundEvents.BUCKET_FILL)
                .sound(net.neoforged.neoforge.common.SoundAction.get("bucket_empty"),
                        net.minecraft.sounds.SoundEvents.BUCKET_EMPTY))));
        liquid.source = FLUIDS.register(id, () -> new BaseFlowingFluid.Source(liquid.properties()));
        liquid.flowing = FLUIDS.register(id + "_flowing", () -> new BaseFlowingFluid.Flowing(liquid.properties()));
        liquid.block = ModBlocks.BLOCKS.registerBlock(id,
                props -> new LiquidBlock((net.minecraft.world.level.material.FlowingFluid) liquid.source.get(), props),
                () -> BlockBehaviour.Properties.of().replaceable().noCollision().strength(100.0F).noLootTable()
                        .lightLevel(state -> light).pushReaction(PushReaction.DESTROY).liquid());
        return liquid;
    }

    public static void register(IEventBus modEventBus) {
        FLUID_TYPES.register(modEventBus);
        FLUIDS.register(modEventBus);
    }

    private ModFluids() {
    }
}
