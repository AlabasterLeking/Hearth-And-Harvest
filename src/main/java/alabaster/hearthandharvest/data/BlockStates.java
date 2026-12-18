package alabaster.hearthandharvest.data;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.block.*;
import alabaster.hearthandharvest.common.block.trellis.TrellisBlock;
import alabaster.hearthandharvest.common.block.tree.HangingFruitBlock;
import alabaster.hearthandharvest.common.block.tree.PlacedFruitBlock;
import alabaster.hearthandharvest.common.block.tree.ThinLogBlock;
import alabaster.hearthandharvest.common.block.trellis.TrellisMaterial;
import alabaster.hearthandharvest.common.registry.HHModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.loaders.CompositeModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import vectorwing.farmersdelight.common.block.CabinetBlock;
import vectorwing.farmersdelight.common.block.PieBlock;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class BlockStates extends BlockStateProvider {

    public BlockStates(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, HearthAndHarvest.MODID, existingFileHelper);
    }

    private String blockName(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    public ResourceLocation resourceBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "block/" + path);
    }

    public ModelFile existingModel(String path) {
        return new ModelFile.ExistingModelFile(resourceBlock(path), models().existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        this.halfCabinetBlock(HHModBlocks.OAK_HALF_CABINET.get(), "oak");
        this.halfCabinetBlock(HHModBlocks.BIRCH_HALF_CABINET.get(), "birch");
        this.halfCabinetBlock(HHModBlocks.SPRUCE_HALF_CABINET.get(), "spruce");
        this.halfCabinetBlock(HHModBlocks.JUNGLE_HALF_CABINET.get(), "jungle");
        this.halfCabinetBlock(HHModBlocks.ACACIA_HALF_CABINET.get(), "acacia");
        this.halfCabinetBlock(HHModBlocks.DARK_OAK_HALF_CABINET.get(), "dark_oak");
        this.halfCabinetBlock(HHModBlocks.MANGROVE_HALF_CABINET.get(), "mangrove");
        this.halfCabinetBlock(HHModBlocks.CHERRY_HALF_CABINET.get(), "cherry");
        this.halfCabinetBlock(HHModBlocks.BAMBOO_HALF_CABINET.get(), "bamboo");
        this.halfCabinetBlock(HHModBlocks.CRIMSON_HALF_CABINET.get(), "crimson");
        this.halfCabinetBlock(HHModBlocks.WARPED_HALF_CABINET.get(), "warped");
        this.halfCabinetBlock(HHModBlocks.CINNAMON_HALF_CABINET.get(), "cinnamon");

        this.bottleRackBlock(HHModBlocks.OAK_BOTTLE_RACK.get(), "oak");
        this.bottleRackBlock(HHModBlocks.BIRCH_BOTTLE_RACK.get(), "birch");
        this.bottleRackBlock(HHModBlocks.SPRUCE_BOTTLE_RACK.get(), "spruce");
        this.bottleRackBlock(HHModBlocks.JUNGLE_BOTTLE_RACK.get(), "jungle");
        this.bottleRackBlock(HHModBlocks.ACACIA_BOTTLE_RACK.get(), "acacia");
        this.bottleRackBlock(HHModBlocks.DARK_OAK_BOTTLE_RACK.get(), "dark_oak");
        this.bottleRackBlock(HHModBlocks.MANGROVE_BOTTLE_RACK.get(), "mangrove");
        this.bottleRackBlock(HHModBlocks.CHERRY_BOTTLE_RACK.get(), "cherry");
        this.bottleRackBlock(HHModBlocks.BAMBOO_BOTTLE_RACK.get(), "bamboo");
        this.bottleRackBlock(HHModBlocks.CRIMSON_BOTTLE_RACK.get(), "crimson");
        this.bottleRackBlock(HHModBlocks.WARPED_BOTTLE_RACK.get(), "warped");
        this.bottleRackBlock(HHModBlocks.CINNAMON_BOTTLE_RACK.get(), "cinnamon");

        this.crateBlock(HHModBlocks.CHERRY_CRATE.get(), "cherry");
        this.crateBlock(HHModBlocks.BLUEBERRY_CRATE.get(), "blueberry");
        this.crateBlock(HHModBlocks.RASPBERRY_CRATE.get(), "raspberry");
        this.crateBlock(HHModBlocks.RED_GRAPE_CRATE.get(), "red_grape");
        this.crateBlock(HHModBlocks.GREEN_GRAPE_CRATE.get(), "green_grape");
        this.crateBlock(HHModBlocks.PEANUT_CRATE.get(), "peanut");
        this.crateBlock(HHModBlocks.CORN_CRATE.get(), "corn");
        this.crateBlock(HHModBlocks.APPLE_CRATE.get(), "apple");
        this.crateBlock(HHModBlocks.GOLDEN_APPLE_CRATE.get(), "golden_apple");
        this.crateBlock(HHModBlocks.GOLDEN_CARROT_CRATE.get(), "golden_carrot");
        this.crateBlock(HHModBlocks.GLISTERING_MELON_CRATE.get(), "glistering_melon");
        this.crateBlock(HHModBlocks.POISONOUS_POTATO_CRATE.get(), "poisonous_potato");
        this.crateBlock(HHModBlocks.ROTTEN_TOMATO_CRATE.get(), "rotten_tomato");
        this.crateBlock(HHModBlocks.GLOW_BERRY_CRATE.get(), "glow_berry");
        this.crateBlock(HHModBlocks.SWEET_BERRY_CRATE.get(), "sweet_berry");

        this.customStageBlock(HHModBlocks.RASPBERRY_BUSH.get(), resourceBlock("crop_cross"), "cross", BerryBushBlock.AGE, Arrays.asList(0, 1, 2, 3, 3));
        this.customStageBlock(HHModBlocks.BLUEBERRY_BUSH.get(), resourceBlock("crop_cross"), "cross", BerryBushBlock.AGE, Arrays.asList(0, 1, 2, 3, 3));
        this.customStageBlock(HHModBlocks.PEANUT_CROP.get(), mcLoc("crop"), "crop", PeanutBlock.AGE, Arrays.asList(0, 0, 1, 1, 2, 2, 2, 3));
        this.customStageBlock(HHModBlocks.COTTON_CROP.get(), resourceBlock("crop_cross"), "cross", CottonBlock.AGE, Arrays.asList(0, 0, 1, 1, 2, 2, 2, 3));

        this.pieBlock(HHModBlocks.RASPBERRY_PIE.get());
        this.pieBlock(HHModBlocks.BLUEBERRY_PIE.get());
        this.pieBlock(HHModBlocks.CHERRY_PIE.get());
        this.pieBlock(HHModBlocks.GRAPE_PIE.get());
        this.pieBlock(HHModBlocks.PEANUT_BUTTER_PIE.get());
        this.pieBlock(HHModBlocks.CHICKEN_POT_PIE.get());

        this.foodStackBlock(HHModBlocks.WAFFLE.get());
        this.foodStackBlock(HHModBlocks.PANCAKE.get());
        this.pizzaBlock(HHModBlocks.PIZZA.get());
        this.pizzaBlock(HHModBlocks.MEAT_PIZZA.get());
        this.pizzaBlock(HHModBlocks.VEGGIE_PIZZA.get());
        this.pizzaBlock(HHModBlocks.CHEESE_PIZZA.get());

        this.axisBlock((RotatedPillarBlock) HHModBlocks.ROPE_COIL.get());
        this.axisBlock((RotatedPillarBlock) HHModBlocks.COTTON_BALE.get());
        this.axisBlock((RotatedPillarBlock) HHModBlocks.SPOOL.get());
        this.axisBlock((RotatedPillarBlock) HHModBlocks.STICK_BRUSH.get());
        this.axisBlock((RotatedPillarBlock) HHModBlocks.SUGAR_CANE_BUNDLE.get());

        this.bagBlockSimple(HHModBlocks.SALT_BAG.get());
        this.bagBlockSimple(HHModBlocks.SUGAR_BAG.get());
        this.bagBlockSimple(HHModBlocks.GROUND_CINNAMON_BAG.get());
        this.bagBlockSimple(HHModBlocks.COCOA_BEAN_BAG.get());
        this.bagBlockSimple(HHModBlocks.GUNPOWDER_BAG.get());
        this.bagBlockSimple(HHModBlocks.CORN_KERNEL_BAG.get());
        this.bagBlockSimple(HHModBlocks.HOPS_BAG.get());
        this.bagBlockSimple(HHModBlocks.FLOUR_BAG.get());
        this.bagBlockCustom(HHModBlocks.MANURE_BAG.get());
        this.bagBlockSimple(HHModBlocks.FEATHER_BAG.get());

        this.simpleBlock(HHModBlocks.CHARCOAL_BLOCK.get());

        this.wildCropBlock(HHModBlocks.WILD_RED_GRAPES.get());
        this.wildCropBlock(HHModBlocks.WILD_HOPS.get());
        this.wildCropBlock(HHModBlocks.WILD_GREEN_GRAPES.get());
        this.wildCropBlock(HHModBlocks.WILD_PEANUTS.get());

        this.wildCropBlock(HHModBlocks.YELLOW_MUM.get());
        this.wildCropBlock(HHModBlocks.ORANGE_MUM.get());
        this.wildCropBlock(HHModBlocks.RED_MUM.get());
        this.wildCropBlock(HHModBlocks.BLUE_MUM.get());
        this.wildCropBlock(HHModBlocks.LIGHT_BLUE_MUM.get());
        this.wildCropBlock(HHModBlocks.PURPLE_MUM.get());
        this.wildCropBlock(HHModBlocks.PINK_MUM.get());
        this.wildCropBlock(HHModBlocks.WHITE_MUM.get());

        this.pottedFlower(HHModBlocks.POTTED_YELLOW_MUM.get(), HHModBlocks.YELLOW_MUM.get());
        this.pottedFlower(HHModBlocks.POTTED_ORANGE_MUM.get(), HHModBlocks.ORANGE_MUM.get());
        this.pottedFlower(HHModBlocks.POTTED_RED_MUM.get(), HHModBlocks.RED_MUM.get());
        this.pottedFlower(HHModBlocks.POTTED_BLUE_MUM.get(), HHModBlocks.BLUE_MUM.get());
        this.pottedFlower(HHModBlocks.POTTED_LIGHT_BLUE_MUM.get(), HHModBlocks.LIGHT_BLUE_MUM.get());
        this.pottedFlower(HHModBlocks.POTTED_PURPLE_MUM.get(), HHModBlocks.PURPLE_MUM.get());
        this.pottedFlower(HHModBlocks.POTTED_PINK_MUM.get(), HHModBlocks.PINK_MUM.get());
        this.pottedFlower(HHModBlocks.POTTED_WHITE_MUM.get(), HHModBlocks.WHITE_MUM.get());

        this.thinLogBlock(HHModBlocks.CINNAMON_LOG.get());
        this.thinLogBlock(HHModBlocks.STRIPPED_CINNAMON_LOG.get());
        this.simpleBlock(HHModBlocks.CINNAMON_LEAVES.get(),
                new ConfiguredModel(leavesModel("cinnamon_leaves"), 0, 0, false, 2),
                new ConfiguredModel(overlayLeavesModel("cinnamon_leaves_patch", "cinnamon_leaves")),
                new ConfiguredModel(overlayLeavesModel("cinnamon_leaves_patch_2", "cinnamon_leaves")),
                new ConfiguredModel(overlayLeavesModel("cinnamon_leaves_patch_3", "cinnamon_leaves")));
        this.wildCropBlock(HHModBlocks.CINNAMON_SAPLING.get());
        this.pottedFlower(HHModBlocks.POTTED_CINNAMON_SAPLING.get(), HHModBlocks.CINNAMON_SAPLING.get());

        this.thinLogBlock(HHModBlocks.APPLE_LOG.get());
        this.thinLogBlock(HHModBlocks.STRIPPED_APPLE_LOG.get());
        this.fruitLeavesBlock(HHModBlocks.APPLE_LEAVES.get(), mcLoc("block/oak_leaves"));
        this.hangingFruitBlock(HHModBlocks.HANGING_APPLE.get());
        this.hangingFruitBlock(HHModBlocks.HANGING_GOLDEN_APPLE.get());
        this.placedFruitBlock(HHModBlocks.PLACED_APPLE.get());
        this.placedFruitBlock(HHModBlocks.PLACED_GOLDEN_APPLE.get());
        this.wildCropBlock(HHModBlocks.APPLE_SAPLING.get());
        this.pottedFlower(HHModBlocks.POTTED_APPLE_SAPLING.get(), HHModBlocks.APPLE_SAPLING.get());

        this.thinLogBlock(HHModBlocks.FRUITING_CHERRY_LOG.get());
        this.thinLogBlock(HHModBlocks.STRIPPED_FRUITING_CHERRY_LOG.get());
        this.fruitLeavesBlock(HHModBlocks.FRUITING_CHERRY_LEAVES.get(), mcLoc("block/cherry_leaves"));
        this.hangingFruitBlock(HHModBlocks.HANGING_CHERRIES.get());
        this.wildCropBlock(HHModBlocks.FRUITING_CHERRY_SAPLING.get());
        this.pottedFlower(HHModBlocks.POTTED_FRUITING_CHERRY_SAPLING.get(), HHModBlocks.FRUITING_CHERRY_SAPLING.get());

        this.simpleBlock(HHModBlocks.CINNAMON_PLANKS.get());
        this.stairsBlock((StairBlock) HHModBlocks.CINNAMON_STAIRS.get(), resourceBlock("cinnamon_planks"));
        this.slabBlock((SlabBlock) HHModBlocks.CINNAMON_SLAB.get(), resourceBlock("cinnamon_planks"), resourceBlock("cinnamon_planks"));
        this.fenceBlock((FenceBlock) HHModBlocks.CINNAMON_FENCE.get(), resourceBlock("cinnamon_planks"));
        this.models().fenceInventory("cinnamon_fence_inventory", resourceBlock("cinnamon_planks"));
        this.fenceGateBlock((FenceGateBlock) HHModBlocks.CINNAMON_FENCE_GATE.get(), resourceBlock("cinnamon_planks"));
        this.doorBlock((DoorBlock) HHModBlocks.CINNAMON_DOOR.get(),
                doorModel("cinnamon", "bottom_left"), doorModel("cinnamon", "bottom_left_open"),
                doorModel("cinnamon", "bottom_right"), doorModel("cinnamon", "bottom_right_open"),
                doorModel("cinnamon", "top_left"), doorModel("cinnamon", "top_left_open"),
                doorModel("cinnamon", "top_right"), doorModel("cinnamon", "top_right_open"));
        this.trapdoorBlock((TrapDoorBlock) HHModBlocks.CINNAMON_TRAPDOOR.get(),
                trapdoorModel("cinnamon", "bottom"), trapdoorModel("cinnamon", "top"), trapdoorModel("cinnamon", "open"), true);
        this.buttonBlock((ButtonBlock) HHModBlocks.CINNAMON_BUTTON.get(), resourceBlock("cinnamon_planks"));
        this.models().buttonInventory("cinnamon_button_inventory", resourceBlock("cinnamon_planks"));
        this.pressurePlateBlock((PressurePlateBlock) HHModBlocks.CINNAMON_PRESSURE_PLATE.get(), resourceBlock("cinnamon_planks"));
        this.signBlock((StandingSignBlock) HHModBlocks.CINNAMON_SIGN.get(), (WallSignBlock) HHModBlocks.CINNAMON_WALL_SIGN.get(), resourceBlock("cinnamon_planks"));
        this.hangingSignBlock((CeilingHangingSignBlock) HHModBlocks.CINNAMON_HANGING_SIGN.get(), (WallHangingSignBlock) HHModBlocks.CINNAMON_WALL_HANGING_SIGN.get(), resourceBlock("stripped_cinnamon_log"));
        this.horizontalBlock(HHModBlocks.CINNAMON_CABINET.get(), state -> {
            String suffix = state.getValue(CabinetBlock.OPEN) ? "_open" : "";
            return models().orientable("cinnamon_cabinet" + suffix, resourceBlock("cinnamon_cabinet_side"), resourceBlock("cinnamon_cabinet_front" + suffix), resourceBlock("cinnamon_cabinet_top"));
        });

        this.jarBlock(HHModBlocks.JAR.get(), "jar");
        this.jarBlock(HHModBlocks.BLUEBERRY_JAM.get(), "blueberry_jam");
        this.jarBlock(HHModBlocks.CHERRY_JAM.get(), "cherry_jam");
        this.jarBlock(HHModBlocks.GRAPE_JAM.get(), "grape_jam");
        this.jarBlock(HHModBlocks.RASPBERRY_JAM.get(), "raspberry_jam");
        this.jarBlock(HHModBlocks.APPLE_JAM.get(), "apple_jam");
        this.jarBlock(HHModBlocks.SWEET_BERRY_JAM.get(), "sweet_berry_jam");
        this.jarBlock(HHModBlocks.GLOW_BERRY_JAM.get(), "glow_berry_jam");
        this.jarBlock(HHModBlocks.MELON_JAM.get(), "melon_jam");
        this.jarBlock(HHModBlocks.PLUM_JAM.get(), "plum_jam");
        this.jarBlock(HHModBlocks.CURRANT_JAM.get(), "currant_jam");
        this.jarBlock(HHModBlocks.ORANGE_MARMALADE.get(), "orange_marmalade");
        this.jarBlock(HHModBlocks.STRAWBERRY_JAM.get(), "strawberry_jam");
        this.jarBlock(HHModBlocks.PASSION_FRUIT_JAM.get(), "passion_fruit_jam");
        this.jarBlock(HHModBlocks.DRAGON_FRUIT_JAM.get(), "dragon_fruit_jam");
        this.jarBlock(HHModBlocks.BANANA_JAM.get(), "banana_jam");
        this.jarBlock(HHModBlocks.PEANUT_BUTTER.get(), "peanut_butter");
        this.jarBlock(HHModBlocks.PICKLED_BEETROOTS.get(), "pickled_beetroots");
        this.jarBlock(HHModBlocks.PICKLED_CABBAGE.get(), "pickled_cabbage");
        this.jarBlock(HHModBlocks.PICKLED_CARROTS.get(), "pickled_carrots");
        this.jarBlock(HHModBlocks.PICKLED_ONIONS.get(), "pickled_onions");
        this.jarBlock(HHModBlocks.PICKLED_POTATOES.get(), "pickled_potatoes");
        this.jarBlock(HHModBlocks.PICKLED_BULLET_PEPPERS.get(), "pickled_bullet_peppers");

        this.trellisBlock();
        this.cropTrellisBlock(); // TEMP: legacy crop trellis

        this.simpleBlock(HHModBlocks.SALT_BLOCK.get());
        this.simpleBlock(HHModBlocks.LIGHTLY_LICKED_SALT_BLOCK.get());
        this.simpleBlock(HHModBlocks.WELL_LICKED_SALT_BLOCK.get());
        this.simpleBlock(HHModBlocks.HEAVILY_LICKED_SALT_BLOCK.get());
        this.simpleBlock(HHModBlocks.POLISHED_SALT_BLOCK.get());
        this.stairsBlock((StairBlock) HHModBlocks.SALT_STAIRS.get(), resourceBlock("salt_block"));
        this.stairsBlock((StairBlock) HHModBlocks.POLISHED_SALT_STAIRS.get(), resourceBlock("polished_salt_block"));
        this.slabBlock((SlabBlock) HHModBlocks.SALT_SLAB.get(), resourceBlock("salt_block"), resourceBlock("salt_block"));
        this.slabBlock((SlabBlock) HHModBlocks.POLISHED_SALT_SLAB.get(), resourceBlock("polished_salt_block"), resourceBlock("polished_salt_block"));
        this.wallBlock((WallBlock) HHModBlocks.SALT_WALL.get(), resourceBlock("salt_block"));
        this.wallBlock((WallBlock) HHModBlocks.POLISHED_SALT_WALL.get(), resourceBlock("polished_salt_block"));

        this.saltDripBlock(HHModBlocks.SALT_DRIP.get());

        this.simpleBlock(HHModBlocks.MULCH.get());
        this.simpleBlock(HHModBlocks.MANURE_BLOCK.get());

        this.simpleBlock(HHModBlocks.MANURE_BRICKS_BLOCK.get());
        this.simpleBlock(HHModBlocks.POLISHED_MANURE.get());
        this.stairsBlock((StairBlock) HHModBlocks.MANURE_BRICK_STAIRS.get(), resourceBlock("manure_bricks"));
        this.stairsBlock((StairBlock) HHModBlocks.POLISHED_MANURE_STAIRS.get(), resourceBlock("polished_manure"));
        this.slabBlock((SlabBlock) HHModBlocks.MANURE_BRICK_SLAB.get(), resourceBlock("manure_bricks"), resourceBlock("manure_bricks"));
        this.slabBlock((SlabBlock) HHModBlocks.POLISHED_MANURE_SLAB.get(), resourceBlock("polished_manure"), resourceBlock("polished_manure"));
        this.wallBlock((WallBlock) HHModBlocks.MANURE_BRICK_WALL.get(), resourceBlock("manure_bricks"));
        this.wallBlock((WallBlock) HHModBlocks.POLISHED_MANURE_WALL.get(), resourceBlock("polished_manure"));
    }

    // --- Trellis ---

    private ModelFile trellisModel(String suffix, TrellisMaterial material) {
        boolean isFlat = suffix.equals("flat") || suffix.equals("top");
        String name = "trellis_" + material.id + "_" + suffix;
        BlockModelBuilder builder = models().getBuilder(name)
                .parent(models().getExistingFile(resourceBlock("trellis/base/trellis_" + suffix)));
        if (isFlat) {
            builder.texture("wood_flat", resourceBlock(material.flatTexture));
        } else {
            builder.texture("wood", resourceBlock(material.woodTexture));
        }
        return builder;
    }

    private void addTrellisStructureParts(MultiPartBlockStateBuilder b) {
        for (TrellisMaterial m : TrellisMaterial.values()) {
            b.part().modelFile(trellisModel("middle_ew", m)).addModel()
                    .condition(TrellisBlock.MIDDLE_EW, true).condition(TrellisBlock.MATERIAL, m).end();
            b.part().modelFile(trellisModel("middle_ns", m)).addModel()
                    .condition(TrellisBlock.MIDDLE_NS, true).condition(TrellisBlock.MATERIAL, m).end();
        }
        for (TrellisMaterial m : TrellisMaterial.values()) {
            b.part().modelFile(trellisModel("side_ns", m)).rotationY(90).addModel()
                    .condition(TrellisBlock.SIDE_NORTH, true).condition(TrellisBlock.MATERIAL, m).end();
            b.part().modelFile(trellisModel("side_ns", m)).rotationY(270).addModel()
                    .condition(TrellisBlock.SIDE_SOUTH, true).condition(TrellisBlock.MATERIAL, m).end();
            b.part().modelFile(trellisModel("side_ew", m)).rotationY(90).addModel()
                    .condition(TrellisBlock.SIDE_EAST, true).condition(TrellisBlock.MATERIAL, m).end();
            b.part().modelFile(trellisModel("side_ew", m)).rotationY(270).addModel()
                    .condition(TrellisBlock.SIDE_WEST, true).condition(TrellisBlock.MATERIAL, m).end();
        }
        for (TrellisMaterial m : TrellisMaterial.values()) {
            b.part().modelFile(trellisModel("flat", m)).addModel()
                    .condition(TrellisBlock.HAS_FLAT, true).condition(TrellisBlock.MATERIAL, m).end();
            b.part().modelFile(trellisModel("top", m)).addModel()
                    .condition(TrellisBlock.HAS_TOP, true).condition(TrellisBlock.MATERIAL, m).end();
        }
    }

    private void trellisBlock() {
        addTrellisStructureParts(getMultipartBuilder(HHModBlocks.TRELLIS.get()));
    }

    // TEMP: blockstates for the legacy crop trellis, goes when CROP_TRELLIS does
    private void cropTrellisBlock() {
        addTrellisStructureParts(getMultipartBuilder(HHModBlocks.CROP_TRELLIS.get()));
    }

    public void customStageBlock(Block block, @Nullable ResourceLocation parent, String textureKey, IntegerProperty ageProperty, List<Integer> suffixes, Property<?>... ignored) {
        getVariantBuilder(block)
                .forAllStatesExcept(state -> {
                    int ageSuffix = state.getValue(ageProperty);
                    String stageName = blockName(block) + "_stage";
                    stageName += suffixes.isEmpty() ? ageSuffix : suffixes.get(Math.min(suffixes.size(), ageSuffix));
                    if (parent == null) {
                        return ConfiguredModel.builder()
                                .modelFile(models().cross(stageName, resourceBlock(stageName)).renderType("cutout")).build();
                    }
                    return ConfiguredModel.builder()
                            .modelFile(models().singleTexture(stageName, parent, textureKey, resourceBlock(stageName)).renderType("cutout")).build();
                }, ignored);
    }

    public ResourceLocation fdBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath("farmersdelight", "block/" + path);
    }

    public void halfCabinetBlock(Block block, String woodType) {
        this.horizontalBlock(block, state -> {
            String suffix = state.getValue(CabinetBlock.OPEN) ? "_open" : "";
            String modelName = woodType + "_half_cabinet" + suffix;
            boolean isOak = isLocalWood(woodType);
            return models().getBuilder(modelName)
                    .parent(existingModel("half_cabinet"))
                    .texture("front", isOak ? resourceBlock(woodType + "_cabinet_front" + suffix)
                            : fdBlock(woodType + "_cabinet_front" + suffix))
                    .texture("side",  resourceBlock(woodType + "_half_cabinet_side"))
                    .texture("top",   resourceBlock(woodType + "_half_cabinet_top"))
                    .texture("back",  isOak ? resourceBlock(woodType + "_cabinet_side")
                            : fdBlock(woodType + "_cabinet_side"));
        });
    }

    public void bottleRackBlock(Block block, String woodType) {
        this.horizontalBlock(block, state -> {
            String modelName = woodType + "_bottle_rack";
            boolean isOak = isLocalWood(woodType);
            return models().getBuilder(modelName)
                    .parent(existingModel("bottle_rack"))
                    .texture("side",     isOak ? resourceBlock(woodType + "_cabinet_side")
                            : fdBlock(woodType + "_cabinet_side"))
                    .texture("rack_side", resourceBlock(woodType + "_half_cabinet_side"))
                    .texture("rack_top",  resourceBlock(woodType + "_half_cabinet_top"));
        });
    }

    private boolean isLocalWood(String woodType) {
        return woodType.equals("oak") || woodType.equals("cinnamon");
    }

    public void wildCropBlock(Block block) {
        this.wildCropBlock(block, false);
    }

    public void wildCropBlock(Block block, boolean isBushCrop) {
        if (isBushCrop) {
            this.simpleBlock(block, models().singleTexture(blockName(block), resourceBlock("bush_crop"), "crop", resourceBlock(blockName(block))).renderType("cutout"));
        } else {
            this.simpleBlock(block, models().cross(blockName(block), resourceBlock(blockName(block))).renderType("cutout"));
        }
    }

    public void thinLogBlock(Block block) {
        String name = blockName(block);
        ModelFile log = models().withExistingParent(name, modLoc("block/thin_log"))
                .texture("side", resourceBlock(name))
                .texture("end", resourceBlock(name + "_top"));
        ModelFile branch = models().withExistingParent(name + "_branch", modLoc("block/thin_log_branch"))
                .texture("side", resourceBlock(name))
                .texture("end", resourceBlock(name + "_top"));
        ModelFile connection = models().withExistingParent(name + "_connection", modLoc("block/thin_log_connection"))
                .texture("side", resourceBlock(name));
        MultiPartBlockStateBuilder state = getMultipartBuilder(block);
        state.part().modelFile(log).addModel().condition(ThinLogBlock.AXIS, Direction.Axis.Y).end();
        state.part().modelFile(log).rotationX(90).addModel().condition(ThinLogBlock.AXIS, Direction.Axis.Z).end();
        state.part().modelFile(log).rotationX(90).rotationY(90).addModel().condition(ThinLogBlock.AXIS, Direction.Axis.X).end();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            int rotation = ((int) direction.toYRot() + 180) % 360;
            state.part().modelFile(branch).rotationY(rotation).addModel()
                    .condition(ThinLogBlock.AXIS, Direction.Axis.Y).condition(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), true).end();
        }
        for (Direction direction : Direction.values()) {
            int x = direction == Direction.UP ? 270 : direction == Direction.DOWN ? 90 : 0;
            int y = direction.getAxis().isHorizontal() ? ((int) direction.toYRot() + 180) % 360 : 0;
            state.part().modelFile(connection).rotationX(x).rotationY(y).addModel()
                    .condition(ThinLogBlock.connection(direction), true).end();
        }
    }

    public ModelFile doorModel(String woodType, String part) {
        return models().withExistingParent(woodType + "_door_" + part, modLoc("block/template_door_" + part))
                .texture("bottom", resourceBlock(woodType + "_door_bottom"))
                .texture("top", resourceBlock(woodType + "_door_top"))
                .texture("side", resourceBlock(woodType + "_door_side"))
                .renderType("cutout");
    }

    public ModelFile trapdoorModel(String woodType, String part) {
        return models().withExistingParent(woodType + "_trapdoor_" + part, modLoc("block/template_trapdoor_" + part))
                .texture("texture", resourceBlock(woodType + "_trapdoor"))
                .texture("side", resourceBlock(woodType + "_trapdoor_side"))
                .renderType("cutout");
    }

    public ModelFile leavesModel(String name) {
        return models().withExistingParent(name, mcLoc("block/leaves")).texture("all", resourceBlock(name)).renderType("cutout_mipped");
    }

    public void fruitLeavesBlock(Block block, ResourceLocation leaves) {
        String name = blockName(block);
        simpleBlock(block, models().withExistingParent(name, modLoc("block/template_leaves_overlay"))
                .texture("all", leaves)
                .texture("overlay", resourceBlock(name + "_flowers"))
                .renderType("cutout_mipped"));
    }

    public void hangingFruitBlock(Block block) {
        getVariantBuilder(block).forAllStates(state -> {
            ModelFile model = existingModel(blockName(block) + "_stage" + state.getValue(HangingFruitBlock.AGE));
            return new ConfiguredModel[]{
                    new ConfiguredModel(model),
                    new ConfiguredModel(model, 0, 90, false),
                    new ConfiguredModel(model, 0, 180, false),
                    new ConfiguredModel(model, 0, 270, false)
            };
        });
    }

    public void placedFruitBlock(Block block) {
        getVariantBuilder(block).forAllStates(state -> {
            int count = state.getValue(PlacedFruitBlock.COUNT);
            return ConfiguredModel.builder()
                    .modelFile(existingModel(count == 1 ? blockName(block) : blockName(block) + "_" + count))
                    .rotationY(((int) state.getValue(PlacedFruitBlock.FACING).toYRot() + 180) % 360)
                    .build();
        });
    }

    public ModelFile overlayLeavesModel(String name, String base) {
        return models().withExistingParent(name, modLoc("block/template_leaves_overlay"))
                .texture("all", resourceBlock(base))
                .texture("overlay", resourceBlock(name))
                .renderType("cutout_mipped");
    }

    public void pottedFlower(Block pottedBlock, Block flowerBlock) {
        simpleBlock(pottedBlock,
                models().withExistingParent(blockName(pottedBlock), mcLoc("block/flower_pot_cross"))
                        .texture("plant", resourceBlock(blockName(flowerBlock)))
                        .renderType("cutout"));
    }

    public void crateBlock(Block block, String cropName) {
        this.simpleBlock(block,
                models().cubeBottomTop(blockName(block),
                        resourceBlock(cropName + "_crate_side"),
                        resourceBlock("crate_bottom"),
                        resourceBlock(cropName + "_crate_top")));
    }

    public void bagBlockSimple(Block block) {
        bagBlock(block, true, true, true);
    }

    public void bagBlockCustom(Block block) {
        bagBlock(block, false, false, false);
    }

    public void bagBlock(Block block, boolean defaultSide, boolean defaultSideTied, boolean defaultBottom) {
        String bagName = blockName(block);
        ResourceLocation top = resourceBlock(bagName + "_top");
        ResourceLocation bottom = resourceBlock(defaultBottom ? "bag_bottom" : bagName + "_bottom");
        ResourceLocation sideTied = resourceBlock(defaultSideTied ? "bag_side_tied" : bagName + "_side_tied");
        ResourceLocation side = resourceBlock(defaultSide ? "bag_side" : bagName + "_side");
        this.simpleBlock(block, models().withExistingParent(bagName, mcLoc("block/cube"))
                .texture("particle", top)
                .texture("down", bottom)
                .texture("up", top)
                .texture("north", sideTied)
                .texture("south", sideTied)
                .texture("east", side)
                .texture("west", side));
    }

    public void foodStackBlock(Block block) {
        String name = blockName(block);
        getVariantBuilder(block).forAllStates(state -> {
            int count = state.getValue(FoodStackBlock.COUNT);
            ModelFile model;
            if (state.getValue(FoodStackBlock.SYRUP)) {
                model = models().getBuilder(name + "_stack" + count + "_syrup")
                        .texture("particle", resourceBlock(name + "_top"))
                        .customLoader(CompositeModelBuilder::begin)
                        .child("stack", models().nested()
                                .parent(models().getExistingFile(resourceBlock("template_food_stack" + count)))
                                .texture("top", resourceBlock(name + "_top"))
                                .texture("side", resourceBlock(name + "_side"))
                                .texture("bottom", resourceBlock(name + "_bottom"))
                                .renderType("solid"))
                        .child("syrup", models().nested()
                                .parent(models().getExistingFile(resourceBlock("template_food_syrup" + count)))
                                .texture("syrup_top", resourceBlock("syrup_drizzle_top"))
                                .texture("syrup_side", resourceBlock("syrup_drizzle_side"))
                                .renderType("translucent"))
                        .end();
            } else {
                model = models().withExistingParent(name + "_stack" + count, resourceBlock("template_food_stack" + count))
                        .texture("top", resourceBlock(name + "_top"))
                        .texture("side", resourceBlock(name + "_side"))
                        .texture("bottom", resourceBlock(name + "_bottom"))
                        .texture("particle", resourceBlock(name + "_top"));
            }
            return ConfiguredModel.builder()
                    .modelFile(model)
                    .rotationY(((int) state.getValue(FoodStackBlock.FACING).toYRot() + 180) % 360)
                    .build();
        });
    }

    public void pizzaBlock(Block block) {
        getVariantBuilder(block)
                .forAllStates(state -> {
                    int bites = state.getValue(PieBlock.BITES);
                    String suffix = bites > 0 ? "_slice" + bites : "";
                    return ConfiguredModel.builder()
                            .modelFile(existingModel(blockName(block) + suffix))
                            .rotationY((int) state.getValue(PieBlock.FACING).toYRot() % 360)
                            .build();
                });
    }

    public void pieBlock(Block block) {
        getVariantBuilder(block)
                .forAllStates(state -> {
                    int bites = state.getValue(PieBlock.BITES);
                    String suffix = bites > 0 ? "_slice" + bites : "";
                    return ConfiguredModel.builder()
                            .modelFile(existingModel(blockName(block) + suffix))
                            .rotationY(((int) state.getValue(PieBlock.FACING).toYRot() + 180) % 360)
                            .build();
                });
    }

    public void jarBlock(Block block, String jarType) {
        simpleBlock(block, models().getExistingFile(resourceBlock(jarType)));
    }

    public void saltDripBlock(Block block) {
        Map<SaltDripBlock.SaltDripThickness, ModelFile> dripModels =
                new java.util.EnumMap<>(SaltDripBlock.SaltDripThickness.class);

        for (SaltDripBlock.SaltDripThickness thickness : SaltDripBlock.SaltDripThickness.values()) {
            String name = "salt_drip_" + thickness.getSerializedName();
            dripModels.put(thickness,
                    models().cross(name, resourceBlock(name)).renderType("cutout"));
        }

        getVariantBuilder(block).forAllStates(state -> {
            SaltDripBlock.SaltDripThickness thickness = state.getValue(SaltDripBlock.THICKNESS);
            Direction tipDir = state.getValue(SaltDripBlock.TIP_DIRECTION);

            return ConfiguredModel.builder()
                    .modelFile(dripModels.get(thickness))
                    .rotationX(tipDir == Direction.UP ? 180 : 0)
                    .build();
        });
    }
}