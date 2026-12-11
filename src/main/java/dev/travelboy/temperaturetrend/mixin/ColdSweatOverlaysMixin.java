package dev.travelboy.temperaturetrend.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.momosoftworks.coldsweat.client.gui.Overlays;
import dev.travelboy.temperaturetrend.BodyTrend;
import dev.travelboy.temperaturetrend.TemperatureTrend;
import dev.travelboy.temperaturetrend.TrendConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Swaps the face in the middle of Cold Sweat's body temperature gauge for an arrow.
 *
 * <p>Cold Sweat draws that icon from {@code body_temp_gauge.png} (or {@code body_temp_gauge_hc.png} in high
 * contrast mode): a 10 x 90 strip of nine 10 x 10 tiles, one per heat level, picked by the v offset. It draws
 * it twice per frame, the whole tile and then the next level's tile rising from the bottom as a fill.
 *
 * <p>Our sheet ({@code temperaturetrend:textures/gui/body_trend.png} and its {@code _hc} twin) is 50 x 90: the
 * same nine heat levels as rows, in Cold Sweat's colours, and five symbols as columns (steady, up, fast up,
 * down, fast down, see {@link BodyTrend}). So we only have to change the texture, the u offset and the texture
 * width; position, level, bobbing and the fill animation stay exactly as Cold Sweat computes them.
 *
 * <p>The draw calls live in a lambda whose generated name can change between Cold Sweat versions, so this
 * wraps every {@code blit} in {@code Overlays} and only touches the calls that use the body gauge texture.
 */
@Mixin(value = Overlays.class, remap = false)
public abstract class ColdSweatOverlaysMixin {
    @Unique
    private static final ResourceLocation temperaturetrend$SHEET =
            ResourceLocation.fromNamespaceAndPath(TemperatureTrend.MOD_ID, "textures/gui/body_trend.png");
    @Unique
    private static final ResourceLocation temperaturetrend$SHEET_HC =
            ResourceLocation.fromNamespaceAndPath(TemperatureTrend.MOD_ID, "textures/gui/body_trend_hc.png");

    @WrapOperation(
            method = "*",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"),
            require = 1)
    private static void temperaturetrend$arrowInsteadOfFace(GuiGraphics graphics, ResourceLocation texture,
                                                           int x, int y, float u, float v, int width, int height,
                                                           int textureWidth, int textureHeight, Operation<Void> original) {
        if (TrendConfig.SHOW_ARROW.get() && BodyTrend.hasData() && textureWidth == 10 && textureHeight == 90) {
            ResourceLocation sheet = null;
            if (texture.equals(Overlays.BODY_TEMP_GAUGE)) sheet = temperaturetrend$SHEET;
            else if (texture.equals(Overlays.BODY_TEMP_GAUGE_HC)) sheet = temperaturetrend$SHEET_HC;
            if (sheet != null) {
                original.call(graphics, sheet, x, y, u + BodyTrend.column() * 10f, v, width, height, 50, textureHeight);
                return;
            }
        }
        original.call(graphics, texture, x, y, u, v, width, height, textureWidth, textureHeight);
    }
}
