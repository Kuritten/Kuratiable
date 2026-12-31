package dev.throng.core;

import java.util.stream.IntStream;

/** Squared distance from each mob to its nearest player. Workers only touch plain arrays. */
public final class ParallelDistances {
    private ParallelDistances() {}

    /** mobs and players hold x, y, z triples; out needs one slot per mob. */
    public static void compute(double[] mobs, int mobCount, double[] players, double[] out) {
        IntStream.range(0, mobCount).parallel().forEach(i -> {
            double best = Double.MAX_VALUE;
            for (int p = 0; p < players.length; p += 3) {
                double x = mobs[i * 3] - players[p];
                double y = mobs[i * 3 + 1] - players[p + 1];
                double z = mobs[i * 3 + 2] - players[p + 2];
                best = Math.min(best, x * x + y * y + z * z);
            }
            out[i] = best;
        });
    }
}
