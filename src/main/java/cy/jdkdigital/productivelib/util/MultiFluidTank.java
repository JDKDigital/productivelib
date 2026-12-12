package cy.jdkdigital.productivelib.util;

import net.minecraft.core.Holder;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Multi-fluid tank with a shared total capacity across all slots.
 *
 * <p>Built on the 26.1 transfer API ({@link FluidStacksResourceHandler}). Each index holds
 * one fluid resource; the {@linkplain #getCapacity per-index capacity} reports the remaining
 * shared budget so {@link #insert} respects the total.
 */
public class MultiFluidTank extends FluidStacksResourceHandler
{
    public MultiFluidTank(int tanks, int capacity) {
        super(tanks, capacity);
    }

    public int getCapacity() {
        return this.capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int totalFluidAmount() {
        int total = 0;
        for (FluidStack stack : stacks) {
            total += stack.getAmount();
        }
        return total;
    }

    @Override
    protected int getCapacity(int index, FluidResource resource) {
        int totalOther = 0;
        for (int i = 0; i < stacks.size(); i++) {
            if (i != index) {
                totalOther += stacks.get(i).getAmount();
            }
        }
        return Math.max(0, capacity - totalOther);
    }

    /**
     * Move the slot at {@code tank} to the front. No-op if the slot is empty or already at index 0.
     */
    public void moveTankToTop(int tank) {
        if (tank <= 0 || tank >= stacks.size()) return;
        FluidStack moved = stacks.get(tank).copy();
        if (moved.isEmpty()) return;
        for (int i = tank; i > 0; i--) {
            stacks.set(i, stacks.get(i - 1).copy());
        }
        stacks.set(0, moved);
        onContentsChanged(0, FluidStack.EMPTY);
    }

    @Override
    public int insert(FluidResource resource, int amount, TransactionContext transaction) {
        int inserted = insertIntoMatchingSlots(resource, amount, transaction);
        if (inserted < amount) {
            inserted += super.insert(resource, amount - inserted, transaction);
        }
        return inserted;
    }

    private int insertIntoMatchingSlots(FluidResource resource, int amount, TransactionContext transaction) {
        int inserted = 0;
        for (int index = 0; index < size(); index++) {
            if (getAmountAsInt(index) > 0 && getResource(index).equals(resource)) {
                inserted += insert(index, resource, amount - inserted, transaction);
                if (inserted == amount) {
                    break;
                }
            }
        }
        return inserted;
    }

    /**
     * Insert from a {@link SizedFluidIngredient}. Tries each fluid in the ingredient until one
     * inserts a non-zero amount.
     */
    public int insert(SizedFluidIngredient ingredient, TransactionContext transaction) {
        for (Holder<Fluid> holder : ingredient.ingredient().fluids()) {
            int inserted = this.insert(FluidResource.of(holder), ingredient.amount(), transaction);
            if (inserted > 0) return inserted;
        }
        return 0;
    }

    /**
     * Extract a {@link SizedFluidIngredient}-matching fluid from this tank.
     */
    public int extract(SizedFluidIngredient ingredient, TransactionContext transaction) {
        for (Holder<Fluid> holder : ingredient.ingredient().fluids()) {
            int extracted = this.extract(FluidResource.of(holder), ingredient.amount(), transaction);
            if (extracted > 0) return extracted;
        }
        return 0;
    }

    public int getTanks() {
        return size();
    }

    public FluidStack getFluidInTank(int tank) {
        return getResource(tank).toStack(getAmountAsInt(tank));
    }

    /** Contents of the first slot (a fresh copy each call). */
    public FluidStack getFluid() {
        return getFluidInTank(0);
    }

    public int getFluidAmount() {
        return getAmountAsInt(0);
    }

    /** Overwrite the first slot. Bypasses capacity checks, mirroring the legacy {@code FluidTank#setFluid}. */
    public void setFluid(FluidStack stack) {
        if (stack.isEmpty()) {
            set(0, FluidResource.EMPTY, 0);
        } else {
            set(0, FluidResource.of(stack), stack.getAmount());
        }
    }

    /** Remaining room across the shared capacity. */
    public int getSpace() {
        return Math.max(0, getCapacity() - totalFluidAmount());
    }

    public boolean isFluidValid(FluidStack stack) {
        return true;
    }

    /**
     * Insert {@code resource}; returns the amount accepted. {@code execute=false} only simulates.
     */
    public int fill(FluidStack resource, boolean execute) {
        if (resource.isEmpty() || !isFluidValid(resource)) {
            return 0;
        }
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = insert(FluidResource.of(resource), resource.getAmount(), tx);
            if (execute) {
                tx.commit();
            }
            return inserted;
        }
    }

    /** Extract fluid matching {@code resource} up to its amount. */
    public FluidStack drain(FluidStack resource, boolean execute) {
        if (resource.isEmpty()) {
            return FluidStack.EMPTY;
        }
        try (Transaction tx = Transaction.openRoot()) {
            int extracted = extract(FluidResource.of(resource), resource.getAmount(), tx);
            if (execute) {
                tx.commit();
            }
            return extracted > 0 ? resource.copyWithAmount(extracted) : FluidStack.EMPTY;
        }
    }

    /** Extract a fluid matching the ingredient (full {@link SizedFluidIngredient#amount()}). */
    public FluidStack drain(SizedFluidIngredient ingredient, boolean execute) {
        for (Holder<Fluid> holder : ingredient.ingredient().fluids()) {
            FluidStack drained = drain(new FluidStack(holder, ingredient.amount()), execute);
            if (!drained.isEmpty()) {
                return drained;
            }
        }
        return FluidStack.EMPTY;
    }

    /** Extract up to {@code maxDrain} of whatever currently fills the first slot. */
    public FluidStack drain(int maxDrain, boolean execute) {
        FluidStack current = getFluid();
        if (current.isEmpty() || maxDrain <= 0) {
            return FluidStack.EMPTY;
        }
        return drain(current.copyWithAmount(Math.min(maxDrain, current.getAmount())), execute);
    }

    /** No-arg change hook, invoked whenever any slot changes. */
    protected void onContentsChanged() {}

    @Override
    protected void onContentsChanged(int index, FluidStack previousContents) {
        super.onContentsChanged(index, previousContents);
        onContentsChanged();
    }
}
