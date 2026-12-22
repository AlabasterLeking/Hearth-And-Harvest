package alabaster.hearthandharvest.client.event;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.client.ClientConfig;
import alabaster.hearthandharvest.client.gui.CaskGUI;
import alabaster.hearthandharvest.client.gui.KegGUI;
import alabaster.hearthandharvest.client.particle.DrippingSapParticle;
import alabaster.hearthandharvest.client.particle.FeatherParticle;
import alabaster.hearthandharvest.client.particle.FliesParticle;
import alabaster.hearthandharvest.client.recipebook.RecipeCategories;
import alabaster.hearthandharvest.client.renderer.*;
import alabaster.hearthandharvest.common.HHWoodTypes;
import alabaster.hearthandharvest.client.renderer.crow.CrowModel;
import alabaster.hearthandharvest.client.renderer.crow.CrowOnShoulderLayer;
import alabaster.hearthandharvest.client.renderer.crow.CrowRenderer;
import alabaster.hearthandharvest.client.renderer.ThrownPitchforkModel;
import alabaster.hearthandharvest.common.item.VintageHelper;
import alabaster.hearthandharvest.common.item.WateringCanItem;
import alabaster.hearthandharvest.common.item.WateringCans;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.item.ItemProperties;
import alabaster.hearthandharvest.common.item.component.SeedPouchContents;
import alabaster.hearthandharvest.common.network.PlayerPoopPacket;
import alabaster.hearthandharvest.client.HHKeyBindings;
import alabaster.hearthandharvest.common.registry.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.model.HorseModel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.List;

