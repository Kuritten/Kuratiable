package dev.throng.core;

/**
 * How often a mob re-evaluates its goals. Vanilla does so when (age + id) is even,
 * so every interval here is even, or 1 for "leave vanilla alone".
 */
public final class AiTiers {
    private AiTiers() {}

    public static int interval(Config c, int level, double playerDistanceSq, boolean hasTarget) {
        if (level <= 0 || hasTarget || playerDistanceSq <= c.fullAiRadius * c.fullAiRadius) return 1;
        boolean mid = playerDistanceSq <= c.midAiRadius * c.midAiRadius;
        int base = mid ? 4 : 8;
        return base << (Math.min(level, 3) - 1);
    }

    /** Ticks between full updates of a distant idle mob: 1 means every tick. */
    public static int mobTickInterval(Config c, int level, double playerDistanceSq) {
        if (level <= 0 || playerDistanceSq <= c.fullAiRadius * c.fullAiRadius) return 1;
        return Math.min(level, 3) + 1;
    }

    /** The id term spreads mobs across ticks so they do not all think at once. */
    public static boolean thinks(int age, int id, int interval) {
        return interval <= 1 || age <= 1 || Math.floorMod(age + id, interval) == 0;
    }
}
