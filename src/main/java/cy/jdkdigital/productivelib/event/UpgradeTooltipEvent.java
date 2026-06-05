package cy.jdkdigital.productivelib.event;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class UpgradeTooltipEvent extends Event
{
    private final ItemStack stack;
    private final Item.TooltipContext context;
    private final Consumer<Component> tooltipComponents;
    @Nullable
    private List<Identifier> entities;
    private final List<TooltipComponent> validBlocks;

    public UpgradeTooltipEvent(ItemStack stack, Item.TooltipContext context, Consumer<Component> tooltipComponents, @Nullable List<Identifier> entities) {
        this.stack = stack;
        this.context = context;
        this.tooltipComponents = tooltipComponents;
        this.validBlocks = new ArrayList<>();
        this.entities = entities;
    }

    public ItemStack getStack() {
        return stack;
    }

    public Item.TooltipContext getContext() {
        return context;
    }

    public Consumer<Component> getTooltipComponents() {
        return tooltipComponents;
    }

    @Nullable
    public List<Identifier> getEntities() {
        return entities;
    }

    public void setEntities(@Nullable List<Identifier> entities) {
        this.entities = entities;
    }

    public List<TooltipComponent> getValidBlocks() {
        return validBlocks;
    }

    public void addValidBlock(TooltipComponent blockName) {
        this.validBlocks.add(blockName);
    }

    public void addValidBlock(Component blockName, String translationKey) {
        this.validBlocks.add(new TooltipComponent(blockName, translationKey));
    }

    public void addValidBlock(Component blockName, String translationKey, int value) {
        this.validBlocks.add(new TooltipComponent(blockName, translationKey, value));
    }

    public record TooltipComponent(Component blockName, String translationKey, int value) {
        public TooltipComponent(Component blockName, String translationKey) {
            this(blockName, translationKey, 0);
        }
    }
}
