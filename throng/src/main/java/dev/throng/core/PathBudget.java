package dev.throng.core;

/** Caps pathfinding searches per tick. Priority mobs are never refused. */
public final class PathBudget {
    private int used;
    private int limit = Integer.MAX_VALUE;
    private long refused;

    public void newTick(int newLimit) {
        used = 0;
        limit = newLimit;
    }

    public boolean tryAcquire(boolean priority) {
        if (!priority && used >= limit) {
            refused++;
            return false;
        }
        used++;
        return true;
    }

    public long refused() { return refused; }
}
