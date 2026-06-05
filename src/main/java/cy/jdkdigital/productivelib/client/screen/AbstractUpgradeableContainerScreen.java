package cy.jdkdigital.productivelib.client.screen;

import cy.jdkdigital.productivelib.common.block.entity.ICapabilityBlockEntity;
import cy.jdkdigital.productivelib.common.block.entity.IUpgradeableBlockEntity;
import cy.jdkdigital.productivelib.common.block.entity.InventoryHandlerHelper;
import cy.jdkdigital.productivelib.container.AbstractContainer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractUpgradeableContainerScreen<T extends AbstractContainer<? extends ICapabilityBlockEntity>> extends AbstractContainerScreen<T>
{
    public AbstractUpgradeableContainerScreen(T container, Inventory inv, Component titleIn) {
        super(container, inv, titleIn, 202, 166);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        super.extractTooltip(guiGraphics, mouseX, mouseY);
        extractCustomTooltips(guiGraphics, mouseX, mouseY);
    }

    protected void extractCustomTooltips(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        List<FormattedCharSequence> tooltipList = new ArrayList<>();
        if (insideUpgradeSlots(mouseX, mouseY) && this.getMenu() instanceof AbstractContainer<? extends ICapabilityBlockEntity> container && container.getBlockEntity() instanceof IUpgradeableBlockEntity upgradeableBlockEntity && upgradeableBlockEntity.getUpgradeHandler() instanceof InventoryHandlerHelper.UpgradeHandler upgradeHandler) {
            for (int slot = 0; slot < 4; slot++) {
                if (insideUpgradeSlot(slot, mouseX, mouseY) && upgradeHandler.getStackInSlot(slot).isEmpty()) {
                    tooltipList.add(Component.translatable("Valid upgrades:").getVisualOrderText());
                    for (Item item : upgradeHandler.getValidUpgrades()) {
                        tooltipList.add(Component.translatable(item.getDescriptionId()).withStyle(ChatFormatting.GOLD).getVisualOrderText());
                    }
                    break;
                }
            }
        }
        if (!tooltipList.isEmpty()) {
            guiGraphics.setTooltipForNextFrame(font, tooltipList, mouseX, mouseY);
        }
    }

    protected boolean insideUpgradeSlots(double mouseX, double mouseY) {
        return isHovering(this.imageWidth - 24, 8, 16, 72, mouseX, mouseY);
    }

    protected boolean insideUpgradeSlot(int slot, double mouseX, double mouseY) {
        return isHovering(this.imageWidth - 24, 8 + 16 * slot + 2 * slot, 16, 16, mouseX, mouseY);
    }

    /**
     * Blit the standard 256x256 GUI background of size {@code imageWidth x imageHeight} at the
     * current screen position. Mirrors the 26.1 extract-pipeline signature so screens don't have
     * to re-derive the RenderPipeline + atlas-size arguments each time.
     */
    protected void blitBackground(GuiGraphicsExtractor graphics, Identifier texture) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
    }

    /**
     * Blit a sub-region of the GUI texture at GUI-local {@code (x, y)}. The {@code u}/{@code v}
     * are texture-pixel coordinates within a 256x256 atlas.
     */
    protected void blitRegion(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v, int w, int h) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + x, this.topPos + y, u, v, w, h, 256, 256);
    }

    /**
     * Returns true if the click landed inside the GUI-local rectangle {@code (x, y, w, h)}.
     * Handles the 26.1 {@link MouseButtonEvent}-based coordinates (no double-cast needed).
     */
    protected boolean clickedInside(MouseButtonEvent event, int x, int y, int w, int h) {
        double mx = event.x();
        double my = event.y();
        return mx >= this.leftPos + x && mx < this.leftPos + x + w
                && my >= this.topPos + y && my < this.topPos + y + h;
    }
}
