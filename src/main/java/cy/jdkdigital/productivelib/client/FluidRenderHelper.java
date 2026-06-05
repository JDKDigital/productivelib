package cy.jdkdigital.productivelib.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import cy.jdkdigital.productivelib.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.fluids.FluidStack;
import org.joml.Matrix4f;

/**
 * Reads fluid still/flowing sprites and tint from the 26.1 data-driven fluid model
 * ({@link FluidModel} via {@link net.minecraft.client.renderer.block.FluidStateModelSet}), replacing the
 * removed {@code IClientFluidTypeExtensions#getStillTexture/getFlowingTexture/getTintColor}.
 * <p>
 * The render methods take the {@link Matrix4f} pose supplied by
 * {@link net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer} (no more {@code PoseStack}).
 */
public class FluidRenderHelper
{
    public static final float pixelFraction = 0.0625f;
    public static final float halfPixelFraction = 0.03125f;

    private static FluidModel fluidModel(FluidStack fluidStack) {
        return Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluidStack.getFluid().defaultFluidState());
    }

    public static TextureAtlasSprite stillSprite(FluidStack fluidStack) {
        return fluidModel(fluidStack).stillMaterial().sprite();
    }

    public static TextureAtlasSprite flowingSprite(FluidStack fluidStack) {
        return fluidModel(fluidStack).flowingMaterial().sprite();
    }

    /** Raw RGB tint from the fluid model (or {@code -1} if untinted). */
    public static int tint(FluidStack fluidStack) {
        FluidModel model = fluidModel(fluidStack);
        return model.tintSource() != null ? model.tintSource().color(fluidStack.getFluid().defaultFluidState().createLegacyBlock()) : -1;
    }

    /** Opaque ARGB tint of a fluid, for flat GUI fill. */
    public static int fluidTint(FluidStack fluidStack) {
        return 0xFF000000 | (tint(fluidStack) & 0xFFFFFF);
    }

    public static float[] fluidColor(FluidStack fluidStack, float opacity) {
        float[] color = ColorUtil.getComponents(tint(fluidStack));
        color[3] = opacity;
        return color;
    }

    public static void renderFullFluidLayer(Matrix4f lastPose, VertexConsumer vertexBuffer, float fluidYStart, float fluidYEnd, int[] xRange, int[] zRange, FluidStack fluidStack, int combinedLightIn, int combinedOverlayIn, float opacity, float shrinkage) {
        float[] color = fluidColor(fluidStack, opacity);
        TextureAtlasSprite sprite = stillSprite(fluidStack);

        for (int xd : xRange) {
            for (int zd : zRange) {
                float x1 = pixelFraction * 16f * xd;
                float x2 = pixelFraction * 16f * (xd + 1);
                float z1 = pixelFraction * 16f * zd;
                float z2 = pixelFraction * 16f * (zd + 1);

                renderTexturedVertex(vertexBuffer, lastPose, Direction.UP, x1, x2, fluidYEnd, fluidYEnd, z1, z2, color, sprite, combinedLightIn, combinedOverlayIn);

                if (fluidYStart != fluidYEnd && xd == xRange[0] || xd == xRange[xRange.length - 1] || zd == zRange[0] || zd == zRange[zRange.length - 1]) {
                    int yOffset = (int) Math.floor(fluidYStart);
                    for (int y = yOffset; y < Math.ceil(fluidYEnd - fluidYStart) + yOffset; y++) {
                        float actualYStart = fluidYStart + y - yOffset;
                        float actualYEnd = fluidYEnd;
                        if (fluidYEnd - actualYStart >= 1) {
                            actualYEnd = actualYStart + 1;
                        }
                        renderTexturedVertex(vertexBuffer, lastPose, Direction.EAST, x1 + shrinkage, x2 - shrinkage, actualYStart, actualYEnd, z1 + shrinkage, z2 - shrinkage, color, sprite, combinedLightIn, combinedOverlayIn);
                        renderTexturedVertex(vertexBuffer, lastPose, Direction.NORTH, x1 + shrinkage, x2 - shrinkage, actualYStart, actualYEnd, z1 + shrinkage, z2 - shrinkage, color, sprite, combinedLightIn, combinedOverlayIn);
                        renderTexturedVertex(vertexBuffer, lastPose, Direction.SOUTH, x1 + shrinkage, x2 - shrinkage, actualYStart, actualYEnd, z1 + shrinkage, z2 - shrinkage, color, sprite, combinedLightIn, combinedOverlayIn);
                        renderTexturedVertex(vertexBuffer, lastPose, Direction.WEST, x1 + shrinkage, x2 - shrinkage, actualYStart, actualYEnd, z1 + shrinkage, z2 - shrinkage, color, sprite, combinedLightIn, combinedOverlayIn);
                    }
                }
            }
        }
    }

    public static void renderCenteredFluidColumn(Matrix4f lastPose, VertexConsumer vertexBuffer, float width, float y1, float y2, FluidStack fluidStack, int combinedLightIn, int combinedOverlayIn, float opacity) {
        float[] color = fluidColor(fluidStack, opacity);
        TextureAtlasSprite sprite = flowingSprite(fluidStack);

        float offset = ((16f - width) / 2);
        float x1 = pixelFraction * offset;
        float x2 = pixelFraction * (16f - offset);
        float z1 = pixelFraction * offset;
        float z2 = pixelFraction * (16f - offset);

        renderTexturedVertex(vertexBuffer, lastPose, Direction.EAST, x1, x2, y1, y2, z1, z2, color, sprite, combinedLightIn, combinedOverlayIn);
        renderTexturedVertex(vertexBuffer, lastPose, Direction.NORTH, x1, x2, y1, y2, z1, z2, color, sprite, combinedLightIn, combinedOverlayIn);
        renderTexturedVertex(vertexBuffer, lastPose, Direction.SOUTH, x1, x2, y1, y2, z1, z2, color, sprite, combinedLightIn, combinedOverlayIn);
        renderTexturedVertex(vertexBuffer, lastPose, Direction.WEST, x1, x2, y1, y2, z1, z2, color, sprite, combinedLightIn, combinedOverlayIn);
    }

    public static void renderTexturedSide(Matrix4f lastPose, VertexConsumer vertexBuffer, Direction direction, TextureAtlasSprite sprite, float width, float y1, float y2, int combinedLightIn, int combinedOverlayIn) {
        float xOffset = (direction.equals(Direction.NORTH) || direction.equals(Direction.SOUTH)) ? ((16f - width) / 2) : -0.001f;
        float zOffset = (direction.equals(Direction.EAST) || direction.equals(Direction.WEST)) ? ((16f - width) / 2) : -0.001f;
        float x1 = pixelFraction * xOffset;
        float x2 = pixelFraction * (16f - xOffset);
        float z1 = pixelFraction * zOffset;
        float z2 = pixelFraction * (16f - zOffset);

        renderTexturedVertex(vertexBuffer, lastPose, direction, x1, x2, y1, y2, z1, z2, new float[]{1.0f, 1.0f, 1.0f, 1.0f}, sprite, combinedLightIn, combinedOverlayIn);
    }

    public static void renderTexturedVertex(VertexConsumer vertexBuffer, Matrix4f lastPose, Direction dir, float x1, float x2, float y1, float y2, float z1, float z2, float[] color, TextureAtlasSprite sprite, int combinedLightIn, int combinedOverlayIn) {
        float xd = (Math.max(x2, x1) - Math.min(x2, x1)) / 16f;
        float zd = (Math.max(z2, z1) - Math.min(z2, z1)) / 16f;
        float yd = (Math.max(y2, y1) - Math.min(y2, y1)) / 16f;
        switch (dir) {
            case NORTH:
                vertexBuffer.addVertex(lastPose, x1, y1, z1).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(0f), sprite.getV(0f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x1, y2, z1).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(0f), sprite.getV(yd * 16f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x2, y2, z1).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(xd * 16f), sprite.getV(yd * 16f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x2, y1, z1).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(xd * 16f), sprite.getV(0f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                break;
            case SOUTH:
                vertexBuffer.addVertex(lastPose, x2, y1, z2).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(0f), sprite.getV(0f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x2, y2, z2).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(0f), sprite.getV(yd * 16f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x1, y2, z2).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(xd * 16f), sprite.getV(yd * 16f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x1, y1, z2).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(xd * 16f), sprite.getV(0f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                break;
            case WEST:
                vertexBuffer.addVertex(lastPose, x1, y1, z2).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(0f), sprite.getV(0f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x1, y2, z2).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(0f), sprite.getV(yd * 16f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x1, y2, z1).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(zd * 16f), sprite.getV(yd * 16f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x1, y1, z1).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(zd * 16f), sprite.getV(0f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                break;
            case EAST:
                vertexBuffer.addVertex(lastPose, x2, y1, z1).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(0f), sprite.getV(0f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x2, y2, z1).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(0f), sprite.getV(yd * 16f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x2, y2, z2).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(zd * 16f), sprite.getV(yd * 16f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x2, y1, z2).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU(zd * 16f), sprite.getV(0f)).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                break;
            default:
                vertexBuffer.addVertex(lastPose, x1, y1, z1).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU0(), sprite.getV1()).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x1, y1, z2).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU0(), sprite.getV0()).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x2, y2, z2).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU1(), sprite.getV0()).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
                vertexBuffer.addVertex(lastPose, x2, y2, z1).setColor(color[0], color[1], color[2], color[3]).setUv(sprite.getU1(), sprite.getV1()).setOverlay(combinedOverlayIn).setLight(combinedLightIn).setNormal(0, 1, 0);
        }
    }
}
