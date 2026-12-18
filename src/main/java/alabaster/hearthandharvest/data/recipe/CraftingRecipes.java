package alabaster.hearthandharvest.data.recipe;

import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementHolder;
import java.util.Map;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.ItemStack;
import alabaster.hearthandharvest.common.item.FertilizerBagItem;
import alabaster.hearthandharvest.common.item.VintageHelper;
import alabaster.hearthandharvest.common.crafting.VintageIngredient;
import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.registry.HHModDataComponents;
import alabaster.hearthandharvest.common.registry.HHModBlocks;
import alabaster.hearthandharvest.common.registry.HHModItems;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.EnterBlockTrigger;
import alabaster.hearthandharvest.common.tag.HHCommonTags;
import alabaster.hearthandharvest.common.tag.HHModTags;
import alabaster.hearthandharvest.data.builder.ShapelessRemainderRecipeBuilder;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.common.tag.ModTags;

public class CraftingRecipes
{
    public static final Ingredient WATER_BOTTLE = new Ingredient(DataComponentIngredient.of(false, DataComponents.POTION_CONTENTS, new PotionContents(Potions.WATER), Items.POTION).getCustomIngredient());

    public static void register(RecipeOutput output) {
        recipesBlocks(output);
        recipesTools(output);
        recipesMaterials(output);
        recipesFoodstuffs(output);
        cheeseWheelFromSlices(output, HHModItems.CHEESE_SLICE.get(), HHModItems.CHEESE_WHEEL.get());
        cheeseWheelFromSlices(output, HHModItems.GOAT_CHEESE_SLICE.get(), HHModItems.GOAT_CHEESE_WHEEL.get());
    }

