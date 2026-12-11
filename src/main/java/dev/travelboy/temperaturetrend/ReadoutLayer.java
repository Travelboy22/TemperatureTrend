package dev.travelboy.temperaturetrend;

import com.momosoftworks.coldsweat.common.capability.handler.EntityTempManager;
import com.momosoftworks.coldsweat.common.capability.temperature.PlayerTempCap;
import com.momosoftworks.coldsweat.config.ConfigSettings;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import org.joml.Vector2i;

/**
 * The body temperature readout: "now -> soon", centred just above Cold Sweat's body temperature gauge.
 *
 * <p>Registered as a GUI layer right above Cold Sweat's own {@code cold_sweat:body_temp} layer. It follows the
 * gauge wherever Cold Sweat puts it: Cold Sweat's body icon offset setting, and the higher spot the icon moves
 * to while the world temperature gauge is visible. Numbers are on Cold Sweat's body scale (0 normal, 100 or
 * -100 hurts) and coloured the way Cold Sweat colours its own body readout.
 *
 * <p>No thermometer is needed: the player feels their own body temperature. Cold Sweat's thermometer rule
 * still applies to its world temperature gauge.
 */
public final class ReadoutLayer {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(TemperatureTrend.MOD_ID, "body_readout");
    private static final ResourceLocation COLD_SWEAT_BODY = ResourceLocation.fromNamespaceAndPath("cold_sweat", "body_temp");

    // Cold Sweat's body readout colours: text and outline for hot, cold and neutral.
    private static final int HOT = 0xFF8A3D, HOT_BG = 0x520A04;
    private static final int COLD = 0x4098FC, COLD_BG = 0x112153;
    private static final int NEUTRAL = 0xAFAFAF, NEUTRAL_BG = 0x000000;

    private ReadoutLayer() {}

    static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(COLD_SWEAT_BODY, ID, ReadoutLayer::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || mc.gameMode == null) return;
        if (!BodyTrend.hasData()) return;
        // Same rule Cold Sweat uses for its body gauge: only where the player can be hurt.
        if (!mc.gameMode.canHurtPlayer() || !(mc.getCameraEntity() instanceof Player)) return;

        switch (TrendConfig.READOUT_MODE.get()) {
            case NEVER -> { return; }
            case SHIFT -> { if (!Screen.hasShiftDown()) return; }
            case ALWAYS -> { }
        }

        boolean advanced = EntityTempManager.getTemperatureCap(mc.player)
                .map(cap -> cap instanceof PlayerTempCap p && p.showAdvancedWorldTemp())
                .orElse(false);
        Vector2i iconPos = ConfigSettings.BODY_ICON_POS.get();
        int iconOffset = advanced && ConfigSettings.MOVE_BODY_ICON_WHEN_ADVANCED.get() ? 54 : 47;
        int centreX = graphics.guiWidth() / 2 + iconPos.x() + TrendConfig.READOUT_X.get();
        // 13 above the icon's top: clear of the flame or ice frame Cold Sweat draws around the icon,
        // which reaches up to 4 pixels above it while it bobs.
        int y = graphics.guiHeight() - iconOffset + iconPos.y() - 13 + TrendConfig.READOUT_Y.get();

        Font font = mc.font;
        int now = (int) Math.round(BodyTrend.current());
        int soon = (int) Math.round(BodyTrend.heading());
        String nowText = Integer.toString(now);
        String soonText = Integer.toString(soon);
        // "%s -> %s" by default; the separator comes from the lang file so it can be translated.
        String separator = Component.translatable("temperaturetrend.readout.separator").getString();

        int total = font.width(nowText) + font.width(separator) + font.width(soonText);
        int x = centreX - total / 2;
        x = drawOutlined(graphics, font, nowText, x, y, now);
        x = drawOutlined(graphics, font, separator, x, y, 0);
        drawOutlined(graphics, font, soonText, x, y, soon);
    }

    /** Draws text with a one-pixel outline, like Cold Sweat's body readout; returns the x after the text. */
    private static int drawOutlined(GuiGraphics graphics, Font font, String text, int x, int y, int value) {
        int color = value > 0 ? HOT : value < 0 ? COLD : NEUTRAL;
        int outline = value > 0 ? HOT_BG : value < 0 ? COLD_BG : NEUTRAL_BG;
        graphics.drawString(font, text, x + 1, y, outline, false);
        graphics.drawString(font, text, x - 1, y, outline, false);
        graphics.drawString(font, text, x, y + 1, outline, false);
        graphics.drawString(font, text, x, y - 1, outline, false);
        graphics.drawString(font, text, x, y, color, false);
        return x + font.width(text);
    }
}
