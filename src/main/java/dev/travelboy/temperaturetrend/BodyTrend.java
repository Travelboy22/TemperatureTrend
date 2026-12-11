package dev.travelboy.temperaturetrend;

import com.momosoftworks.coldsweat.api.util.Temperature;
import com.momosoftworks.coldsweat.common.capability.handler.EntityTempManager;
import com.momosoftworks.coldsweat.common.capability.temperature.ITemperatureCap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Tracks which way the local player's body temperature is moving.
 *
 * <p>Nothing here re-runs Cold Sweat's temperature maths. Cold Sweat sends the player's temperature traits
 * (core, base, world temperature, freezing and burning points) to the client every 5 ticks; every client tick
 * we read the body temperature from Cold Sweat's capability ({@code BODY = CORE + BASE}) into a small ring
 * buffer, and the speed is simply the change across that buffer.
 *
 * <p>From the speed we pick the arrow (steady, up, fast up, down, fast down; see {@link #column()}) and the
 * forecast: the temperature after {@code forecastSeconds} at the current speed, stopped at the value Cold
 * Sweat itself would stop at (150 or -150 while the air is too hot or too cold, or the player's base
 * temperature while they are recovering in comfortable air).
 */
public final class BodyTrend {
    /** Texture columns of the arrow sheet, left to right. */
    public static final int STEADY = 0, UP = 1, UP_FAST = 2, DOWN = 3, DOWN_FAST = 4;

    /** Cold Sweat clamps core and base temperature to this. */
    private static final double LIMIT = 150.0;
    /** A new arrow has to be wanted this many ticks in a row before it shows, so it doesn't flicker. */
    private static final int SWITCH_DELAY = 6;
    private static final int BUFFER = 200; // >= the largest sampleTicks config value

    private static final double[] history = new double[BUFFER];
    private static int samples = 0; // how many valid entries the buffer holds
    private static int head = 0;    // where the next sample goes

    private static boolean hasData = false;
    private static double current = 0;
    private static double heading = 0;
    private static double perSecond = 0;
    private static int column = STEADY;
    private static int wantedColumn = STEADY;
    private static int wantedFor = 0;
    private static LocalPlayer lastPlayer = null;

    private BodyTrend() {}

    public static void onClientTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != lastPlayer) {
            // New world, respawn or dimension change: old samples belong to another player object.
            reset();
            lastPlayer = player;
        }
        if (player == null || !player.isAlive()) {
            hasData = false;
            return;
        }
        ITemperatureCap cap = EntityTempManager.getTemperatureCap(player).orElse(null);
        if (cap == null) {
            hasData = false;
            return;
        }

        double body = cap.getTrait(Temperature.Trait.BODY);
        history[head] = body;
        head = (head + 1) % BUFFER;
        samples = Math.min(samples + 1, BUFFER);
        current = body;
        hasData = true;

        int window = Math.min(TrendConfig.SAMPLE_TICKS.get(), samples - 1);
        if (window < 1) {
            perSecond = 0;
        } else {
            double oldest = history[Math.floorMod(head - 1 - window, BUFFER)];
            perSecond = (body - oldest) / (window / 20.0);
        }

        updateColumn();
        heading = forecast(cap, body);
    }

    private static void updateColumn() {
        double speed = Math.abs(perSecond);
        int wanted;
        if (speed < TrendConfig.STEADY_BELOW.get()) {
            wanted = STEADY;
        } else {
            boolean fast = TrendConfig.TWO_STRENGTHS.get() && speed >= TrendConfig.FAST_FROM.get();
            if (perSecond > 0) wanted = fast ? UP_FAST : UP;
            else wanted = fast ? DOWN_FAST : DOWN;
        }
        if (wanted == column) {
            wantedFor = 0;
            return;
        }
        if (wanted != wantedColumn) {
            wantedColumn = wanted;
            wantedFor = 0;
        }
        if (++wantedFor >= SWITCH_DELAY) {
            column = wanted;
            wantedFor = 0;
        }
    }

    private static double forecast(ITemperatureCap cap, double body) {
        if (column == STEADY) return body;

        double ahead = body + perSecond * TrendConfig.FORECAST_SECONDS.get();
        double world = cap.getTrait(Temperature.Trait.WORLD);
        double freezing = cap.getTrait(Temperature.Trait.FREEZING_POINT);
        double burning = cap.getTrait(Temperature.Trait.BURNING_POINT);
        double base = cap.getTrait(Temperature.Trait.BASE);
        int airSign = world < freezing ? -1 : world > burning ? 1 : 0;
        int moveSign = perSecond > 0 ? 1 : -1;

        double stop;
        if (airSign != 0 && airSign == moveSign) {
            // The air keeps pushing this way until Cold Sweat's limit.
            stop = LIMIT * airSign;
        } else if (Math.signum(base - body) == moveSign) {
            // Recovering: Cold Sweat brings the core back to 0, so the body settles at its base temperature.
            stop = base;
        } else {
            stop = LIMIT * moveSign;
        }
        return moveSign > 0 ? Math.min(ahead, stop) : Math.max(ahead, stop);
    }

    private static void reset() {
        samples = 0;
        head = 0;
        hasData = false;
        perSecond = 0;
        column = STEADY;
        wantedColumn = STEADY;
        wantedFor = 0;
    }

    /** True once Cold Sweat's temperature for the local player has been read at least once. */
    public static boolean hasData() { return hasData; }

    /** Body temperature now, on Cold Sweat's scale. */
    public static double current() { return current; }

    /** Where the body temperature is heading (see the class comment). */
    public static double heading() { return heading; }

    /** Speed in body temperature points per second, positive when warming. */
    public static double perSecond() { return perSecond; }

    /** Which arrow to draw: one of {@link #STEADY}, {@link #UP}, {@link #UP_FAST}, {@link #DOWN}, {@link #DOWN_FAST}. */
    public static int column() { return column; }
}
