package dev.travelboy.temperaturetrend;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client config, saved as {@code config/temperaturetrend-client.toml}.
 *
 * <p>All numbers here are on Cold Sweat's own body temperature scale (the readout can show degrees instead): 0 is normal, Cold Sweat starts hurting the
 * player at 100 or -100, and the value stops at 150 or -150. Speeds are in those points per second.
 */
public final class TrendConfig {
    public enum ReadoutMode { SHIFT, ALWAYS, NEVER }
    public enum ReadoutUnits { DEGREES, SCORE }

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue SHOW_ARROW;
    public static final ModConfigSpec.BooleanValue TWO_STRENGTHS;
    public static final ModConfigSpec.DoubleValue STEADY_BELOW;
    public static final ModConfigSpec.DoubleValue FAST_FROM;
    public static final ModConfigSpec.IntValue SAMPLE_TICKS;
    public static final ModConfigSpec.EnumValue<ReadoutMode> READOUT_MODE;
    public static final ModConfigSpec.EnumValue<ReadoutUnits> READOUT_UNITS;
    public static final ModConfigSpec.IntValue FORECAST_SECONDS;
    public static final ModConfigSpec.IntValue READOUT_X;
    public static final ModConfigSpec.IntValue READOUT_Y;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.comment("The arrow that replaces the face in the middle of Cold Sweat's body temperature gauge.").push("arrow");
        SHOW_ARROW = b.comment("Show the arrow instead of Cold Sweat's face. Off: Cold Sweat's face is drawn as normal.",
                        "Default: true")
                .define("showArrow", true);
        TWO_STRENGTHS = b.comment("Use a double arrow when the body temperature changes fast, and a single arrow when it changes slowly.",
                        "Off: always a single arrow.",
                        "Default: true")
                .define("twoStrengths", true);
        STEADY_BELOW = b.comment("Below this speed (body temperature points per second) the temperature counts as steady and a flat bar is shown.",
                        "Default: 0.15, range 0.0 to 50.0")
                .defineInRange("steadyBelow", 0.15, 0.0, 50.0);
        FAST_FROM = b.comment("From this speed (body temperature points per second) the double arrow is shown.",
                        "Default: 3.0, range 0.0 to 100.0")
                .defineInRange("fastFrom", 3.0, 0.0, 100.0);
        SAMPLE_TICKS = b.comment("How many ticks of history the speed is measured over. Longer is calmer but reacts later.",
                        "Cold Sweat sends the body temperature to the client every 5 ticks.",
                        "Default: 20, range 5 to 200")
                .defineInRange("sampleTicks", 20, 5, 200);
        b.pop();

        b.comment("The body temperature readout: the temperature now, then where it is heading.").push("readout");
        READOUT_MODE = b.comment("When the readout is shown: SHIFT while a Shift key is held, ALWAYS, or NEVER.",
                        "Default: SHIFT")
                .defineEnum("mode", ReadoutMode.SHIFT);
        READOUT_UNITS = b.comment("DEGREES shows a human body temperature: 37.0 C (98.6 F) is normal, Cold Sweat starts hurting",
                        "at 40.0 C (104 F) hot and 35.0 C (95 F) cold. Celsius or Fahrenheit follows Cold Sweat's own setting.",
                        "SCORE shows Cold Sweat's plain body number instead: 0 normal, 100 or -100 hurts.",
                        "Default: DEGREES")
                .defineEnum("units", ReadoutUnits.DEGREES);
        FORECAST_SECONDS = b.comment("How far ahead the second number looks, in seconds, at the current speed.",
                        "It never goes past where Cold Sweat would stop: 150 or -150, or back to normal once you are comfortable.",
                        "Default: 30, range 1 to 600")
                .defineInRange("forecastSeconds", 30, 1, 600);
        READOUT_X = b.comment("Moves the readout sideways, in GUI pixels (negative is left).",
                        "Default: 0, range -1000 to 1000")
                .defineInRange("offsetX", 0, -1000, 1000);
        READOUT_Y = b.comment("Moves the readout up or down, in GUI pixels (negative is up).",
                        "Default: 0, range -1000 to 1000")
                .defineInRange("offsetY", 0, -1000, 1000);
        b.pop();

        SPEC = b.build();
    }

    private TrendConfig() {}
}