    private static void cheeseWheelFromSlices(RecipeOutput output, Item slice, Item wheel) {
        String name = BuiltInRegistries.ITEM.getKey(wheel).getPath();
        for (int vintage = 0; vintage <= VintageHelper.MAX_VINTAGE; vintage++) {
            String path = (vintage == 0 ? name : name + "_" + VintageHelper.STAGE_NAMES[vintage - 1]) + "_from_slices";
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, path);
            ShapedRecipePattern pattern = ShapedRecipePattern.of(Map.of('#', new VintageIngredient(slice, vintage).toVanilla()), "##", "##");
            ShapedRecipe recipe = new ShapedRecipe("", CraftingBookCategory.MISC, pattern, VintageHelper.withVintage(new ItemStack(wheel), vintage));
            AdvancementHolder advancement = output.advancement()
                    .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                    .addCriterion("has_slice", InventoryChangeTrigger.TriggerInstance.hasItems(slice))
                    .rewards(AdvancementRewards.Builder.recipe(id))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .build(id.withPrefix("recipes/food/"));
            output.accept(id, recipe, advancement);
        }
    }

    private static void recipesBlocks(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModItems.TREE_TAPPER.get(), 1)
                .pattern(" I ")
                .pattern("SBS")
                .pattern(" S ")
                .define('B', Items.BUCKET)
                .define('I', Items.IRON_INGOT)
                .define('S', ItemTags.WOODEN_SLABS)
                .unlockedBy("has_iron", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_INGOT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModItems.CASK.get(), 1)
                .pattern("SSS")
                .pattern("C C")
                .pattern("SSS")
                .define('C', Items.COPPER_INGOT)
                .define('S', ItemTags.WOODEN_SLABS)
                .unlockedBy("has_copper", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COPPER_INGOT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModItems.KEG.get(), 1)
                .pattern("PCP")
                .pattern("C C")
                .pattern("PCP")
                .define('C', Items.COPPER_INGOT)
                .define('P', ItemTags.PLANKS)
                .unlockedBy("has_copper", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COPPER_INGOT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModItems.STOMPING_BASIN.get(), 1)
                .pattern("C C")
                .pattern("PSP")
                .define('C', Items.COPPER_INGOT)
                .define('S', ItemTags.WOODEN_SLABS)
                .define('P', ItemTags.PLANKS)
                .unlockedBy("has_copper", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COPPER_INGOT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModItems.SPRINKLER.get(), 1)
                .pattern("CCC")
                .pattern(" C ")
                .pattern("SSS")
                .define('C', Items.COPPER_INGOT)
                .define('S', ItemTags.WOODEN_SLABS)
                .unlockedBy("has_copper", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COPPER_INGOT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModItems.TRELLIS.get(), 4)
                .pattern(" S ")
                .pattern("SSS")
                .pattern(" S ")
                .define('S', Items.STICK)
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModItems.BAMBOO_TRELLIS.get(), 4)
                .pattern(" S ")
                .pattern("SSS")
                .pattern(" S ")
                .define('S', Items.BAMBOO)
                .unlockedBy("has_bamboo", InventoryChangeTrigger.TriggerInstance.hasItems(Items.BAMBOO))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModItems.JAR.get(), 4)
                .pattern(" C ")
                .pattern("G G")
                .pattern("GGG")
                .define('G', Items.GLASS_PANE)
                .define('C', ModItems.CANVAS.get())
                .unlockedBy("has_glass_pane", InventoryChangeTrigger.TriggerInstance.hasItems(Items.GLASS_PANE))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModItems.JUG.get(), 1)
                .pattern(" I ")
                .pattern("IBI")
                .pattern("IBI")
                .define('I', Items.IRON_INGOT)
                .define('B', Items.BUCKET)
                .unlockedBy("has_iron", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_INGOT))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.JUG.get(), 1)
                .requires(HHModItems.JUG.get())
                .unlockedBy("has_jug", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.JUG.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "jug_cleaning"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.COUNTER.get())
                .pattern("ii")
                .pattern("BB")
                .pattern("BB")
                .define('i', Tags.Items.INGOTS_IRON)
                .define('B', Items.BRICK)
                .unlockedBy("has_brick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.BRICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.PREP_TABLE.get())
                .pattern("iii")
                .pattern("BCB")
                .pattern("BBB")
                .define('i', Tags.Items.INGOTS_IRON)
                .define('C', Items.CRAFTING_TABLE)
                .define('B', Items.BRICK)
                .unlockedBy("has_crafting_table", InventoryChangeTrigger.TriggerInstance.hasItems(Items.CRAFTING_TABLE))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.DRAWER.get())
                .pattern("iii")
                .pattern("BCB")
                .pattern("BBB")
                .define('i', Tags.Items.INGOTS_IRON)
                .define('C', ModTags.Items.CABINETS_WOODEN)
                .define('B', Items.BRICK)
                .unlockedBy("has_brick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.BRICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.BASIN.get())
                .pattern("iii")
                .pattern("BCB")
                .pattern("BBB")
                .define('i', Tags.Items.INGOTS_IRON)
                .define('C', Items.CAULDRON)
                .define('B', Items.BRICK)
                .unlockedBy("has_brick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.BRICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.NEST.get())
                .pattern("SSS")
                .pattern("sss")
                .define('S', ModItems.STRAW.get())
                .define('s', Items.STICK)
                .unlockedBy("has_straw", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.STRAW.get()))
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.SCARECROW.get())
                .pattern(" f ")
                .pattern("sHs")
                .pattern(" s ")
                .define('f', HHModItems.FARMERS_HAT.get())
                .define('s', Items.STICK)
                .define('H', Items.HAY_BLOCK)
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .unlockedBy("has_hay_block", InventoryChangeTrigger.TriggerInstance.hasItems(Items.HAY_BLOCK))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.HAY_RUG.get(), 4)
                .requires(Items.HAY_BLOCK)
                .requires(Items.HAY_BLOCK)
                .unlockedBy("has_hay_block", InventoryChangeTrigger.TriggerInstance.hasItems(Items.HAY_BLOCK))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.STRAW_RUG.get(), 4)
                .requires(ModItems.STRAW_BALE.get())
                .requires(ModItems.STRAW_BALE.get())
                .unlockedBy("has_straw_bale", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.STRAW_BALE.get()))
                .save(output);

        // Cabinets
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.OAK_CABINET.get(), 1)
                .requires(HHModItems.OAK_HALF_CABINET.get())
                .requires(HHModItems.OAK_HALF_CABINET.get())
                .unlockedBy("has_oak_half_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.OAK_HALF_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "oak_cabinet_from_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.SPRUCE_CABINET.get(), 1)
                .requires(HHModItems.SPRUCE_HALF_CABINET.get())
                .requires(HHModItems.SPRUCE_HALF_CABINET.get())
                .unlockedBy("has_spruce_half_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.SPRUCE_HALF_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "spruce_cabinet_from_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.BIRCH_CABINET.get(), 1)
                .requires(HHModItems.BIRCH_HALF_CABINET.get())
                .requires(HHModItems.BIRCH_HALF_CABINET.get())
                .unlockedBy("has_birch_half_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.BIRCH_HALF_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "birch_cabinet_from_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.JUNGLE_CABINET.get(), 1)
                .requires(HHModItems.JUNGLE_HALF_CABINET.get())
                .requires(HHModItems.JUNGLE_HALF_CABINET.get())
                .unlockedBy("has_jungle_half_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.JUNGLE_HALF_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "jungle_cabinet_from_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.ACACIA_CABINET.get(), 1)
                .requires(HHModItems.ACACIA_HALF_CABINET.get())
                .requires(HHModItems.ACACIA_HALF_CABINET.get())
                .unlockedBy("has_acacia_half_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.ACACIA_HALF_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "acacia_cabinet_from_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.DARK_OAK_CABINET.get(), 1)
                .requires(HHModItems.DARK_OAK_HALF_CABINET.get())
                .requires(HHModItems.DARK_OAK_HALF_CABINET.get())
                .unlockedBy("has_dark_oak_half_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.DARK_OAK_HALF_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "dark_oak_cabinet_from_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.MANGROVE_CABINET.get(), 1)
                .requires(HHModItems.MANGROVE_HALF_CABINET.get())
                .requires(HHModItems.MANGROVE_HALF_CABINET.get())
                .unlockedBy("has_mangrove_half_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.MANGROVE_HALF_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "mangrove_cabinet_from_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.CHERRY_CABINET.get(), 1)
                .requires(HHModItems.CHERRY_HALF_CABINET.get())
                .requires(HHModItems.CHERRY_HALF_CABINET.get())
                .unlockedBy("has_cherry_half_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CHERRY_HALF_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "cherry_cabinet_from_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.BAMBOO_CABINET.get(), 1)
                .requires(HHModItems.BAMBOO_HALF_CABINET.get())
                .requires(HHModItems.BAMBOO_HALF_CABINET.get())
                .unlockedBy("has_bamboo_half_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.BAMBOO_HALF_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "bamboo_cabinet_from_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.CRIMSON_CABINET.get(), 1)
                .requires(HHModItems.CRIMSON_HALF_CABINET.get())
                .requires(HHModItems.CRIMSON_HALF_CABINET.get())
                .unlockedBy("has_crimson_half_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CRIMSON_HALF_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "crimson_cabinet_from_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.WARPED_CABINET.get(), 1)
                .requires(HHModItems.WARPED_HALF_CABINET.get())
                .requires(HHModItems.WARPED_HALF_CABINET.get())
                .unlockedBy("has_warped_half_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.WARPED_HALF_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "warped_cabinet_from_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.CINNAMON_CABINET.get(), 1)
                .requires(HHModItems.CINNAMON_HALF_CABINET.get())
                .requires(HHModItems.CINNAMON_HALF_CABINET.get())
                .unlockedBy("has_cinnamon_half_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CINNAMON_HALF_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "cinnamon_cabinet_from_halves"));

        // Half-Cabinets
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.OAK_HALF_CABINET.get(), 2)
                .requires(ModItems.OAK_CABINET.get())
                .requires(ModItems.OAK_CABINET.get())
                .unlockedBy("has_oak_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.OAK_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "oak_cabinet_into_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.SPRUCE_HALF_CABINET.get(), 2)
                .requires(ModItems.SPRUCE_CABINET.get())
                .requires(ModItems.SPRUCE_CABINET.get())
                .unlockedBy("has_spruce_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SPRUCE_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "spruce_cabinet_into_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.BIRCH_HALF_CABINET.get(), 2)
                .requires(ModItems.BIRCH_CABINET.get())
                .requires(ModItems.BIRCH_CABINET.get())
                .unlockedBy("has_birch_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.BIRCH_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "birch_cabinet_into_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.JUNGLE_HALF_CABINET.get(), 2)
                .requires(ModItems.JUNGLE_CABINET.get())
                .requires(ModItems.JUNGLE_CABINET.get())
                .unlockedBy("has_jungle_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.JUNGLE_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "jungle_cabinet_into_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.ACACIA_HALF_CABINET.get(), 2)
                .requires(ModItems.ACACIA_CABINET.get())
                .requires(ModItems.ACACIA_CABINET.get())
                .unlockedBy("has_acacia_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.ACACIA_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "acacia_cabinet_into_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.DARK_OAK_HALF_CABINET.get(), 2)
                .requires(ModItems.DARK_OAK_CABINET.get())
                .requires(ModItems.DARK_OAK_CABINET.get())
                .unlockedBy("has_dark_oak_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.DARK_OAK_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "dark_oak_cabinet_into_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.MANGROVE_HALF_CABINET.get(), 2)
                .requires(ModItems.MANGROVE_CABINET.get())
                .requires(ModItems.MANGROVE_CABINET.get())
                .unlockedBy("has_mangrove_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.MANGROVE_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "mangrove_cabinet_into_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.CHERRY_HALF_CABINET.get(), 2)
                .requires(ModItems.CHERRY_CABINET.get())
                .requires(ModItems.CHERRY_CABINET.get())
                .unlockedBy("has_cherry_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.CHERRY_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "cherry_cabinet_into_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.BAMBOO_HALF_CABINET.get(), 2)
                .requires(ModItems.BAMBOO_CABINET.get())
                .requires(ModItems.BAMBOO_CABINET.get())
                .unlockedBy("has_bamboo_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.BAMBOO_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "bamboo_cabinet_into_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.CRIMSON_HALF_CABINET.get(), 2)
                .requires(ModItems.CRIMSON_CABINET.get())
                .requires(ModItems.CRIMSON_CABINET.get())
                .unlockedBy("has_crimson_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.CRIMSON_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "crimson_cabinet_into_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.WARPED_HALF_CABINET.get(), 2)
                .requires(ModItems.WARPED_CABINET.get())
                .requires(ModItems.WARPED_CABINET.get())
                .unlockedBy("has_warped_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.WARPED_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "warped_cabinet_into_halves"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, HHModItems.CINNAMON_HALF_CABINET.get(), 2)
                .requires(HHModItems.CINNAMON_CABINET.get())
                .requires(HHModItems.CINNAMON_CABINET.get())
                .unlockedBy("has_cinnamon_cabinet", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CINNAMON_CABINET.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "cinnamon_cabinet_into_halves"));

        // Bottle Racks
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.OAK_BOTTLE_RACK.get())
                .pattern("HSH")
                .pattern("SSS")
                .pattern("HSH")
                .define('S', Items.STICK)
                .define('H', Blocks.OAK_SLAB)
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.BIRCH_BOTTLE_RACK.get())
                .pattern("HSH")
                .pattern("SSS")
                .pattern("HSH")
                .define('S', Items.STICK)
                .define('H', Blocks.BIRCH_SLAB)
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.SPRUCE_BOTTLE_RACK.get())
                .pattern("HSH")
                .pattern("SSS")
                .pattern("HSH")
                .define('S', Items.STICK)
                .define('H', Blocks.SPRUCE_SLAB)
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.JUNGLE_BOTTLE_RACK.get())
                .pattern("HSH")
                .pattern("SSS")
                .pattern("HSH")
                .define('S', Items.STICK)
                .define('H', Blocks.JUNGLE_SLAB)
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.ACACIA_BOTTLE_RACK.get())
                .pattern("HSH")
                .pattern("SSS")
                .pattern("HSH")
                .define('S', Items.STICK)
                .define('H', Blocks.ACACIA_SLAB)
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.DARK_OAK_BOTTLE_RACK.get())
                .pattern("HSH")
                .pattern("SSS")
                .pattern("HSH")
                .define('S', Items.STICK)
                .define('H', Blocks.DARK_OAK_SLAB)
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.MANGROVE_BOTTLE_RACK.get())
                .pattern("HSH")
                .pattern("SSS")
                .pattern("HSH")
                .define('S', Items.STICK)
                .define('H', Blocks.MANGROVE_SLAB)
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.CHERRY_BOTTLE_RACK.get())
                .pattern("HSH")
                .pattern("SSS")
                .pattern("HSH")
                .define('S', Items.STICK)
                .define('H', Blocks.CHERRY_SLAB)
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.BAMBOO_BOTTLE_RACK.get())
                .pattern("HSH")
                .pattern("SSS")
                .pattern("HSH")
                .define('S', Items.STICK)
                .define('H', Blocks.BAMBOO_SLAB)
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.CRIMSON_BOTTLE_RACK.get())
                .pattern("HSH")
                .pattern("SSS")
                .pattern("HSH")
                .define('S', Items.STICK)
                .define('H', Blocks.CRIMSON_SLAB)
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.WARPED_BOTTLE_RACK.get())
                .pattern("HSH")
                .pattern("SSS")
                .pattern("HSH")
                .define('S', Items.STICK)
                .define('H', Blocks.WARPED_SLAB)
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.CINNAMON_BOTTLE_RACK.get())
                .pattern("HSH")
                .pattern("SSS")
                .pattern("HSH")
                .define('S', Items.STICK)
                .define('H', HHModItems.CINNAMON_SLAB.get())
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);

        // Fruit Tree Logs
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, Items.OAK_PLANKS, 2)
                .requires(Ingredient.of(HHModItems.APPLE_LOG.get(), HHModItems.STRIPPED_APPLE_LOG.get()))
                .group("planks")
                .unlockedBy("has_logs", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.APPLE_LOG.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "oak_planks_from_apple_log"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, Items.CHERRY_PLANKS, 2)
                .requires(Ingredient.of(HHModItems.FRUITING_CHERRY_LOG.get(), HHModItems.STRIPPED_FRUITING_CHERRY_LOG.get()))
                .group("planks")
                .unlockedBy("has_logs", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.FRUITING_CHERRY_LOG.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "cherry_planks_from_fruiting_cherry_log"));

        // Cinnamon Wood
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, HHModItems.CINNAMON_PLANKS.get(), 2)
                .requires(HHModTags.CINNAMON_LOG_ITEMS)
                .group("planks")
                .unlockedBy("has_logs", InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(HHModTags.CINNAMON_LOG_ITEMS)))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.CINNAMON_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', HHModItems.CINNAMON_PLANKS.get())
                .group("wooden_stairs")
                .unlockedBy("has_planks", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CINNAMON_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.CINNAMON_SLAB.get(), 6)
                .pattern("###")
                .define('#', HHModItems.CINNAMON_PLANKS.get())
                .group("wooden_slab")
                .unlockedBy("has_planks", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CINNAMON_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModItems.CINNAMON_FENCE.get(), 3)
                .pattern("W#W")
                .pattern("W#W")
                .define('W', HHModItems.CINNAMON_PLANKS.get())
                .define('#', Items.STICK)
                .group("wooden_fence")
                .unlockedBy("has_planks", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CINNAMON_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, HHModItems.CINNAMON_FENCE_GATE.get())
                .pattern("#W#")
                .pattern("#W#")
                .define('W', HHModItems.CINNAMON_PLANKS.get())
                .define('#', Items.STICK)
                .group("wooden_fence_gate")
                .unlockedBy("has_planks", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CINNAMON_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, HHModItems.CINNAMON_DOOR.get(), 3)
                .pattern("##")
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.CINNAMON_PLANKS.get())
                .group("wooden_door")
                .unlockedBy("has_planks", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CINNAMON_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, HHModItems.CINNAMON_TRAPDOOR.get(), 2)
                .pattern("###")
                .pattern("###")
                .define('#', HHModItems.CINNAMON_PLANKS.get())
                .group("wooden_trapdoor")
                .unlockedBy("has_planks", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CINNAMON_PLANKS.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, HHModItems.CINNAMON_BUTTON.get())
                .requires(HHModItems.CINNAMON_PLANKS.get())
                .group("wooden_button")
                .unlockedBy("has_planks", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CINNAMON_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, HHModItems.CINNAMON_PRESSURE_PLATE.get())
                .pattern("##")
                .define('#', HHModItems.CINNAMON_PLANKS.get())
                .group("wooden_pressure_plate")
                .unlockedBy("has_planks", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CINNAMON_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModItems.CINNAMON_SIGN.get(), 3)
                .pattern("###")
                .pattern("###")
                .pattern(" X ")
                .define('#', HHModItems.CINNAMON_PLANKS.get())
                .define('X', Items.STICK)
                .group("wooden_sign")
                .unlockedBy("has_planks", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CINNAMON_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModItems.CINNAMON_HANGING_SIGN.get(), 6)
                .pattern("X X")
                .pattern("###")
                .pattern("###")
                .define('#', HHModItems.STRIPPED_CINNAMON_LOG.get())
                .define('X', Items.CHAIN)
                .group("hanging_sign")
                .unlockedBy("has_stripped_logs", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.STRIPPED_CINNAMON_LOG.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, HHModItems.CINNAMON_BOAT.get())
                .pattern("# #")
                .pattern("###")
                .define('#', HHModItems.CINNAMON_PLANKS.get())
                .group("boat")
                .unlockedBy("in_water", EnterBlockTrigger.TriggerInstance.entersBlock(Blocks.WATER))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, HHModItems.CINNAMON_CHEST_BOAT.get())
                .requires(Blocks.CHEST)
                .requires(HHModItems.CINNAMON_BOAT.get())
                .group("chest_boat")
                .unlockedBy("has_boat", InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(ItemTags.BOATS)))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModItems.CINNAMON_CABINET.get())
                .pattern("___")
                .pattern("D D")
                .pattern("___")
                .define('_', HHModItems.CINNAMON_SLAB.get())
                .define('D', HHModItems.CINNAMON_TRAPDOOR.get())
                .unlockedBy("has_trapdoor", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CINNAMON_TRAPDOOR.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, HHModBlocks.CRATE.get(), 2)
                .pattern("sss")
                .pattern("www")
                .define('s', Items.STICK)
                .define('w', ItemTags.WOODEN_SLABS)
                .unlockedBy("has_stick", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STICK))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, HHModItems.UNIVERSAL_FEED.get(), 8)
                .pattern("   ")
                .pattern("HCF")
                .pattern("ABS")
                .define('H', Items.HAY_BLOCK)
                .define('C', Items.CARROT)
                .define('A', Items.APPLE)
                .define('B', Items.BONE)
                .define('F', Items.SALMON)
                .define('S', Items.SWEET_BERRIES)
                .unlockedBy("has_hay_bale", InventoryChangeTrigger.TriggerInstance.hasItems(Items.HAY_BLOCK))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, HHModItems.WATERING_CAN.get(), 1)
                .pattern("C  ")
                .pattern("CBC")
                .pattern("CC ")
                .define('C', Items.COPPER_INGOT)
                .define('B', Items.BUCKET)
                .unlockedBy("has_copper", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COPPER_INGOT))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, Items.ARROW, 4)
                .pattern("F")
                .pattern("S")
                .pattern("C")
                .define('F', Items.FLINT)
                .define('S', Items.STICK)
                .define('C', HHModItems.CROW_FEATHER.get())
                .unlockedBy("has_crow_feather", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CROW_FEATHER.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "arrows_from_crow_feather"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, Items.WRITABLE_BOOK, 1)
                .requires(Items.INK_SAC)
                .requires(Items.BOOK)
                .requires(HHModItems.CROW_FEATHER.get())
                .unlockedBy("has_crow_feather", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CROW_FEATHER.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "book_and_quill_with_crow_feather"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, Items.BRUSH, 1)
                .pattern("F")
                .pattern("C")
                .pattern("S")
                .define('C', Items.COPPER_INGOT)
                .define('S', Items.STICK)
                .define('F', HHModItems.CROW_FEATHER.get())
                .unlockedBy("has_crow_feather", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CROW_FEATHER.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "brush_from_crow_feather"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.PAPER, 3)
                .requires(HHModItems.CORN_HUSK.get())
                .requires(HHModItems.CORN_HUSK.get())
                .requires(HHModItems.CORN_HUSK.get())
                .unlockedBy("has_corn_husk", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CORN_HUSK.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "paper_from_corn_husks"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CANVAS.get(), 2)
                .requires(HHModItems.CORN_HUSK.get())
                .requires(HHModItems.CORN_HUSK.get())
                .requires(HHModItems.CORN_HUSK.get())
                .requires(HHModItems.CORN_HUSK.get())
                .unlockedBy("has_corn_husk", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CORN_HUSK.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "canvas_from_corn_husks"));

        // Storage Blocks
        packTag(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.BLUEBERRY_CRATE.get(), HHCommonTags.FRUITS_BLUEBERRY, HHModItems.BLUEBERRIES.get());
        packTag(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.CHERRY_CRATE.get(), HHCommonTags.FRUITS_CHERRY, HHModItems.CHERRY.get());
        packTag(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.RASPBERRY_CRATE.get(), HHCommonTags.FRUITS_RASPBERRY, HHModItems.RASPBERRY.get());
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.RED_GRAPE_CRATE.get(), HHModItems.RED_GRAPES.get());
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.GREEN_GRAPE_CRATE.get(), HHModItems.GREEN_GRAPES.get());
        packTag(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.PEANUT_CRATE.get(), HHCommonTags.CROPS_PEANUT, HHModItems.PEANUT.get());
        packTag(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.CORN_CRATE.get(), HHCommonTags.VEGETABLES_CORN, HHModItems.CORN.get());
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.APPLE_CRATE.get(), Items.APPLE);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.GOLDEN_APPLE_CRATE.get(), Items.GOLDEN_APPLE);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.GOLDEN_CARROT_CRATE.get(), Items.GOLDEN_CARROT);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.GLISTERING_MELON_CRATE.get(), Items.GLISTERING_MELON_SLICE);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.POISONOUS_POTATO_CRATE.get(), Items.POISONOUS_POTATO);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.ROTTEN_TOMATO_CRATE.get(), ModItems.ROTTEN_TOMATO.get());
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.GLOW_BERRY_CRATE.get(), Items.GLOW_BERRIES);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.SWEET_BERRY_CRATE.get(), Items.SWEET_BERRIES);
        packTag(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.COTTON_BALE.get(), HHCommonTags.CROPS_COTTON, HHModItems.COTTON.get());
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.SPOOL.get(), Items.STRING);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.ROPE_COIL.get(), ModItems.ROPE.get());
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.CORN_KERNEL_BAG.get(), HHModItems.CORN_KERNELS.get());
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.HOPS_BAG.get(), HHModItems.HOPS.get());
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.CORN_HUSK_BUNDLE.get(), HHModItems.CORN_HUSK.get());
        packTag(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.SALT_BAG.get(), HHCommonTags.DUSTS_SALT, HHModItems.SALT.get());
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.SUGAR_BAG.get(), Items.SUGAR);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.GROUND_CINNAMON_BAG.get(), HHModItems.GROUND_CINNAMON.get());
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.COCOA_BEAN_BAG.get(), Items.COCOA_BEANS);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.GUNPOWDER_BAG.get(), Items.GUNPOWDER);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.FLOUR_BAG.get(), HHModItems.FLOUR.get());
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.MANURE_BAG.get(), HHModItems.MANURE.get());
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.FEATHER_BAG.get(), Items.FEATHER);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.CHARCOAL_BLOCK.get(), Items.CHARCOAL);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.STICK_BRUSH.get(), Items.STICK);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.SUGAR_CANE_BUNDLE.get(), Items.SUGAR_CANE);

        // Half Crates
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.BROWN_MUSHROOM_CRATE.get(), Items.BROWN_MUSHROOM);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.RED_MUSHROOM_CRATE.get(), Items.RED_MUSHROOM);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.CRIMSON_FUNGUS_CRATE.get(), Items.CRIMSON_FUNGUS);
        pack(output, RecipeCategory.BUILDING_BLOCKS, HHModItems.WARPED_FUNGUS_CRATE.get(), Items.WARPED_FUNGUS);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.SALT_BLOCK.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', HHCommonTags.DUSTS_SALT)
                .unlockedBy("has_salt", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.SALT.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "salt_block_from_salt"));
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.SALT_BLOCK.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.SALT_DRIP.get())
                .unlockedBy("has_salt_drip", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.SALT_DRIP.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "salt_block_from_salt_drips"));
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.SALT_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', HHModItems.SALT_BLOCK.get())
                .unlockedBy("has_salt_block", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.SALT_BLOCK.get()))
                .group("stairs")
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.SALT_SLAB.get(), 6)
                .pattern("###")
                .define('#', HHModItems.SALT_BLOCK.get())
                .unlockedBy("has_salt_block", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.SALT_BLOCK.get()))
                .group("slabs")
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.SALT_WALL.get(), 6)
                .pattern("###")
                .pattern("###")
                .define('#', HHModItems.SALT_BLOCK.get())
                .unlockedBy("has_salt_block", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.SALT_BLOCK.get()))
                .group("walls")
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.POLISHED_SALT_BLOCK.get(), 4)
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.SALT_BLOCK.get())
                .unlockedBy("has_salt_block", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.SALT_BLOCK.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.POLISHED_SALT_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', HHModItems.POLISHED_SALT_BLOCK.get())
                .unlockedBy("has_polished_salt_block", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.POLISHED_SALT_BLOCK.get()))
                .group("stairs")
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.POLISHED_SALT_SLAB.get(), 6)
                .pattern("###")
                .define('#', HHModItems.POLISHED_SALT_BLOCK.get())
                .unlockedBy("has_polished_salt_block", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.POLISHED_SALT_BLOCK.get()))
                .group("slabs")
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.POLISHED_SALT_WALL.get(), 6)
                .pattern("###")
                .pattern("###")
                .define('#', HHModItems.POLISHED_SALT_BLOCK.get())
                .unlockedBy("has_polished_salt_block", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.POLISHED_SALT_BLOCK.get()))
                .group("walls")
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.SALT_LAMP.get(), 1)
                .pattern("S")
                .pattern("G")
                .pattern("B")
                .define('S', HHModItems.POLISHED_SALT_BLOCK.get())
                .define('G', Items.GLOWSTONE)
                .define('B', ItemTags.BUTTONS)
                .unlockedBy("has_polished_salt_block", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.POLISHED_SALT_BLOCK.get()))
                .group("walls")
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.MANURE_BLOCK.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.MANURE.get())
                .unlockedBy("has_manure", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.MANURE.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.MANURE_BRICK_BLOCK.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.MANURE_BRICK.get())
                .unlockedBy("has_manure_brick", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.MANURE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.MANURE_BRICK_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', HHModItems.MANURE_BRICK_BLOCK.get())
                .unlockedBy("has_manure_brick_block", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.MANURE_BRICK_BLOCK.get()))
                .group("stairs")
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.MANURE_BRICK_SLAB.get(), 6)
                .pattern("###")
                .define('#', HHModItems.MANURE_BRICK_BLOCK.get())
                .unlockedBy("has_manure_brick_block", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.MANURE_BRICK_BLOCK.get()))
                .group("slabs")
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.MANURE_BRICK_WALL.get(), 6)
                .pattern("###")
                .pattern("###")
                .define('#', HHModItems.MANURE_BRICK_BLOCK.get())
                .unlockedBy("has_manure_brick_block", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.MANURE_BRICK_BLOCK.get()))
                .group("walls")
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.POLISHED_MANURE_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', HHModItems.POLISHED_MANURE.get())
                .unlockedBy("has_polished_manure", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.POLISHED_MANURE.get()))
                .group("stairs")
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.POLISHED_MANURE_SLAB.get(), 6)
                .pattern("###")
                .define('#', HHModItems.POLISHED_MANURE.get())
                .unlockedBy("has_polished_manure", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.POLISHED_MANURE.get()))
                .group("slabs")
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.POLISHED_MANURE_WALL.get(), 6)
                .pattern("###")
                .pattern("###")
                .define('#', HHModItems.POLISHED_MANURE.get())
                .unlockedBy("has_polished_manure", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.POLISHED_MANURE.get()))
                .group("walls")
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.MULCH.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.TREE_BARK.get())
                .unlockedBy("has_tree_bark", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.TREE_BARK.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModItems.ORGANIC_COMPOST.get(), 1)
                .requires(Items.DIRT)
                .requires(ModItems.STRAW.get())
                .requires(ModItems.STRAW.get())
                .requires(HHModItems.MANURE.get())
                .requires(HHModItems.MANURE.get())
                .requires(HHModItems.MANURE.get())
                .requires(HHModItems.MANURE.get())
                .requires(Items.BONE_MEAL)
                .requires(Items.BONE_MEAL)
                .unlockedBy("has_manure", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.MANURE.get()))
                .unlockedBy("has_straw", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.STRAW.get()))
                .group("fd_organic_compost")
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "organic_compost_from_manure"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, HHModItems.TROUGH.get(), 1)
                .pattern("n n")
                .pattern("iii")
                .define('i', Items.IRON_INGOT)
                .define('n', Items.IRON_NUGGET)
                .unlockedBy("has_iron_ingot", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_INGOT))
                .save(output);
    }

    private static void recipesTools(RecipeOutput output) {
        ItemStack fertilizerBag = new ItemStack(HHModItems.FERTILIZER_BAG.get());
        fertilizerBag.set(HHModDataComponents.FERTILIZER_CHARGES, FertilizerBagItem.STARTING_CHARGES);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, fertilizerBag)
                .requires(ModItems.CANVAS.get())
                .requires(Items.BONE_MEAL)
                .requires(HHModItems.MANURE.get())
                .requires(Ingredient.of(ModItems.TREE_BARK.get(), HHModItems.CORN_HUSK.get(), ModItems.STRAW.get()))
                .unlockedBy("has_manure", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.MANURE.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, HHModItems.FLINT_CLEAVER.get(), 1)
                .pattern("  #")
                .pattern(" # ")
                .pattern("S  ")
                .define('#', Items.FLINT)
                .define('S', Items.STICK)
                .unlockedBy("has_flint", InventoryChangeTrigger.TriggerInstance.hasItems(Items.FLINT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, HHModItems.IRON_CLEAVER.get(), 1)
                .pattern("  #")
                .pattern(" # ")
                .pattern("S  ")
                .define('#', Items.IRON_INGOT)
                .define('S', Items.STICK)
                .unlockedBy("has_iron", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_INGOT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, HHModItems.GOLDEN_CLEAVER.get(), 1)
                .pattern("  #")
                .pattern(" # ")
                .pattern("S  ")
                .define('#', Items.GOLD_INGOT)
                .define('S', Items.STICK)
                .unlockedBy("has_gold", InventoryChangeTrigger.TriggerInstance.hasItems(Items.GOLD_INGOT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, HHModItems.DIAMOND_CLEAVER.get(), 1)
                .pattern("  #")
                .pattern(" # ")
                .pattern("S  ")
                .define('#', Items.DIAMOND)
                .define('S', Items.STICK)
                .unlockedBy("has_diamond", InventoryChangeTrigger.TriggerInstance.hasItems(Items.DIAMOND))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, HHModItems.SEED_POUCH.get(), 1)
                .pattern(" S ")
                .pattern("CsC")
                .pattern(" C ")
                .define('C', ModItems.CANVAS.get())
                .define('S', Items.STRING)
                .define('s', Tags.Items.SEEDS)
                .unlockedBy("has_canvas", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.CANVAS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, HHModItems.PITCHFORK.get(), 1)
                .pattern("nnn")
                .pattern("isi")
                .pattern(" s ")
                .define('n', Items.IRON_NUGGET)
                .define('i', Items.IRON_INGOT)
                .define('s', Items.STICK)
                .unlockedBy("has_iron_ingot", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_INGOT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, HHModItems.FARMERS_HAT.get(), 1)
                .pattern("wbw")
                .define('w', Items.WHEAT)
                .define('b', Items.HAY_BLOCK)
                .unlockedBy("has_wheat", InventoryChangeTrigger.TriggerInstance.hasItems(Items.WHEAT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, HHModItems.HORSESHOE.get(), 2)
                .pattern("n n")
                .pattern("n n")
                .pattern("nnn")
                .define('n', Items.IRON_NUGGET)
                .unlockedBy("has_iron_nugget", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_NUGGET))
                .save(output);
    }

    private static void recipesMaterials(RecipeOutput output) {
        unpack(output, RecipeCategory.FOOD, HHModItems.RASPBERRY.get(), HHModItems.RASPBERRY_CRATE.get(), "raspberry_from_crate");
        unpack(output, RecipeCategory.FOOD, HHModItems.BLUEBERRIES.get(), HHModItems.BLUEBERRY_CRATE.get(), "blueberries_from_crate");
        unpack(output, RecipeCategory.FOOD, HHModItems.CHERRY.get(), HHModItems.CHERRY_CRATE.get(), "cherry_from_crate");
        unpack(output, RecipeCategory.FOOD, HHModItems.RED_GRAPES.get(), HHModItems.RED_GRAPE_CRATE.get(), "red_grape_from_crate");
        unpack(output, RecipeCategory.FOOD, HHModItems.GREEN_GRAPES.get(), HHModItems.GREEN_GRAPE_CRATE.get(), "green_grape_from_crate");
        unpack(output, RecipeCategory.FOOD, HHModItems.PEANUT.get(), HHModItems.PEANUT_CRATE.get(), "peanut_from_crate");
        unpack(output, RecipeCategory.FOOD, HHModItems.CORN.get(), HHModItems.CORN_CRATE.get(), "corn_from_crate");
        unpack(output, RecipeCategory.FOOD, Items.APPLE, HHModItems.APPLE_CRATE.get(), "apple_from_crate");
        unpack(output, RecipeCategory.FOOD, Items.GOLDEN_APPLE, HHModItems.GOLDEN_APPLE_CRATE.get(), "golden_apple_from_crate");
        unpack(output, RecipeCategory.FOOD, Items.GOLDEN_CARROT, HHModItems.GOLDEN_CARROT_CRATE.get(), "golden_carrot_from_crate");
        unpack(output, RecipeCategory.FOOD, Items.GLISTERING_MELON_SLICE, HHModItems.GLISTERING_MELON_CRATE.get(), "glistering_melon_from_crate");
        unpack(output, RecipeCategory.FOOD, Items.POISONOUS_POTATO, HHModItems.POISONOUS_POTATO_CRATE.get(), "poisonous_potato_from_crate");
        unpack(output, RecipeCategory.FOOD, ModItems.ROTTEN_TOMATO.get(), HHModItems.ROTTEN_TOMATO_CRATE.get(), "rotten_tomato_from_crate");
        unpack(output, RecipeCategory.FOOD, Items.GLOW_BERRIES, HHModItems.GLOW_BERRY_CRATE.get(), "glow_berry_from_crate");
        unpack(output, RecipeCategory.FOOD, Items.SWEET_BERRIES, HHModItems.SWEET_BERRY_CRATE.get(), "sweet_berry_from_crate");
        unpack(output, RecipeCategory.MISC, HHModItems.COTTON.get(), HHModItems.COTTON_BALE.get(), "cotton_from_bale");
        unpack(output, RecipeCategory.MISC, Items.STRING, HHModItems.SPOOL.get(), "string_from_spool");
        unpack(output, RecipeCategory.MISC, ModItems.ROPE.get(), HHModItems.ROPE_COIL.get(), "rope_from_coil");
        unpack(output, RecipeCategory.FOOD, HHModItems.CORN_KERNELS.get(), HHModItems.CORN_KERNEL_BAG.get(), "corn_kernel_from_bag");
        unpack(output, RecipeCategory.FOOD, HHModItems.HOPS.get(), HHModItems.HOPS_BAG.get(), "hops_from_bag");
        unpack(output, RecipeCategory.FOOD, HHModItems.FLOUR.get(), HHModItems.FLOUR_BAG.get(), "flour_from_bag");
        unpack(output, RecipeCategory.MISC, HHModItems.CORN_HUSK.get(), HHModItems.CORN_HUSK_BUNDLE.get(), "corn_husk_from_bundle");
        unpack(output, RecipeCategory.FOOD, HHModItems.SALT.get(), HHModItems.SALT_BAG.get(), "salt_from_bag");
        unpack(output, RecipeCategory.FOOD, Items.SUGAR, HHModItems.SUGAR_BAG.get(), "sugar_from_bag");
        unpack(output, RecipeCategory.FOOD, HHModItems.GROUND_CINNAMON.get(), HHModItems.GROUND_CINNAMON_BAG.get(), "ground_cinnamon_from_bag");
        unpack(output, RecipeCategory.FOOD, Items.COCOA_BEANS, HHModItems.COCOA_BEAN_BAG.get(), "cocoa_bean_from_bag");
        unpack(output, RecipeCategory.MISC, Items.GUNPOWDER, HHModItems.GUNPOWDER_BAG.get(), "gunpowder_from_bag");
        unpack(output, RecipeCategory.MISC, HHModItems.MANURE.get(), HHModItems.MANURE_BAG.get(), "manure_from_bag");
        unpack(output, RecipeCategory.MISC, Items.FEATHER, HHModItems.FEATHER_BAG.get(), "feather_from_bag");
        unpack(output, RecipeCategory.MISC, Items.CHARCOAL, HHModItems.CHARCOAL_BLOCK.get(), "charcoal_from_block");
        unpack(output, RecipeCategory.MISC, Items.STICK, HHModItems.STICK_BRUSH.get(), "stick_from_brush");
        unpack(output, RecipeCategory.MISC, Items.SUGAR_CANE, HHModItems.SUGAR_CANE_BUNDLE.get(), "sugar_cane_from_bundle");
        unpack(output, RecipeCategory.FOOD, Items.BROWN_MUSHROOM, HHModItems.BROWN_MUSHROOM_CRATE.get(), "brown_mushroom_from_crate");
        unpack(output, RecipeCategory.FOOD, Items.RED_MUSHROOM, HHModItems.RED_MUSHROOM_CRATE.get(), "red_mushroom_from_crate");
        unpack(output, RecipeCategory.FOOD, Items.CRIMSON_FUNGUS, HHModItems.CRIMSON_FUNGUS_CRATE.get(), "crimson_fungus_from_crate");
        unpack(output, RecipeCategory.FOOD, Items.WARPED_FUNGUS, HHModItems.WARPED_FUNGUS_CRATE.get(), "warped_fungus_from_crate");

        dyeFromFlower(output, Items.YELLOW_DYE, HHModItems.YELLOW_MUM.get());
        dyeFromFlower(output, Items.ORANGE_DYE, HHModItems.ORANGE_MUM.get());
        dyeFromFlower(output, Items.RED_DYE, HHModItems.RED_MUM.get());
        dyeFromFlower(output, Items.BLUE_DYE, HHModItems.BLUE_MUM.get());
        dyeFromFlower(output, Items.LIGHT_BLUE_DYE, HHModItems.LIGHT_BLUE_MUM.get());
        dyeFromFlower(output, Items.PURPLE_DYE, HHModItems.PURPLE_MUM.get());
        dyeFromFlower(output, Items.PINK_DYE, HHModItems.PINK_MUM.get());
        dyeFromFlower(output, Items.WHITE_DYE, HHModItems.WHITE_MUM.get());

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.STRING, 2)
                .requires(HHCommonTags.CROPS_COTTON)
                .requires(HHCommonTags.CROPS_COTTON)
                .requires(HHCommonTags.CROPS_COTTON)
                .unlockedBy("has_cotton", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.COTTON.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "string_from_cotton"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.CHARCOAL, 1)
                .requires(HHModItems.CHARRED_MARSHMALLOW_STICK.get())
                .unlockedBy("has_charred_marshmallow", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CHARRED_MARSHMALLOW_STICK.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "charcoal_from_charred_marshmallow"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, HHModItems.WET_MANURE_BRICK.get(), 2)
                .requires(ModItems.STRAW.get())
                .requires(HHModItems.MANURE.get())
                .unlockedBy("has_manure", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.MANURE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "wet_manure_bricks_from_straw"));
    }

    private static void recipesFoodstuffs(RecipeOutput output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.HOPS_SALAD.get(), 1)
                .requires(HHModItems.HOPS.get(), 2)
                .requires(HHModItems.COOKING_OIL.get())
                .requires(HHCommonTags.DUSTS_SALT)
                .requires(Items.BOWL)
                .unlockedBy("has_hops", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.HOPS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.MARSHMALLOW_STICK.get(), 1)
                .pattern(" #")
                .pattern("S ")
                .define('#', Items.SUGAR)
                .define('S', Items.STICK)
                .unlockedBy("has_sugar", InventoryChangeTrigger.TriggerInstance.hasItems(Items.SUGAR))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.SMORE.get(), 1)
                .requires(HHModItems.ROASTED_MARSHMALLOW_STICK.get())
                .requires(HHCommonTags.FOODS_CHOCOLATE)
                .requires(Items.COOKIE)
                .requires(Items.COOKIE)
                .unlockedBy("has_roasted_marshmallow", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.ROASTED_MARSHMALLOW_STICK.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "smore"));
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.COTTON_CANDY.get(), 1)
                .pattern(" W ")
                .pattern("#C#")
                .pattern(" S ")
                .define('#', Items.SUGAR)
                .define('S', Items.STICK)
                .define('W', Items.WIND_CHARGE)
                .define('C', HHCommonTags.CROPS_COTTON)
                .unlockedBy("has_cotton", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.COTTON.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.PEANUT_BUTTER_COOKIE.get(), 8)
                .requires(Items.WHEAT)
                .requires(Items.WHEAT)
                .requires(HHModItems.PEANUT_BUTTER.get())
                .unlockedBy("has_peanut_butter", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.PEANUT_BUTTER.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.RAISIN_COOKIE.get(), 8)
                .requires(Items.WHEAT)
                .requires(Items.WHEAT)
                .requires(HHModItems.RAISINS.get())
                .unlockedBy("has_raisins", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.RAISINS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.BLUEBERRY_MUFFIN.get(), 1)
                .pattern(" B ")
                .pattern("BSB")
                .pattern(" W ")
                .define('W', HHModItems.BATTER.get())
                .define('S', Items.SUGAR)
                .define('B', HHCommonTags.FRUITS_BLUEBERRY)
                .unlockedBy("has_blueberries", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.BLUEBERRIES.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.RASPBERRY_SCONE.get(), 1)
                .pattern(" B ")
                .pattern("RSR")
                .pattern(" W ")
                .define('W', HHModItems.BATTER.get())
                .define('S', Items.SUGAR)
                .define('R', HHCommonTags.FRUITS_RASPBERRY)
                .define('B', HHCommonTags.BUTTER)
                .unlockedBy("has_raspberry", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.RASPBERRY.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.RASPBERRY_PIE.get(), 1)
                .pattern("WWW")
                .pattern("FFF")
                .pattern("SPS")
                .define('W', Items.WHEAT)
                .define('S', Items.SUGAR)
                .define('F', HHCommonTags.FRUITS_RASPBERRY)
                .define('P', ModItems.PIE_CRUST.get())
                .unlockedBy("has_raspberry", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.RASPBERRY.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.BLUEBERRY_PIE.get(), 1)
                .pattern("WWW")
                .pattern("FFF")
                .pattern("SPS")
                .define('W', Items.WHEAT)
                .define('S', Items.SUGAR)
                .define('F', HHCommonTags.FRUITS_BLUEBERRY)
                .define('P', ModItems.PIE_CRUST.get())
                .unlockedBy("has_blueberries", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.BLUEBERRIES.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.CHERRY_PIE.get(), 1)
                .pattern("WWW")
                .pattern("FFF")
                .pattern("SPS")
                .define('W', Items.WHEAT)
                .define('S', Items.SUGAR)
                .define('F', HHCommonTags.FRUITS_CHERRY)
                .define('P', ModItems.PIE_CRUST.get())
                .unlockedBy("has_cherries", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CHERRY.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.GRAPE_PIE.get(), 1)
                .pattern("WWW")
                .pattern("FFF")
                .pattern("SPS")
                .define('W', Items.WHEAT)
                .define('S', Items.SUGAR)
                .define('F', HHCommonTags.FRUITS_GRAPE)
                .define('P', vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get())
                .unlockedBy("has_grapes", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.RED_GRAPES.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.PEANUT_BUTTER_PIE.get(), 1)
                .pattern("WWW")
                .pattern("FFF")
                .pattern("SPS")
                .define('W', Items.WHEAT)
                .define('S', Items.SUGAR)
                .define('F', HHCommonTags.CROPS_PEANUT)
                .define('P', vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get())
                .unlockedBy("has_peanut_butters", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.ROASTED_PEANUTS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.RASPBERRY_PIE.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.RASPBERRY_PIE_SLICE.get())
                .unlockedBy("has_raspberry_pie_slice", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.RASPBERRY_PIE_SLICE.get()))
                .group("raspberry_pie")
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "raspberry_pie_from_slices"));
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.BLUEBERRY_PIE.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.BLUEBERRY_PIE_SLICE.get())
                .unlockedBy("has_blueberry_pie_slice", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.BLUEBERRY_PIE_SLICE.get()))
                .group("blueberry_pie")
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "blueberry_pie_from_slices"));
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.CHERRY_PIE.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.CHERRY_PIE_SLICE.get())
                .unlockedBy("has_cherry_pie_slice", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CHERRY_PIE_SLICE.get()))
                .group("cherry_pie")
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "cherry_pie_from_slices"));
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.GRAPE_PIE.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.GRAPE_PIE_SLICE.get())
                .unlockedBy("has_grape_pie_slice", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.GRAPE_PIE_SLICE.get()))
                .group("grape_pie")
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "grape_pie_from_slices"));
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.PEANUT_BUTTER_PIE.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.PEANUT_BUTTER_PIE_SLICE.get())
                .unlockedBy("has_peanut_butter_pie_slice", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.PEANUT_BUTTER_PIE_SLICE.get()))
                .group("peanut_butter_pie")
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "peanut_butter_pie_from_slices"));
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.CHICKEN_POT_PIE.get(), 1)
                .pattern(" C ")
                .pattern("TVO")
                .pattern("MPS")
                .define('T', Items.POTATO)
                .define('V', Items.CARROT)
                .define('S', HHCommonTags.DUSTS_SALT)
                .define('M', Tags.Items.DRINKS_MILK)
                .define('C', ModItems.COOKED_CHICKEN_CUTS.get())
                .define('O', ModItems.ONION.get())
                .define('P', ModItems.PIE_CRUST.get())
                .unlockedBy("has_chicken_cuts", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.COOKED_CHICKEN_CUTS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.CHICKEN_POT_PIE.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.CHICKEN_POT_PIE_SLICE.get())
                .unlockedBy("has_grape_pie_slice", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.GRAPE_PIE_SLICE.get()))
                .group("grape_pie")
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "chicken_pot_pie_from_slices"));

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.PIZZA.get(), 1)
                .pattern("SVM")
                .pattern("CCC")
                .pattern("DTD")
                .define('S', Tags.Items.FOODS_RAW_MEAT)
                .define('V', Tags.Items.FOODS_VEGETABLE)
                .define('M', Tags.Items.MUSHROOMS)
                .define('C', HHCommonTags.FOODS_CHEESE)
                .define('T', ModItems.TOMATO_SAUCE.get())
                .define('D', ModItems.WHEAT_DOUGH.get())
                .unlockedBy("has_tomato_sauce", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.TOMATO_SAUCE.get()))
                .unlockedBy("has_wheat_dough", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.WHEAT_DOUGH.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.PIZZA.get(), 1)
                .pattern("SVM")
                .pattern(" C ")
                .define('S', Tags.Items.FOODS_RAW_MEAT)
                .define('V', Tags.Items.FOODS_VEGETABLE)
                .define('M', Tags.Items.MUSHROOMS)
                .define('C', HHModItems.CHEESE_PIZZA.get())
                .unlockedBy("has_cheese_pizza", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CHEESE_PIZZA.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "pizza_from_cheese_pizza"));
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.PIZZA.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.PIZZA_SLICE.get())
                .unlockedBy("has_pizza_slice", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.PIZZA_SLICE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "pizza_from_slices"));

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.MEAT_PIZZA.get(), 1)
                .pattern("MMM")
                .pattern("CCC")
                .pattern("DTD")
                .define('M', Tags.Items.FOODS_RAW_MEAT)
                .define('C', HHCommonTags.FOODS_CHEESE)
                .define('T', ModItems.TOMATO_SAUCE.get())
                .define('D', ModItems.WHEAT_DOUGH.get())
                .unlockedBy("has_tomato_sauce", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.TOMATO_SAUCE.get()))
                .unlockedBy("has_wheat_dough", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.WHEAT_DOUGH.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.MEAT_PIZZA.get(), 1)
                .pattern("MMM")
                .pattern(" C ")
                .define('M', Tags.Items.FOODS_RAW_MEAT)
                .define('C', HHModItems.CHEESE_PIZZA.get())
                .unlockedBy("has_cheese_pizza", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CHEESE_PIZZA.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "meat_pizza_from_cheese_pizza"));
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.MEAT_PIZZA.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.MEAT_PIZZA_SLICE.get())
                .unlockedBy("has_meat_pizza_slice", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.MEAT_PIZZA_SLICE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "meat_pizza_from_slices"));

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.VEGGIE_PIZZA.get(), 1)
                .pattern("VMV")
                .pattern("CCC")
                .pattern("DTD")
                .define('V', Tags.Items.FOODS_VEGETABLE)
                .define('M', Tags.Items.MUSHROOMS)
                .define('C', HHCommonTags.FOODS_CHEESE)
                .define('T', ModItems.TOMATO_SAUCE.get())
                .define('D', ModItems.WHEAT_DOUGH.get())
                .unlockedBy("has_tomato_sauce", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.TOMATO_SAUCE.get()))
                .unlockedBy("has_wheat_dough", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.WHEAT_DOUGH.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.VEGGIE_PIZZA.get(), 1)
                .pattern("VMV")
                .pattern(" C ")
                .define('V', Tags.Items.FOODS_VEGETABLE)
                .define('M', Tags.Items.MUSHROOMS)
                .define('C', HHModItems.CHEESE_PIZZA.get())
                .unlockedBy("has_cheese_pizza", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CHEESE_PIZZA.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "veggie_pizza_from_cheese_pizza"));
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.VEGGIE_PIZZA.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.VEGGIE_PIZZA_SLICE.get())
                .unlockedBy("has_veggie_pizza_slice", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.VEGGIE_PIZZA_SLICE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "veggie_pizza_from_slices"));

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.CHEESE_PIZZA.get(), 1)
                .pattern("CCC")
                .pattern("DTD")
                .define('C', HHCommonTags.FOODS_CHEESE)
                .define('T', ModItems.TOMATO_SAUCE.get())
                .define('D', ModItems.WHEAT_DOUGH.get())
                .unlockedBy("has_tomato_sauce", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.TOMATO_SAUCE.get()))
                .unlockedBy("has_wheat_dough", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.WHEAT_DOUGH.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.CHEESE_PIZZA.get(), 1)
                .pattern("##")
                .pattern("##")
                .define('#', HHModItems.CHEESE_PIZZA_SLICE.get())
                .unlockedBy("has_cheese_pizza_slice", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CHEESE_PIZZA_SLICE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "cheese_pizza_from_slices"));


        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.CARROT_CAKE.get())
                .pattern("CMC")
                .pattern("SES")
                .pattern("WWW")
                .define('C', Items.CARROT)
                .define('S', Items.SUGAR)
                .define('W', Items.WHEAT)
                .define('E', Tags.Items.EGGS)
                .define('M', Tags.Items.DRINKS_MILK)
                .unlockedBy("has_carrot", InventoryChangeTrigger.TriggerInstance.hasItems(Items.CARROT))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.CARROT_CAKE.get())
                .pattern("CMC")
                .pattern("SES")
                .pattern(" B ")
                .define('C', Items.CARROT)
                .define('S', Items.SUGAR)
                .define('B', HHModItems.BATTER.get())
                .define('E', Tags.Items.EGGS)
                .define('M', Tags.Items.DRINKS_MILK)
                .unlockedBy("has_carrot", InventoryChangeTrigger.TriggerInstance.hasItems(Items.CARROT))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "carrot_cake_from_batter"));

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.CHOCOLATE_CAKE.get())
                .pattern("CMC")
                .pattern("SES")
                .pattern("WWW")
                .define('C', HHCommonTags.FOODS_CHOCOLATE)
                .define('S', Items.SUGAR)
                .define('W', Items.WHEAT)
                .define('E', Tags.Items.EGGS)
                .define('M', Tags.Items.DRINKS_MILK)
                .unlockedBy("has_chocolate", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CHOCOLATE_BAR.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, HHModItems.CHOCOLATE_CAKE.get())
                .pattern("CMC")
                .pattern("SES")
                .pattern(" B ")
                .define('C', HHCommonTags.FOODS_CHOCOLATE)
                .define('S', Items.SUGAR)
                .define('B', HHModItems.BATTER.get())
                .define('E', Tags.Items.EGGS)
                .define('M', Tags.Items.DRINKS_MILK)
                .unlockedBy("has_chocolate", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CHOCOLATE_BAR.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "chocolate_cake_from_batter"));

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, Items.CAKE)
                .pattern("MMM")
                .pattern("SES")
                .pattern(" B ")
                .define('S', Items.SUGAR)
                .define('B', HHModItems.BATTER.get())
                .define('E', Tags.Items.EGGS)
                .define('M', Tags.Items.DRINKS_MILK)
                .unlockedBy("has_milk", InventoryChangeTrigger.TriggerInstance.hasItems(Items.MILK_BUCKET))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "cake_from_batter"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.TRAIL_MIX.get())
                .requires(HHModItems.ROASTED_PEANUTS.get())
                .requires(HHModItems.RAISINS.get())
                .requires(Items.COCOA_BEANS)
                .requires(Tags.Items.SEEDS)
                .unlockedBy("has_roasted_peanuts", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.ROASTED_PEANUTS.get()))
                .unlockedBy("has_cocoa_beans", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COCOA_BEANS))
                .unlockedBy("has_raisins", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.RAISINS.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "trail_mix"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.CARROT_CAKE.get())
                .requires(HHModItems.CARROT_CAKE_SLICE.get())
                .requires(HHModItems.CARROT_CAKE_SLICE.get())
                .requires(HHModItems.CARROT_CAKE_SLICE.get())
                .requires(HHModItems.CARROT_CAKE_SLICE.get())
                .requires(HHModItems.CARROT_CAKE_SLICE.get())
                .requires(HHModItems.CARROT_CAKE_SLICE.get())
                .requires(HHModItems.CARROT_CAKE_SLICE.get())
                .unlockedBy("has_carrot_cake_slice", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CARROT_CAKE_SLICE.get()))
                .group("carrot_cake")
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "carrot_cake_from_slices"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.CHOCOLATE_CAKE.get())
                .requires(HHModItems.CHOCOLATE_CAKE_SLICE.get())
                .requires(HHModItems.CHOCOLATE_CAKE_SLICE.get())
                .requires(HHModItems.CHOCOLATE_CAKE_SLICE.get())
                .requires(HHModItems.CHOCOLATE_CAKE_SLICE.get())
                .requires(HHModItems.CHOCOLATE_CAKE_SLICE.get())
                .requires(HHModItems.CHOCOLATE_CAKE_SLICE.get())
                .requires(HHModItems.CHOCOLATE_CAKE_SLICE.get())
                .unlockedBy("has_chocolate_cake_slice", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CHOCOLATE_CAKE_SLICE.get()))
                .group("chocolate_cake")
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "chocolate_cake_from_slices"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.CHOCOLATE_MILK_BOTTLE.get(),1)
                .requires(Tags.Items.DRINKS_MILK)
                .requires(Items.COCOA_BEANS)
                .requires(Items.SUGAR)
                .unlockedBy("has_cocoa_beans", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COCOA_BEANS))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.RAW_SAUSAGE.get(),3)
                .requires(HHModTags.CLEAVERS)
                .requires(Items.BEEF)
                .unlockedBy("has_beef", InventoryChangeTrigger.TriggerInstance.hasItems(Items.BEEF))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "sausage_from_beef"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.RAW_SAUSAGE.get(),2)
                .requires(HHModTags.CLEAVERS)
                .requires(Items.PORKCHOP)
                .unlockedBy("has_porkchop", InventoryChangeTrigger.TriggerInstance.hasItems(Items.PORKCHOP))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "sausage_from_porkchop"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.RAW_SAUSAGE.get(),2)
                .requires(HHModTags.CLEAVERS)
                .requires(Items.MUTTON)
                .unlockedBy("has_mutton", InventoryChangeTrigger.TriggerInstance.hasItems(Items.MUTTON))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "sausage_from_mutton"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.RAW_SAUSAGE.get(),1)
                .requires(HHModTags.CLEAVERS)
                .requires(Items.CHICKEN)
                .unlockedBy("has_chicken", InventoryChangeTrigger.TriggerInstance.hasItems(Items.CHICKEN))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "sausage_from_chicken"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.RAW_SAUSAGE.get(),1)
                .requires(HHModTags.CLEAVERS)
                .requires(Items.RABBIT)
                .unlockedBy("has_rabbit", InventoryChangeTrigger.TriggerInstance.hasItems(Items.RABBIT))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "sausage_from_rabbit"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.RAW_SKEWERED_SAUSAGE.get(), 1)
                .requires(HHModItems.RAW_SAUSAGE.get())
                .requires(Items.STICK)
                .unlockedBy("has_raw_sausage", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.RAW_SAUSAGE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "raw_skewered_sausage"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.SKEWERED_SAUSAGE.get(), 1)
                .requires(HHModItems.COOKED_SAUSAGE.get())
                .requires(Items.STICK)
                .unlockedBy("has_cooked_sausage", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.COOKED_SAUSAGE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "skewered_sausage"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.HOT_DOG.get(), 1)
                .requires(HHModItems.COOKED_SAUSAGE.get())
                .requires(Items.BREAD)
                .unlockedBy("has_cooked_sausage", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.COOKED_SAUSAGE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "hot_dog"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.UNCOOKED_CORN_ON_THE_COB.get(), 1)
                .requires(HHCommonTags.VEGETABLES_CORN)
                .requires(HHCommonTags.BUTTER)
                .requires(Items.STICK)
                .unlockedBy("has_corn", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.CORN.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "uncooked_corn_on_the_cob"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.PEANUT_BUTTER_AND_JELLY_SANDWICH.get(), 1)
                .requires(HHModTags.JAMS)
                .requires(HHModItems.PEANUT_BUTTER.get())
                .requires(Items.BREAD)
                .unlockedBy("has_peanut_butter", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.PEANUT_BUTTER.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "peanut_butter_and_jelly_sandwich"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.BATTER.get(), 1)
                .requires(Tags.Items.DRINKS_MILK)
                .requires(HHCommonTags.FLOURS)
                .requires(Items.BOWL)
                .unlockedBy("has_wheat", InventoryChangeTrigger.TriggerInstance.hasItems(Items.WHEAT))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "batter"));

        ShapelessRemainderRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.TORTILLA.get(), 2)
                .requires(Ingredient.of(HHCommonTags.DUSTS_SALT))
                .requires(Ingredient.of(HHCommonTags.FLOURS))
                .requires(WATER_BOTTLE, Items.GLASS_BOTTLE)
                .unlockedBy("has_salt", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.SALT.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "tortilla"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, Items.SUGAR, 4)
                .requires(HHCommonTags.DRINKS_SYRUP)
                .unlockedBy("has_syrup", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.SYRUP_BOTTLE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "sugar_from_syrup"));

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.PIE_CRUST.get(), 2)
                .pattern("fbf")
                .define('f', HHCommonTags.FLOURS_WHEAT)
                .define('b', HHCommonTags.BUTTER)
                .unlockedBy("has_flour", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.FLOUR.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "pie_crust_from_flour"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.BUTTER.get(), 2)
                .requires(HHCommonTags.DUSTS_SALT)
                .requires(Tags.Items.DRINKS_MILK)
                .unlockedBy("has_milk", InventoryChangeTrigger.TriggerInstance.hasItems(Items.MILK_BUCKET))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "butter"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.WHEAT_DOUGH.get(), 2)
                .requires(HHCommonTags.FLOURS_WHEAT)
                .requires(HHCommonTags.FLOURS_WHEAT)
                .requires(HHCommonTags.DUSTS_SALT)
                .requires(Tags.Items.EGGS)
                .group("fd_dough")
                .unlockedBy("has_flour", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.FLOUR.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "flour_dough_from_egg"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.BRINE_BOTTLE.get(), 1)
                .requires(WATER_BOTTLE)
                .requires(HHCommonTags.DUSTS_SALT)
                .unlockedBy("has_salt", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.SALT.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "brine_bottle_from_water_bottle"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.WHEAT_DOUGH.get(), 2)
                .requires(HHCommonTags.FLOURS_WHEAT)
                .requires(HHCommonTags.FLOURS_WHEAT)
                .requires(HHCommonTags.DUSTS_SALT)
                .requires(WATER_BOTTLE)
                .group("fd_dough")
                .unlockedBy("has_flour", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.FLOUR.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "flour_dough_from_water_bottle"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.WHEAT_DOUGH.get(), 2)
                .requires(HHCommonTags.FLOURS_WHEAT)
                .requires(HHCommonTags.FLOURS_WHEAT)
                .requires(HHCommonTags.DUSTS_SALT)
                .requires(Items.WATER_BUCKET)
                .group("fd_dough")
                .unlockedBy("has_flour", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.FLOUR.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "flour_dough_from_water_bucket"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.MAPLE_COOKIE.get(), 8)
                .requires(Items.WHEAT)
                .requires(Items.WHEAT)
                .requires(HHCommonTags.DRINKS_SYRUP)
                .unlockedBy("has_syrup_bottle", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.SYRUP_BOTTLE.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.TACO.get(), 1)
                .requires(HHModItems.TORTILLA.get())
                .requires(ModItems.BEEF_PATTY.get())
                .requires(HHCommonTags.FOODS_CHEESE)
                .requires(ModItems.TOMATO.get())
                .requires(ModItems.CABBAGE_LEAF.get())
                .unlockedBy("has_tortilla", InventoryChangeTrigger.TriggerInstance.hasItems(HHModItems.TORTILLA.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, HHModItems.SUGAR_CUBES.get(), 1)
                .requires(Items.SUGAR)
                .requires(Items.SUGAR)
                .unlockedBy("has_sugar", InventoryChangeTrigger.TriggerInstance.hasItems(Items.SUGAR))
                .save(output);
    }

    private static void pack(RecipeOutput output, RecipeCategory category, ItemLike result, ItemLike ingredient) {
        ShapedRecipeBuilder.shaped(category, result, 1)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', ingredient)
                .unlockedBy(has(ingredient), InventoryChangeTrigger.TriggerInstance.hasItems(ingredient))
                .save(output);
    }

    private static void packTag(RecipeOutput output, RecipeCategory category, ItemLike result, TagKey<Item> ingredient, ItemLike unlockItem) {
        ShapedRecipeBuilder.shaped(category, result, 1)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', ingredient)
                .unlockedBy(has(unlockItem), InventoryChangeTrigger.TriggerInstance.hasItems(unlockItem))
                .save(output);
    }

    private static void unpack(RecipeOutput output, RecipeCategory category, ItemLike result, ItemLike container, String recipeId) {
        ShapelessRecipeBuilder.shapeless(category, result, 9)
                .requires(container)
                .unlockedBy(has(container), InventoryChangeTrigger.TriggerInstance.hasItems(container))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, recipeId));
    }

    private static void dyeFromFlower(RecipeOutput output, Item dye, ItemLike flower) {
        String dyeName = BuiltInRegistries.ITEM.getKey(dye).getPath();
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, dye, 1)
                .requires(flower)
                .group(dyeName)
                .unlockedBy(has(flower), InventoryChangeTrigger.TriggerInstance.hasItems(flower))
                .save(output, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, dyeName + "_from_" + BuiltInRegistries.ITEM.getKey(flower.asItem()).getPath()));
    }

    private static String has(ItemLike item) {
        return "has_" + BuiltInRegistries.ITEM.getKey(item.asItem()).getPath();
    }
}