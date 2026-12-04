package alabaster.hearthandharvest.common.block.entity.container;

import alabaster.hearthandharvest.common.registry.HHModBlocks;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;

public class PrepTableMenu extends CraftingMenu {
    private final ContainerLevelAccess access;

    public PrepTableMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(id, inventory, access);
        this.access = access;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, HHModBlocks.PREP_TABLE.get());
    }
}
