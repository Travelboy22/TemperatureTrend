package dev.travelboy.temperaturetrend;

import com.momosoftworks.coldsweat.api.util.Temperature;
import com.momosoftworks.coldsweat.config.ConfigSettings;

import java.util.Locale;

/**
 * Turns Cold Sweat's body temperature score into a human body temperature in degrees.
 *
 * <p>Cold Sweat's body score has no unit: 0 is normal and the player starts taking damage at 100 (too hot) or
 * -100 (too cold). Those points are pinned to where a real body is in danger:
 * <ul>
 *   <li>0 is a normal body, 37.0 C (98.6 F)</li>
 *   <li>100 is the start of heatstroke, 40.0 C (104.0 F)</li>
 *   <li>-100 is the start of hypothermia, 35.0 C (95.0 F)</li>
 * </ul>
 * In between and beyond (up to 150 or -150) it is linear on each side, so 150 is 41.5 C and -150 is 34.0 C.
 * The unit follows Cold Sweat's own Celsius setting, the same one its thermometer uses.
 */
public final class BodyDegrees {
    private static final double NORMAL_C = 37.0;
    /** Degrees C per score point above 0: 100 points is 3 degrees, 37 to 40. */
    private static final double HOT_C_PER_POINT = 3.0 / 100.0;
    /** Degrees C per score point below 0: 100 points is 2 degrees, 37 to 35. */
    private static final double COLD_C_PER_POINT = 2.0 / 100.0;

    private BodyDegrees() {}

    public static double toCelsius(double score) {
        return NORMAL_C + score * (score >= 0 ? HOT_C_PER_POINT : COLD_C_PER_POINT);
    }

    public static boolean celsius() {
        return ConfigSettings.UNITS.get() == Temperature.Units.C;
    }

    /** The number alone, one decimal place, in Cold Sweat's chosen unit. */
    public static String number(double score) {
        double c = toCelsius(score);
        double value = celsius() ? c : c * 9.0 / 5.0 + 32.0;
        return String.format(Locale.ROOT, "%.1f", value);
    }

    /** The unit suffix, such as "°C". */
    public static String unit() {
        return celsius() ? "°C" : "°F";
    }
}
