package alabaster.hearthandharvest.integration.jade;

import alabaster.hearthandharvest.HearthAndHarvest;
import alabaster.hearthandharvest.common.block.CornStalkBlock;
import alabaster.hearthandharvest.common.block.CrateBlock;
import alabaster.hearthandharvest.common.block.JarBlock;
import alabaster.hearthandharvest.common.block.ScarecrowBlock;
import alabaster.hearthandharvest.common.block.SprinklerBlock;
import alabaster.hearthandharvest.common.block.WateringCanBlock;
import alabaster.hearthandharvest.common.block.trellis.TrellisBlock;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.IWailaClientRegistration;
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
    }
}
