package alabaster.hearthandharvest.common.block.entity;

import alabaster.hearthandharvest.common.block.trellis.TrellisBlock;
import alabaster.hearthandharvest.common.block.trellis.TrellisPlant;
import alabaster.hearthandharvest.common.registry.HHModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

import javax.annotation.Nullable;

public class TrellisBlockEntity extends BlockEntity {

    public static final ModelProperty<PlantModel> PLANT_MODEL = new ModelProperty<>();

    @Nullable
    private ResourceLocation plant;
    private int age;

    public TrellisBlockEntity(BlockPos pos, BlockState state) {
        super(HHModBlockEntities.TRELLIS.get(), pos, state);
    }

    @Nullable
    public ResourceLocation getPlant() {
        return plant;
    }

    public boolean hasPlant() {
        return plant != null;
    }

    public int getAge() {
        return age;
    }

    public void setPlant(@Nullable ResourceLocation plant, int age) {
        this.plant = plant;
        this.age = plant == null ? 0 : age;
        sync();
    }

    public void setAge(int age) {
        if (plant == null || this.age == age) return;
        this.age = age;
        sync();
    }

    public void updateGlow() {
        if (level == null || level.isClientSide()) return;
        BlockState state = getBlockState();
        if (!state.hasProperty(TrellisBlock.GLOWING)) return;
        TrellisPlant data = TrellisPlant.get(level.registryAccess(), plant);
        boolean glow = data != null && data.glows(age);
        if (state.getValue(TrellisBlock.GLOWING) != glow) {
            level.setBlock(worldPosition, state.setValue(TrellisBlock.GLOWING, glow), Block.UPDATE_ALL);
        }
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            updateGlow();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (plant != null) {
            tag.putString("plant", plant.toString());
            tag.putInt("age", age);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        plant = tag.contains("plant") ? ResourceLocation.tryParse(tag.getString("plant")) : null;
        age = plant == null ? 0 : tag.getInt("age");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        loadWithComponents(pkt.getTag(), registries);
        requestModelDataUpdate();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_IMMEDIATE);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        loadWithComponents(tag, registries);
        requestModelDataUpdate();
    }

    @Override
    public ModelData getModelData() {
        if (plant == null) return ModelData.EMPTY;
        return ModelData.builder().with(PLANT_MODEL, new PlantModel(plant, age)).build();
    }

    public record PlantModel(ResourceLocation id, int age) {
    }
}
