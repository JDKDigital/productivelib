package cy.jdkdigital.productivelib.common.block.entity;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public interface IUpgradeableBlockEntity
{
    ResourceHandler<ItemResource> getUpgradeHandler();

    default boolean acceptsUpgrades() {
        return true;
    }

    default int getUpgradeCount(Item item) {
        AtomicInteger numberOfUpgrades = new AtomicInteger();
        ResourceHandler<ItemResource> handler = getUpgradeHandler();
        if (handler != null) {
            for (int slot = 0; slot < handler.size(); ++slot) {
                ItemStack stack = ItemUtil.getStack(handler, slot);
                if (stack.is(item)) {
                    numberOfUpgrades.getAndIncrement();
                }
            }
        }
        return numberOfUpgrades.get();
    }

    default List<ItemStack> getInstalledUpgrades(@Nullable Item upgradeItem) {
        List<ItemStack> upgrades = new ArrayList<>();
        ResourceHandler<ItemResource> handler = getUpgradeHandler();
        if (handler != null) {
            for (int slot = 0; slot < handler.size(); ++slot) {
                ItemStack stack = ItemUtil.getStack(handler, slot);
                if (upgradeItem == null || stack.is(upgradeItem)) {
                    upgrades.add(stack);
                }
            }
        }
        return upgrades;
    }
}
