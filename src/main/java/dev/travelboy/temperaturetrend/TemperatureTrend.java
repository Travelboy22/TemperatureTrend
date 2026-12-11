package dev.travelboy.temperaturetrend;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Entry point of Temperature Trend, a client-only add-on for Cold Sweat.
 *
 * <p>The mod has three parts:
 * <ul>
 *   <li>{@link BodyTrend} samples Cold Sweat's own synced body temperature every client tick and works out
 *       which way it is moving, how fast, and where it will be soon.</li>
 *   <li>{@link dev.travelboy.temperaturetrend.mixin.ColdSweatOverlaysMixin} swaps the face in the middle of Cold
 *       Sweat's body temperature gauge for an arrow tile from our own texture, keeping Cold Sweat's colours,
 *       position, bobbing and fill animation.</li>
 *   <li>{@link ReadoutLayer} draws "now -> soon" above the gauge while Shift is held.</li>
 * </ul>
 * Only loaded on the client ({@code dist = Dist.CLIENT}); servers never need it.
 */
@Mod(value = TemperatureTrend.MOD_ID, dist = Dist.CLIENT)
public final class TemperatureTrend {
    public static final String MOD_ID = "temperaturetrend";

    public TemperatureTrend(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, TrendConfig.SPEC);
        // NeoForge's generic config screen, reachable from the Mods list.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(ReadoutLayer::register);
        NeoForge.EVENT_BUS.addListener(BodyTrend::onClientTick);
    }
}
