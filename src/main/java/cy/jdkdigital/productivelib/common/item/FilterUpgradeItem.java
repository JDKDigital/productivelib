package cy.jdkdigital.productivelib.common.item;

import cy.jdkdigital.productivelib.event.AddEntityToFilterEvent;
import cy.jdkdigital.productivelib.event.UpgradeTooltipEvent;
import cy.jdkdigital.productivelib.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.neoforge.common.NeoForge;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class FilterUpgradeItem extends UpgradeItem
{
    public FilterUpgradeItem(Properties properties) {
        super(properties);
    }

    public static void addAllowedEntity(ItemStack stack, Identifier entity) {
        List<Identifier> list = stack.getOrDefault(ModDataComponents.ENTITY_TYPE_LIST, new ArrayList<>());
        if (!list.contains(entity)) {
            var newList = new ArrayList<>(list);
            newList.add(entity);
            stack.set(ModDataComponents.ENTITY_TYPE_LIST, newList);
        }
    }

    @Override
    public void appendHoverText(ItemStack pStack, TooltipContext pContext, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipComponents, TooltipFlag pTooltipFlag) {
        super.appendHoverText(pStack, pContext, tooltipDisplay, tooltipComponents, pTooltipFlag);

        List<Identifier> entities = pStack.getOrDefault(ModDataComponents.ENTITY_TYPE_LIST, new ArrayList<>());

        if (!entities.isEmpty()) {
            tooltipComponents.accept(Component.translatable("productivelib.information.upgrade.upgrade_entity_filter.list_header").withStyle(ChatFormatting.WHITE));

            var event = NeoForge.EVENT_BUS.post(new UpgradeTooltipEvent(pStack, pContext, tooltipComponents, new ArrayList<>(entities)));
            if (event.getEntities() != null) {
                event.getEntities().forEach(id -> {
                    tooltipComponents.accept(Component.translatable("productivelib.information.upgrade.upgrade_entity_filter.list_item", Component.translatable("entity." + id.getNamespace() + "." + id.getPath()).getString()).withStyle(ChatFormatting.GOLD));
                });
            }
        }

        if (entities.isEmpty()) {
            tooltipComponents.accept(Component.translatable("productivelib.information.upgrade.upgrade_entity_filter.empty").withStyle(ChatFormatting.WHITE));
        } else {
            tooltipComponents.accept(Component.translatable("productivelib.information.upgrade.upgrade_entity_filter.clear").withStyle(ChatFormatting.WHITE));
        }
    }

    @Nonnull
    @Override
    public InteractionResult interactLivingEntity(ItemStack itemStack, Player player, LivingEntity targetIn, InteractionHand hand) {
        if (targetIn.level().isClientSide()) {
            return InteractionResult.PASS;
        }

        var event = NeoForge.EVENT_BUS.post(new AddEntityToFilterEvent(targetIn.level(), targetIn, BuiltInRegistries.ENTITY_TYPE.getKey(targetIn.getType())));
        if (!event.isCanceled()) {
            addAllowedEntity(itemStack, event.getKey());
            player.setItemInHand(hand, itemStack);
        }

        return InteractionResult.SUCCESS;
    }
}
