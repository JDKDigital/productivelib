package cy.jdkdigital.productivelib.common.block.entity;

import cy.jdkdigital.productivelib.common.item.AbstractUpgradeItem;
import cy.jdkdigital.productivelib.event.CollectValidUpgradesEvent;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class InventoryHandlerHelper
{
    // TODO don't hardcode slot meaning, make abstract
    public static final int BOTTLE_SLOT = 0;
    public static final int INPUT_SLOT = 1;
    public static final int FLUID_ITEM_OUTPUT_SLOT = 11;

    public static final int[] OUTPUT_SLOTS = new int[]{2, 3, 4, 5, 6, 7, 8, 9, 10};

    private static int getAvailableOutputSlot(BlockEntityItemStackHandler handler, ItemStack insertStack) {
        return getAvailableOutputSlot(handler, insertStack, new ArrayList<>());
    }

    private static int getAvailableOutputSlot(BlockEntityItemStackHandler handler, ItemStack insertStack, List<Integer> blacklistedSlots) {
        int emptySlot = -1;
        for (int slot : handler.getOutputSlots()) {
            if (blacklistedSlots.contains(slot)) {
                continue;
            }

            ItemStack stack = handler.getStackInSlot(slot);

            if (stack.isEmpty() && emptySlot == -1) {
                emptySlot = slot;
            } else if (!stack.isEmpty() && canCombineStacks(insertStack, stack)) {
                return slot;
            }
        }

        return emptySlot;
    }

    private static boolean canCombineStacks(ItemStack stack1, ItemStack stack2) {
        if (!areItemsAndTagsEqual(stack1, stack2)) {
            return false;
        }

        if (stack1.getCount() + stack2.getCount() > stack1.getMaxStackSize()) {
            return false;
        }

        return true;
    }

    public static boolean areItemsAndTagsEqual(ItemStack stack1, ItemStack stack2) {
        return (
                    stack1.isEmpty() && stack2.isEmpty()
                ) ||
                (
                    stack1.getItem() == stack2.getItem() && areItemStackTagsEqual(stack1, stack2)
                );
    }

    @Deprecated
    public static boolean areItemStackTagsEqual(ItemStack stackA, ItemStack stackB) {
        return ItemStack.isSameItemSameComponents(stackA, stackB);
    }

    public static class BlockEntityItemStackHandler extends ItemStacksResourceHandler implements RecipeInput
    {
        protected BlockEntity blockEntity;

        public BlockEntityItemStackHandler(int size) {
            this(size, null);
        }

        public BlockEntityItemStackHandler(int size, @Nullable BlockEntity blockEntity) {
            super(size);
            this.blockEntity = blockEntity;
        }

        public int[] getOutputSlots() {
            return OUTPUT_SLOTS;
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            if (blockEntity != null) {
                blockEntity.setChanged();
            }
        }

        public boolean isInputSlot(int slot) {
            return slot == BOTTLE_SLOT || slot == INPUT_SLOT;
        }

        public boolean isInsertableSlot(int slot) {
            return slot != BOTTLE_SLOT && slot != INPUT_SLOT && slot != FLUID_ITEM_OUTPUT_SLOT;
        }

        public boolean isContainerItem(Item item) {
            return item == Items.GLASS_BOTTLE;
        }

        public boolean isInputSlotItem(int slot, ItemStack item) {
            return (slot == BOTTLE_SLOT && isContainerItem(item.getItem())) || (slot == FLUID_ITEM_OUTPUT_SLOT && !isContainerItem(item.getItem()));
        }

        /**
         * Resize this handler. Existing contents are preserved up to {@code size}; trailing slots
         * (if growing) start empty.
         */
        public void setSize(int size) {
            NonNullList<ItemStack> newStacks = NonNullList.withSize(size, ItemStack.EMPTY);
            for (int i = 0; i < this.stacks.size() && i < size; i++) {
                ItemStack stack = this.stacks.get(i);
                if (!stack.isEmpty()) {
                    newStacks.set(i, stack);
                }
            }
            setStacks(newStacks);
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            return isItemValid(index, resource.toStack(1), true);
        }

        /**
         * Block external (hopper / pipe) extraction from input slots. Players can still take
         * items out of input slots via the GUI because ManualSlotItemHandler bypasses this path.
         */
        @Override
        public int extract(int slot, ItemResource resource, int amount, TransactionContext tx) {
            if (isInputSlot(slot)) {
                return 0;
            }
            return super.extract(slot, resource, amount, tx);
        }

        public boolean isItemValid(int slot, @Nonnull ItemStack stack, boolean fromAutomation) {
            if (isInputSlotItem(slot, stack)) {
                return true;
            }
            return !fromAutomation && isInsertableSlot(slot);
        }

        /**
         * Convenience accessor — returns an {@link ItemStack} representation of the slot's contents.
         * Returns a fresh stack each call.
         */
        public ItemStack getStackInSlot(int slot) {
            return ItemUtil.getStack(this, slot);
        }

        /**
         * Convenience: directly write a stack into a slot.
         */
        public void setStackInSlot(int slot, ItemStack stack) {
            this.set(slot, ItemResource.of(stack), stack.getCount());
        }

        /**
         * Bridges the legacy {@code IItemHandler#extractItem(int, int, boolean)} API onto the new
         * transactional {@link #extract} entry point. Returns the extracted stack (empty if nothing
         * was extracted).
         */
        @Nonnull
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return extractItem(slot, amount, simulate, true);
        }

        @Nonnull
        public ItemStack extractItem(int slot, int amount, boolean simulate, boolean fromAutomation) {
            if (fromAutomation && isInputSlot(slot)) {
                return ItemStack.EMPTY;
            }
            ItemResource resource = getResource(slot);
            if (resource.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            try (Transaction tx = Transaction.openRoot()) {
                int extracted = super.extract(slot, resource, amount, tx);
                if (extracted <= 0) {
                    return ItemStack.EMPTY;
                }
                if (!simulate) {
                    tx.commit();
                }
                return resource.toStack(extracted);
            }
        }

        /**
         * Bridges legacy {@code IItemHandler#insertItem(int, ItemStack, boolean)} — returns the
         * leftover that could not be inserted.
         */
        @Nonnull
        public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            return insertItem(slot, stack, simulate, true);
        }

        @Nonnull
        public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate, boolean fromAutomation) {
            return ItemUtil.insertItemReturnRemaining(this, slot, stack, simulate, null);
        }

        /**
         * Insert a stack across the output slots, splitting into stack-sized pieces. Returns any
         * leftover that could not be placed.
         */
        public ItemStack addOutput(@Nonnull ItemStack stack) {
            List<Integer> outputStacks = new LinkedList<>();
            while (stack.getCount() > 0) {
                if (stack.getCount() <= 64) {
                    outputStacks.add(stack.getCount());
                    break;
                }
                outputStacks.add(64);
                stack.setCount(stack.getCount() - 64);
            }
            Iterator<Integer> iterator = outputStacks.iterator();
            while (iterator.hasNext()) {
                stack.setCount(iterator.next());
                int slot = getAvailableOutputSlot(this, stack);
                if (slot != -1) {
                    ItemStack existingStack = getStackInSlot(slot);
                    if (existingStack.isEmpty()) {
                        setStackInSlot(slot, stack.copy());
                    } else {
                        ItemStack combined = existingStack.copy();
                        combined.grow(stack.getCount());
                        setStackInSlot(slot, combined);
                    }
                    iterator.remove();
                }
            }
            stack.setCount(outputStacks.stream().mapToInt(Integer::intValue).sum());
            return stack;
        }

        public boolean canFitStacks(List<ItemStack> stacks) {
            List<Integer> usedSlots = new ArrayList<>();
            for (ItemStack stack : stacks) {
                int slot = getAvailableOutputSlot(this, stack, usedSlots);
                if (slot < 0) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            return getStackInSlot(slot);
        }

        @Override
        public int size() {
            return super.size();
        }
    }

    // For modifying valid upgrades in other mods' blocks
    public static class UpgradeHandler extends BlockEntityItemStackHandler
    {
        private final List<Item> validUpgrades;

        @Deprecated
        public UpgradeHandler(int size, BlockEntity tileEntity) {
            this(size, tileEntity, List.of());
        }

        public UpgradeHandler(int size, BlockEntity tileEntity, List<Item> validUpgrades) {
            super(size, tileEntity);
            this.validUpgrades = new ArrayList<>(validUpgrades);
        }

        @Override
        public boolean isInputSlot(int slot) {
            return false;
        }

        @Override
        public boolean isInsertableSlot(int slot) {
            return true;
        }

        @Override
        public boolean isInputSlotItem(int slot, ItemStack item) {
            return item.getItem() instanceof AbstractUpgradeItem && isValidUpgrade(item);
        }

        @Override
        protected int getCapacity(int index, ItemResource resource) {
            return 1;
        }

        public boolean isValidUpgrade(ItemStack item) {
            return getValidUpgrades().contains(item.getItem());
        }

        public List<Item> getValidUpgrades() {
            var event = NeoForge.EVENT_BUS.post(new CollectValidUpgradesEvent(this.blockEntity, this.validUpgrades));
            return event.getValidUpgrades();
        }
    }
}
