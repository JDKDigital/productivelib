package cy.jdkdigital.productivelib.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.Nameable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;

public abstract class CapabilityBlockEntity extends AbstractBlockEntity implements ICapabilityBlockEntity, Nameable
{
    public CapabilityBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public Component getName() {
        return Component.translatable(this.getBlockState().getBlock().getDescriptionId());
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    public ResourceHandler<ItemResource> getItemHandler() {
        return null;
    }
    @Override
    public EnergyHandler getEnergyHandler() {
        return null;
    }
    @Override
    public ResourceHandler<FluidResource> getFluidHandler() {
        return null;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (this.level == null) {
            return;
        }
        ResourceHandler<ItemResource> handler = getItemHandler();
        if (handler != null) {
            for (int slot = 0; slot < handler.size(); ++slot) {
                ItemStack stack = ItemUtil.getStack(handler, slot);
                if (!stack.isEmpty()) {
                    Containers.dropItemStack(this.level, pos.getX(), pos.getY(), pos.getZ(), stack);
                }
            }
        }
        if (this instanceof IUpgradeableBlockEntity upgradeable) {
            ResourceHandler<ItemResource> upgradeHandler = upgradeable.getUpgradeHandler();
            if (upgradeHandler != null) {
                for (int slot = 0; slot < upgradeHandler.size(); ++slot) {
                    ItemStack stack = ItemUtil.getStack(upgradeHandler, slot);
                    if (!stack.isEmpty()) {
                        Containers.dropItemStack(this.level, pos.getX(), pos.getY(), pos.getZ(), stack);
                    }
                }
            }
        }
    }

    @Override
    public void savePacketNBT(ValueOutput output) {
        super.savePacketNBT(output);
        ResourceHandler<ItemResource> invHandler = getItemHandler();
        if (invHandler instanceof ValueIOSerializable serializable) {
            output.putChild("inv", serializable);
        }

        EnergyHandler energyHandler = getEnergyHandler();
        if (energyHandler instanceof ValueIOSerializable serializable) {
            output.putChild("energy", serializable);
        }

        ResourceHandler<FluidResource> fluidHandler = getFluidHandler();
        if (fluidHandler instanceof ValueIOSerializable serializable) {
            output.putChild("fluid", serializable);
        }

        if (this instanceof IUpgradeableBlockEntity upgradeable) {
            ResourceHandler<ItemResource> upgradeHandler = upgradeable.getUpgradeHandler();
            if (upgradeHandler instanceof ValueIOSerializable serializable) {
                output.putChild("upgrades", serializable);
            }
        }
    }

    @Override
    public void loadPacketNBT(ValueInput input) {
        super.loadPacketNBT(input);
        ResourceHandler<ItemResource> invHandler = getItemHandler();
        if (invHandler instanceof ValueIOSerializable serializable) {
            input.readChild("inv", serializable);
        }

        EnergyHandler energyHandler = getEnergyHandler();
        if (energyHandler instanceof ValueIOSerializable serializable) {
            input.readChild("energy", serializable);
        }

        ResourceHandler<FluidResource> fluidHandler = getFluidHandler();
        if (fluidHandler instanceof ValueIOSerializable serializable) {
            input.readChild("fluid", serializable);
        }

        if (this instanceof IUpgradeableBlockEntity upgradeable) {
            ResourceHandler<ItemResource> upgradeHandler = upgradeable.getUpgradeHandler();
            if (upgradeHandler instanceof ValueIOSerializable serializable) {
                input.readChild("upgrades", serializable);
            }
        }
    }
}
