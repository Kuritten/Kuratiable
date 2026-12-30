package dev.throng.core;

/**
 * Turns a noisy load ratio (1.0 = exactly at budget) into a level from 0 to 3.
 * Moves one step at a time and waits between steps so it does not flap.
 */
public final class LoadController {
    private final double[] enter;
    private final int holdSamples;
    private final double smoothing;
    private double average = 0;
    private int level = 0;
    private int sinceChange = 0;

    public LoadController(double[] enter, int holdSamples, double smoothing) {
        this.enter = enter.clone();
        this.holdSamples = holdSamples;
        this.smoothing = smoothing;
    }

    public void sample(double ratio) {
        average += (ratio - average) * smoothing;
        if (++sinceChange < holdSamples) return;
        if (level < enter.length && average > enter[level]) {
            level++;
            sinceChange = 0;
        } else if (level > 0 && average < enter[level - 1] * 0.8) {
            level--;
            sinceChange = 0;
        }
    }

    public int level() { return level; }

    public double average() { return average; }

    public void reset() {
        average = 0;
        level = 0;
        sinceChange = 0;
    }
}
