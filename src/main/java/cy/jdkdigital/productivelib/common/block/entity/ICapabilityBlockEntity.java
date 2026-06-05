package cy.jdkdigital.productivelib.common.block.entity;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

public interface ICapabilityBlockEntity
{
    public ResourceHandler<ItemResource> getItemHandler();
    public EnergyHandler getEnergyHandler();
    public ResourceHandler<FluidResource> getFluidHandler();
}
