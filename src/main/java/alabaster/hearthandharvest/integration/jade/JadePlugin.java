package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.block.CaskBlock;
import alabaster.hearthandharvest.common.block.CornStalkBlock;
import alabaster.hearthandharvest.common.block.CrateBlock;
import alabaster.hearthandharvest.common.block.JarBlock;
import alabaster.hearthandharvest.common.block.KegBlock;
import alabaster.hearthandharvest.common.block.ScarecrowBlock;
import alabaster.hearthandharvest.common.block.SprinklerBlock;
import alabaster.hearthandharvest.common.block.StompingBasinBlock;
import alabaster.hearthandharvest.common.block.TreeTapperBlock;
import alabaster.hearthandharvest.common.block.TroughBlock;
import alabaster.hearthandharvest.common.block.WateringCanBlock;
import alabaster.hearthandharvest.common.block.entity.CaskBlockEntity;
import alabaster.hearthandharvest.common.block.entity.KegBlockEntity;
import alabaster.hearthandharvest.common.block.entity.StompingBasinBlockEntity;
import alabaster.hearthandharvest.common.block.tree.FruitLeavesBlock;
import alabaster.hearthandharvest.common.block.tree.HangingFruitBlock;
import alabaster.hearthandharvest.common.block.trellis.TrellisBlock;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class JadePlugin implements IWailaPlugin {

    public static final ResourceLocation TRELLIS_PLANT = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "trellis_plant");
    public static final ResourceLocation JARS = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "jars");
    public static final ResourceLocation CORN_STALK = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "corn_stalk");
    public static final ResourceLocation CRATE = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "crate");
    public static final ResourceLocation SCARECROW = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "scarecrow");
    public static final ResourceLocation SPRINKLER = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "sprinkler");
    public static final ResourceLocation WATERING_CAN = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "watering_can");
    public static final ResourceLocation CASK = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "cask");
    public static final ResourceLocation KEG = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "keg");
    public static final ResourceLocation TREE_TAPPER = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "tree_tapper");
    public static final ResourceLocation TROUGH = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "trough");
    public static final ResourceLocation STOMPING_BASIN = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "stomping_basin");
    public static final ResourceLocation FRUIT_TREE = ResourceLocation.fromNamespaceAndPath(HearthAndHarvest.MODID, "fruit_tree");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(CaskProvider.INSTANCE, CaskBlockEntity.class);
        registration.registerBlockDataProvider(KegProvider.INSTANCE, KegBlockEntity.class);
        registration.registerBlockDataProvider(StompingBasinProvider.INSTANCE, StompingBasinBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(TrellisPlantProvider.INSTANCE, TrellisBlock.class);
        registration.registerBlockIcon(JarProvider.INSTANCE, JarBlock.class);
        registration.registerBlockComponent(JarProvider.INSTANCE, JarBlock.class);
        registration.registerBlockComponent(CornStalkProvider.INSTANCE, CornStalkBlock.class);
        registration.registerBlockComponent(CrateProvider.INSTANCE, CrateBlock.class);
        registration.registerBlockComponent(ScarecrowProvider.INSTANCE, ScarecrowBlock.class);
        registration.registerBlockComponent(SprinklerProvider.INSTANCE, SprinklerBlock.class);
        registration.registerBlockComponent(WateringCanProvider.INSTANCE, WateringCanBlock.class);
        registration.registerBlockComponent(CaskProvider.INSTANCE, CaskBlock.class);
        registration.registerBlockComponent(KegProvider.INSTANCE, KegBlock.class);
        registration.registerBlockComponent(TreeTapperProvider.INSTANCE, TreeTapperBlock.class);
        registration.registerBlockComponent(TroughProvider.INSTANCE, TroughBlock.class);
        registration.registerBlockComponent(StompingBasinProvider.INSTANCE, StompingBasinBlock.class);
        registration.registerBlockComponent(FruitTreeProvider.INSTANCE, HangingFruitBlock.class);
        registration.registerBlockComponent(FruitTreeProvider.INSTANCE, FruitLeavesBlock.class);
    }
}
