package dev.throng.core;

/** Saved as config/throng.json. Defaults change nothing until the game is under load. */
public final class Config {
    public boolean enabled = true;
    /** Mobs closer than this to a player always think at the vanilla rate. */
    public double fullAiRadius = 24;
    public double midAiRadius = 64;
    /** Pathfinding searches allowed per server tick at load levels 1, 2 and 3. */
    public int[] pathBudget = {200, 100, 50};
    public int targetFps = 60;
    /** Entity render distance in blocks at load levels 1, 2 and 3. */
    public double[] entityRenderDistance = {96, 64, 40};
    public boolean slowTextureAnimations = true;

    /** Replaces missing or nonsensical values so a bad edit cannot crash the game. */
    public Config sanitize() {
        Config d = new Config();
        if (pathBudget == null || pathBudget.length != 3) pathBudget = d.pathBudget;
        if (entityRenderDistance == null || entityRenderDistance.length != 3) entityRenderDistance = d.entityRenderDistance;
        if (targetFps < 1) targetFps = d.targetFps;
        if (!(fullAiRadius >= 0)) fullAiRadius = d.fullAiRadius;
        if (!(midAiRadius >= fullAiRadius)) midAiRadius = fullAiRadius;
        return this;
    }
}
