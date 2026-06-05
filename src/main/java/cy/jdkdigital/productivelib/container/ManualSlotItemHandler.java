package cy.jdkdigital.productivelib.container;

import cy.jdkdigital.productivelib.common.block.entity.InventoryHandlerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;

public class ManualSlotItemHandler extends ResourceHandlerSlot
{
    private final InventoryHandlerHelper.BlockEntityItemStackHandler handler;
    private boolean enabled = true;

    public ManualSlotItemHandler(InventoryHandlerHelper.BlockEntityItemStackHandler itemHandler, int index, int xPosition, int yPosition) {
        super(itemHandler, itemHandler::set, index, xPosition, yPosition);
        this.handler = itemHandler;
    }

    @Override
    public boolean mayPlace(@Nonnull ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return handler.isInputSlotItem(this.getSlotIndex(), stack) && handler.isItemValid(this.getSlotIndex(), stack, false);
    }

    @Override
    public boolean mayPickup(Player playerIn) {
        return !handler.getResource(this.getSlotIndex()).isEmpty();
    }

    @Override
    public int getMaxStackSize() {
        if (handler instanceof InventoryHandlerHelper.UpgradeHandler) {
            return 1;
        }
        return super.getMaxStackSize();
    }

    @Override
    public int getMaxStackSize(@NotNull ItemStack stack) {
        if (handler instanceof InventoryHandlerHelper.UpgradeHandler) {
            return 1;
        }
        return super.getMaxStackSize(stack);
    }

    /**
     * Returns the underlying handler this slot view delegates to. Useful for menus that need to
     * tell main-inventory slots apart from upgrade or player slots by their handler identity.
     */
    public InventoryHandlerHelper.BlockEntityItemStackHandler getItemHandler() {
        return handler;
    }

    public void enable() {
        this.enabled = true;
    }

    public void disable() {
        this.enabled = false;
    }

    @Override
    public boolean isActive() {
        return enabled;
    }
}