@SuppressWarnings("unused")
@EventBusSubscriber(modid = HearthAndHarvest.MODID, value = Dist.CLIENT)
public class ClientEventHandler {
    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> switch (tintIndex) {
            case 0 -> foliageColor(level, pos);
            case 1 -> grassColor(level, pos);
            default -> -1;
        }, HHModBlocks.TRELLIS.get(), HHModBlocks.CROP_TRELLIS.get()); // TEMP: CROP_TRELLIS only until legacy trellises are gone

        event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? grassColor(level, pos) : -1,
                HHModBlocks.WILD_COTTON.get());

        event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? foliageColor(level, pos) : -1,
                HHModBlocks.CINNAMON_LEAVES.get(), HHModBlocks.APPLE_LEAVES.get());
    }

    private static int foliageColor(@Nullable BlockAndTintGetter level, @Nullable BlockPos pos) {
        return level != null && pos != null ? BiomeColors.getAverageFoliageColor(level, pos) : FoliageColor.getDefaultColor();
    }

    private static int grassColor(@Nullable BlockAndTintGetter level, @Nullable BlockPos pos) {
        return level != null && pos != null ? BiomeColors.getAverageGrassColor(level, pos) : GrassColor.getDefaultColor();
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 0 ? FastColor.ARGB32.opaque(GrassColor.getDefaultColor()) : -1,
                HHModItems.WILD_COTTON.get());
        event.register((stack, tintIndex) -> tintIndex == 0 ? FastColor.ARGB32.opaque(FoliageColor.getDefaultColor()) : -1,
                HHModItems.CINNAMON_LEAVES.get(), HHModItems.APPLE_LEAVES.get());
    }

    @SubscribeEvent
    public static void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        // Bottle Racks
        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        rm.listResources("models/display", path -> path.getPath().endsWith(".json") && !path.getPath().contains("/template_"))
                .keySet()
                .forEach(resourceLocation -> {
                    String path = resourceLocation.getPath();
                    String modelPath = path.substring("models/".length(), path.length() - ".json".length());
                    event.register(ModelResourceLocation.standalone(
                            ResourceLocation.fromNamespaceAndPath(resourceLocation.getNamespace(), modelPath)
                    ));
                });

        // Big Stomping Basin Models
        event.register(ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "block/big_stomping_basin_nw")));
        event.register(ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "block/big_stomping_basin_ne")));
        event.register(ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "block/big_stomping_basin_sw")));
        event.register(ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "block/big_stomping_basin_se")));

        // Sprinkler
        event.register(ModelResourceLocation.standalone(SprinklerRenderer.HEAD));

        // Pitchfork
        event.register(ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "item/pitchfork_throwing")));
        event.register(ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "item/2d_pitchfork")));
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                HHModBlockEntities.NEST.get(),
                NestRenderer::new
        );
        event.registerBlockEntityRenderer(
                HHModBlockEntities.BOTTLE_RACK.get(),
                BottleRackRenderer::new
        );
        event.registerBlockEntityRenderer(
                HHModBlockEntities.CRATE.get(),
                CrateRenderer::new
        );
        event.registerBlockEntityRenderer(
                HHModBlockEntities.STOMPING_BASIN.get(),
                StompingBasinRenderer::new
        );
        event.registerBlockEntityRenderer(
                HHModBlockEntities.JAR.get(),
                JarRenderer::new
        );
        event.registerBlockEntityRenderer(
                HHModBlockEntities.TROUGH.get(),
                TroughRenderer::new
        );
        event.registerBlockEntityRenderer(
                HHModBlockEntities.TREE_TAPPER.get(),
                TreeTapperRenderer::new
        );
        event.registerBlockEntityRenderer(
                HHModBlockEntities.BASIN.get(),
                BasinRenderer::new
        );
        event.registerBlockEntityRenderer(
                HHModBlockEntities.SPRINKLER.get(),
                SprinklerRenderer::new
        );
        event.registerBlockEntityRenderer(
                HHModBlockEntities.SCARECROW.get(),
                ScarecrowRenderer::new
        );
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(
                HHModParticleTypes.DRIPPING_SAP.get(),
                DrippingSapParticle.Provider::new
        );
        event.registerSpriteSet(
                HHModParticleTypes.FLIES.get(),
                FliesParticle.Provider::new
        );
        event.registerSpriteSet(
                HHModParticleTypes.FEATHER.get(),
                FeatherParticle.Provider::new
        );
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (var skinModel : PlayerSkin.Model.values()) {
            PlayerRenderer renderer = event.getSkin(skinModel);
            if (renderer != null) {
                renderer.addLayer(new CrowOnShoulderLayer(renderer, event.getEntityModels()));
            }
        }
        for (EntityType<? extends AbstractHorse> type : List.of(EntityType.HORSE, EntityType.DONKEY, EntityType.MULE, EntityType.SKELETON_HORSE, EntityType.ZOMBIE_HORSE)) {
            addHorseshoeLayer(event, type);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addHorseshoeLayer(EntityRenderersEvent.AddLayers event, EntityType<? extends AbstractHorse> type) {
        if (event.getRenderer(type) instanceof LivingEntityRenderer renderer && renderer.getModel() instanceof HorseModel) {
            renderer.addLayer(new HorseshoeLayer(renderer, event.getEntityModels()));
        }
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(
                new IClientItemExtensions() {
                    @Override
                    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                        return CrateItemRenderer.getInstance();
                    }
                },
                HHModItems.CRATE.get()
        );

        event.registerItem(new WateringCanClientExtensions(), WateringCans.itemArray());

        event.registerBlock(new IClientBlockExtensions() {
            @Override
            public boolean areBreakingParticlesTinted(BlockState state, ClientLevel level, BlockPos pos) {
                return false;
            }
        }, HHModBlocks.TRELLIS.get(), HHModBlocks.CROP_TRELLIS.get());

        event.registerItem(
                new IClientItemExtensions() {
                    @Override
                    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                        return PitchforkItemRenderer.getInstance();
                    }
                },
                HHModItems.PITCHFORK.get()
        );

        registerFluidTextures(event, "cooking_oil", HHModFluids.COOKING_OIL.type().get());
        registerFluidTextures(event, "brine", HHModFluids.BRINE.type().get());
        registerFluidTextures(event, "sap", HHModFluids.SAP.type().get());
        registerFluidTextures(event, "syrup", HHModFluids.SYRUP.type().get());
        registerFluidTextures(event, "apple_cider", HHModFluids.APPLE_CIDER.type().get());
        registerFluidTextures(event, "hard_cider", HHModFluids.HARD_CIDER.type().get());
        registerFluidTextures(event, "root_beer", HHModFluids.ROOT_BEER.type().get());
        registerFluidTextures(event, "beer", HHModFluids.BEER.type().get());
        registerFluidTextures(event, "mead", HHModFluids.MEAD.type().get());
        registerFluidTextures(event, "moonshine", HHModFluids.MOONSHINE.type().get());
        registerFluidTextures(event, "blueberry_juice", HHModFluids.BLUEBERRY_JUICE.type().get());
        registerFluidTextures(event, "cherry_juice", HHModFluids.CHERRY_JUICE.type().get());
        registerFluidTextures(event, "green_grape_juice",HHModFluids.GREEN_GRAPE_JUICE.type().get());
        registerFluidTextures(event, "raspberry_juice", HHModFluids.RASPBERRY_JUICE.type().get());
        registerFluidTextures(event, "red_grape_juice", HHModFluids.RED_GRAPE_JUICE.type().get());
        registerFluidTextures(event, "sweet_berry_juice",HHModFluids.SWEET_BERRY_JUICE.type().get());
        registerFluidTextures(event, "melon_juice", HHModFluids.MELON_JUICE.type().get());
        registerFluidTextures(event, "glow_berry_juice", HHModFluids.GLOW_BERRY_JUICE.type().get());
        registerFluidTextures(event, "blueberry_wine", HHModFluids.BLUEBERRY_WINE.type().get());
        registerFluidTextures(event, "cherry_wine", HHModFluids.CHERRY_WINE.type().get());
        registerFluidTextures(event, "green_grape_wine", HHModFluids.GREEN_GRAPE_WINE.type().get());
        registerFluidTextures(event, "raspberry_wine", HHModFluids.RASPBERRY_WINE.type().get());
        registerFluidTextures(event, "red_grape_wine", HHModFluids.RED_GRAPE_WINE.type().get());
        registerFluidTextures(event, "sweet_berry_wine", HHModFluids.SWEET_BERRY_WINE.type().get());
        registerFluidTextures(event, "glow_berry_wine", HHModFluids.GLOW_BERRY_WINE.type().get());
        registerFluidTextures(event, "melon_wine", HHModFluids.MELON_WINE.type().get());
        registerFluidTextures(event, "goat_milk", HHModFluids.GOAT_MILK.type().get());
        if (HHModFluids.PLUM_JUICE != null) registerFluidTextures(event, "plum_juice", HHModFluids.PLUM_JUICE.type().get());
        if (HHModFluids.MULBERRY_JUICE != null) registerFluidTextures(event, "mulberry_juice", HHModFluids.MULBERRY_JUICE.type().get());
        if (HHModFluids.CURRANT_JUICE != null) registerFluidTextures(event, "currant_juice", HHModFluids.CURRANT_JUICE.type().get());
        if (HHModFluids.ORANGE_JUICE != null) registerFluidTextures(event, "orange_juice", HHModFluids.ORANGE_JUICE.type().get());
        if (HHModFluids.STRAWBERRY_JUICE != null) registerFluidTextures(event, "strawberry_juice", HHModFluids.STRAWBERRY_JUICE.type().get());
        if (HHModFluids.PASSION_FRUIT_JUICE != null) registerFluidTextures(event, "passion_fruit_juice", HHModFluids.PASSION_FRUIT_JUICE.type().get());
        if (HHModFluids.DRAGON_FRUIT_JUICE != null) registerFluidTextures(event, "dragon_fruit_juice", HHModFluids.DRAGON_FRUIT_JUICE.type().get());
        if (HHModFluids.PLUM_WINE != null) registerFluidTextures(event, "plum_wine", HHModFluids.PLUM_WINE.type().get());
        if (HHModFluids.MULBERRY_WINE != null) registerFluidTextures(event, "mulberry_wine", HHModFluids.MULBERRY_WINE.type().get());
        if (HHModFluids.CURRANT_WINE != null) registerFluidTextures(event, "currant_wine", HHModFluids.CURRANT_WINE.type().get());
        if (HHModFluids.ORANGE_WINE != null) registerFluidTextures(event, "orange_wine", HHModFluids.ORANGE_WINE.type().get());
        if (HHModFluids.STRAWBERRY_WINE != null) registerFluidTextures(event, "strawberry_wine", HHModFluids.STRAWBERRY_WINE.type().get());
        if (HHModFluids.PASSION_FRUIT_WINE != null) registerFluidTextures(event, "passion_fruit_wine", HHModFluids.PASSION_FRUIT_WINE.type().get());
        if (HHModFluids.DRAGON_FRUIT_WINE != null) registerFluidTextures(event, "dragon_fruit_wine", HHModFluids.DRAGON_FRUIT_WINE.type().get());
        if (HHModFluids.FOUL_BERRY_WINE != null) registerFluidTextures(event, "foul_berry_wine", HHModFluids.FOUL_BERRY_WINE.type().get());
    }

    private static void registerFluidTextures(RegisterClientExtensionsEvent event, String name, FluidType type) {
        ResourceLocation still   = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "block/fluid/" + name + "_still");
        ResourceLocation flowing = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "block/fluid/" + name + "_flow");

        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture()   { return still; }
            @Override public ResourceLocation getFlowingTexture() { return flowing; }
        }, type);
    }

    @SubscribeEvent
    public static void registerItemDecorations(RegisterItemDecorationsEvent event) {
        event.register(HHModItems.SEED_POUCH.get(), (guiGraphics, font, stack, xOffset, yOffset) -> {
            SeedPouchContents contents = stack.get(HHModDataComponents.SEED_POUCH_CONTENTS.get());
            if (contents == null || contents.count() == 0) return false;

            PoseStack pose = guiGraphics.pose();
            pose.pushPose();
            pose.translate(xOffset + 8, yOffset + 8, 200);
            pose.scale(0.5f, 0.5f, 1.0f);
            guiGraphics.renderItem(new ItemStack(contents.seedType()), 0, 0);
            pose.popPose();
            return true;
        });

        for (Item can : WateringCans.itemArray()) {
            event.register(can, (guiGraphics, font, stack, xOffset, yOffset) -> {
                if (ClientConfig.WATERING_CAN_FERTILIZER_DISPLAY.get() == ClientConfig.FertilizerDisplay.ICON) {
                    Item fertilizer = stack.getOrDefault(HHModDataComponents.FERTILIZER_ITEM.get(), Items.AIR);
                    if (fertilizer == Items.AIR || stack.getOrDefault(HHModDataComponents.BONEMEAL_LEVEL.get(), 0) <= 0) return false;
                    PoseStack pose = guiGraphics.pose();
                    pose.pushPose();
                    pose.translate(xOffset + 8, yOffset, 200);
                    pose.scale(0.5f, 0.5f, 1.0f);
                    guiGraphics.renderItem(new ItemStack(fertilizer), 0, 0);
                    pose.popPose();
                    return true;
                }
                int width = WateringCanItem.getFertilizerBarWidth(stack);
                if (width <= 0) return false;
                int x = xOffset + 2;
                int y = yOffset + 12;
                guiGraphics.fill(RenderType.guiOverlay(), x + width, y, x + 13, y + 1, WateringCanItem.FERTILIZER_BAR_BACKGROUND);
                guiGraphics.fill(RenderType.guiOverlay(), x, y, x + width, y + 1, WateringCanItem.FERTILIZER_BAR_COLOR);
                return true;
            });
        }

        ItemProperties.registerGeneric(
                ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "vintage"),
                (stack, level, entity, seed) -> VintageHelper.getVintage(stack));
    }

    private static int cooldownTicks = 0;

    public static void startCooldown() {
        cooldownTicks = 300;
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(HHKeyBindings.POOP);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        boolean pressed = false;
        while (HHKeyBindings.POOP.consumeClick()) {
            pressed = true;
        }
        if (pressed && cooldownTicks <= 0) {
            PacketDistributor.sendToServer(new PlayerPoopPacket());
            cooldownTicks = 300; // optimistic client-side cooldown; server confirmation just reaffirms this
        }
        if (cooldownTicks <= 0) return;
        cooldownTicks--;
        if (cooldownTicks % 4 != 0) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null) return;
        for (int i = 0; i < 2; i++) {
            double ox = (level.random.nextDouble() - 0.5) * 1.5;
            double oy = level.random.nextDouble() * player.getBbHeight();
            double oz = (level.random.nextDouble() - 0.5) * 1.5;
            level.addParticle(HHModParticleTypes.FLIES.get(),
                    player.getX() + ox,
                    player.getY() + oy,
                    player.getZ() + oz,
                    0, 0, 0);
        }
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (Item can : WateringCans.itemArray()) {
                ItemProperties.register(can, ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "pouring"),
                        (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && ItemStack.isSameItem(entity.getUseItem(), stack) ? 1.0F : 0.0F);
            }
            Sheets.addWoodType(HHWoodTypes.CINNAMON);
            EntityRenderers.register(HHModEntities.CROW.get(), CrowRenderer::new);
            EntityRenderers.register(HHModEntities.MANURE_PROJECTILE.get(), ThrownItemRenderer::new);
            EntityRenderers.register(HHModEntities.MANURE_PILE.get(), ManurePileRenderer::new);
            EntityRenderers.register(HHModEntities.THROWN_PITCHFORK.get(), ThrownPitchforkRenderer::new);
            EntityRenderers.register(HHModEntities.THROWN_CLEAVER.get(), ThrownCleaverRenderer::new);
            EntityRenderers.register(HHModEntities.THROWN_HORSESHOE.get(), ThrownHorseshoeRenderer::new);
        });
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CrowModel.LAYER_LOCATION, CrowModel::createBodyLayer);
        event.registerLayerDefinition(ThrownPitchforkModel.LAYER_LOCATION, ThrownPitchforkModel::createBodyLayer);
        event.registerLayerDefinition(ManurePileModel.LAYER_LOCATION, ManurePileModel::createBodyLayer);
        event.registerLayerDefinition(HorseshoeLayer.LAYER_LOCATION, HorseshoeLayer::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(HHModMenuTypes.CASK_MENU.get(), CaskGUI::new);
        event.register(HHModMenuTypes.KEG_MENU.get(), KegGUI::new);
    }

    @SubscribeEvent
    public static void registerRecipeBookCategories(RegisterRecipeBookCategoriesEvent event) {
        RecipeCategories.init(event);
    }
}