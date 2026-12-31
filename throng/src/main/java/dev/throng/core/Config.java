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

    /* Experiments: each can be switched with /throng feature <name> on|off */
    public boolean throttleGoals = true;
    public boolean limitPaths = true;
    /** Skip whole ticks of distant idle mobs. The biggest saving and the biggest behaviour change. */
    public boolean skipMobTicks = true;
    public boolean reducePushing = true;
    /** Fewer random block ticks: crops, leaves and the like change more slowly. */
    public boolean reduceRandomTicks = true;
    /** Work out mob-to-player distances on several CPU cores. */
    public boolean multicore = false;
    public boolean cullEntities = true;
    public boolean reduceParticles = true;
    public boolean freezeTextureAnimations = false;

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
