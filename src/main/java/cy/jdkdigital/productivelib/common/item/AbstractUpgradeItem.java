package cy.jdkdigital.productivelib.common.item;

import cy.jdkdigital.productivelib.common.block.entity.IUpgradeableBlockEntity;
import cy.jdkdigital.productivelib.common.block.entity.InventoryHandlerHelper;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.concurrent.atomic.AtomicBoolean;

public abstract class AbstractUpgradeItem extends Item
{
    public AbstractUpgradeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        if (!world.isClientSide() && context.getPlayer() != null && context.getPlayer().isShiftKeyDown()) {
            if (context.getItemInHand().getItem() instanceof AbstractUpgradeItem) {
                BlockEntity tileEntity = world.getBlockEntity(context.getClickedPos());
                if (tileEntity instanceof IUpgradeableBlockEntity && ((IUpgradeableBlockEntity) tileEntity).acceptsUpgrades()) {
                    AtomicBoolean hasInsertedUpgrade = new AtomicBoolean(false);
                    ResourceHandler<ItemResource> handler = ((IUpgradeableBlockEntity) tileEntity).getUpgradeHandler();
                    if (handler instanceof InventoryHandlerHelper.UpgradeHandler upgradeHandler && upgradeHandler.isValidUpgrade(context.getItemInHand())) {
                        for (int slot = 0; slot < handler.size(); ++slot) {
                            if (ItemUtil.getStack(handler, slot).isEmpty()) {
                                ItemStack upgradeStack = context.getItemInHand().copy();
                                upgradeStack.setCount(1);
                                try (Transaction tx = Transaction.openRoot()) {
                                    int inserted = handler.insert(slot, ItemResource.of(upgradeStack), 1, tx);
                                    if (inserted > 0) {
                                        tx.commit();
                                        hasInsertedUpgrade.set(true);
                                    }
                                }
                                break;
                            }
                        }
                    }
                    if (hasInsertedUpgrade.get()) {
                        context.getPlayer().swing(context.getHand());
                        if (!context.getPlayer().isCreative()) {
                            context.getItemInHand().shrink(1);
                        }
                        return InteractionResult.SUCCESS;
                    }
                }
            }
        }
        return super.useOn(context);
    }
}
