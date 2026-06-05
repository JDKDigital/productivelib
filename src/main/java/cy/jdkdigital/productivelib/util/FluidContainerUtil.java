package cy.jdkdigital.productivelib.util;

import cy.jdkdigital.productivelib.client.FluidRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * GUI helpers for drawing fluid bars. 26.1 removed the legacy fluid GUI rendering path; this util
 * goes through the new {@link GuiGraphicsExtractor} {@code fill}/{@code blitSprite} APIs and reads
 * the fluid model for sprite + tint so modded fluids render correctly.
 */
public class FluidContainerUtil
{
    public static void bindTexture(Identifier texture) {
        // No-op: legacy hook kept for binary compatibility with downstream mods. 26.1 routes
        // texture binding through the GuiGraphicsExtractor blit/blitSprite pipeline.
    }

    public static void renderFluidTank(GuiGraphicsExtractor matrices, AbstractContainerScreen<?> screen, FluidStack stack, int capacity, int x, int y, int width, int height) {
        renderFluidTank(matrices, screen, stack, stack.getAmount(), capacity, x, y, width, height, 0, 0, 0);
    }

    public static void renderFluidTank(GuiGraphicsExtractor matrices, AbstractContainerScreen<?> screen, FluidStack stack, int capacity, int x, int y, int width, int height, int depth, int xOffset, int yOffset) {
        renderFluidTank(matrices, screen, stack, stack.getAmount(), capacity, x, y, width, height, depth, xOffset, yOffset);
    }

    public static void renderFluidTank(GuiGraphicsExtractor matrices, AbstractContainerScreen<?> screen, FluidStack stack, int amount, int capacity, int x, int y, int width, int height, int depth, int xOffset, int yOffset) {
        if (stack.isEmpty() || capacity <= 0 || amount <= 0) {
            return;
        }
        int fluidHeight = Math.min(height * amount / capacity, height);
        int startX = screen.getLeftPos() + x + xOffset;
        int startY = screen.getTopPos() + y + (height - fluidHeight) + yOffset;
        int color = getFluidColor(stack);
        matrices.fill(startX, startY, startX + width, startY + fluidHeight, color);
    }

    /**
     * Tile the fluid's still-sprite across {@code width}x{@code height} starting at GUI-local
     * {@code (x, y)}, filling from the bottom up. The sprite is drawn at its native pixel size and
     * edge tiles are CROPPED via the sub-region {@code blitSprite} overload — never stretched — so
     * a tank whose width/height isn't a multiple of the sprite size doesn't squash the texture.
     */
    public static void renderTiledFluid(GuiGraphicsExtractor matrices, AbstractContainerScreen<?> screen, FluidStack stack, int amount, int capacity, int x, int y, int width, int height) {
        if (stack.isEmpty() || capacity <= 0 || amount <= 0) {
            return;
        }
        @SuppressWarnings("deprecation")
        Identifier atlas = TextureAtlas.LOCATION_BLOCKS;
        Identifier stillTexture = FluidRenderHelper.stillSprite(stack).contents().name();
        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().get(new SpriteId(atlas, stillTexture));
        int tint = FluidRenderHelper.fluidTint(stack);
        int filledHeight = Math.min(height * amount / capacity, height);
        int startX = screen.getLeftPos() + x;
        int bottomY = screen.getTopPos() + y + height;

        int topY = bottomY - filledHeight;
        int spriteW = Math.max(1, sprite.contents().width());
        int spriteH = Math.max(1, sprite.contents().height());

        // Scissor-clip to the filled rectangle, then tile full native-size sprites from the bottom-left.
        // Overflow past the top waterline and the right edge is clipped, so partial edges crop instead
        // of squashing (the sub-region blitSprite overload only accepts GUI-set Identifiers, not a
        // block-atlas TextureAtlasSprite).
        matrices.enableScissor(startX, topY, startX + width, bottomY);
        for (int py = bottomY - spriteH; py > topY - spriteH; py -= spriteH) {
            for (int px = startX; px < startX + width; px += spriteW) {
                matrices.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, px, py, spriteW, spriteH, tint);
            }
        }
        matrices.disableScissor();
    }

    /**
     * ARGB color used to render the fluid in GUIs. Reads from the fluid model's tint source so
     * modded fluids paint with their canonical colour; falls back to a hard-coded value for
     * water/lava (always-valid, even before the model manager is ready).
     */
    public static int getFluidColor(FluidStack stack) {
        Fluid fluid = stack.getFluid();
        if (fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER) {
            return 0xFF3F76E4;
        }
        if (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA) {
            return 0xFFCF6E1A;
        }
        try {
            return FluidRenderHelper.fluidTint(stack);
        } catch (Exception e) {
            return 0xFF7A9BD8;
        }
    }

    /** Convenience overload for legacy callers. */
    public static int getFluidColor(Fluid fluid) {
        return getFluidColor(new FluidStack(fluid, 1));
    }
}
