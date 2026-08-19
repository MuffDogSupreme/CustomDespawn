package xyz.muffdev.customdespawntimer.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TimeParser {

    /** Sentinel value returned for "never"/"none"/"-1"-style unlimited durations. */
    public static final long UNLIMITED = -1L;

    private static final Pattern DURATION_PATTERN = Pattern.compile("(\\d+)([smht])?");
    private static final Pattern UNLIMITED_PATTERN = Pattern.compile("never|none|infinite|unlimited|-1");

    private static final int TICKS_PER_SECOND = 20;
    private static final int SECONDS_PER_MINUTE = 60;
    private static final int MINUTES_PER_HOUR = 60;

    public static long parseDurationStringToTicks(String durationString) {
        if (durationString == null || durationString.trim().isEmpty()) {
            throw new IllegalArgumentException("Duration string cannot be null or empty.");
        }

        String trimmed = durationString.trim().toLowerCase();

        if (UNLIMITED_PATTERN.matcher(trimmed).matches()) {
            return UNLIMITED;
        }

        Matcher matcher = DURATION_PATTERN.matcher(trimmed);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid duration string format: " + durationString);
        }

        long value = Long.parseLong(matcher.group(1));
        String unit = matcher.group(2);

        if (unit == null || "t".equals(unit)) {
            return value;
        } else if ("s".equals(unit)) {
            return value * TICKS_PER_SECOND;
        } else if ("m".equals(unit)) {
            return value * SECONDS_PER_MINUTE * TICKS_PER_SECOND;
        } else {
            return value * MINUTES_PER_HOUR * SECONDS_PER_MINUTE * TICKS_PER_SECOND;
        }
    }

    public static boolean isUnlimited(long ticks) {
        return ticks < 0;
    }
}