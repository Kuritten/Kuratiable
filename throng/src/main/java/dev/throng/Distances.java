package dev.throng;

import dev.throng.core.ParallelDistances;
import it.unimi.dsi.fastutil.ints.Int2DoubleOpenHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.ArrayList;
import java.util.List;

/** Distance from a mob to the nearest non-spectator player. Server thread only. */
public final class Distances {
    private static final Int2DoubleOpenHashMap CACHE = new Int2DoubleOpenHashMap();
    private static final List<MobEntity> MOBS = new ArrayList<>();
    private static double[] positions = new double[0];
    private static double[] results = new double[0];
    private static ServerWorld cachedWorld;
    public static double lastParallelMs;

    private Distances() {}

    static void clear() {
        CACHE.clear();
        MOBS.clear();
        cachedWorld = null;
        lastParallelMs = 0;
    }

    static void prepare(ServerWorld world) {
        clear();
        if (!Throng.config.multicore || Throng.level() == 0) return;
        long start = System.nanoTime();
        for (Entity entity : world.iterateEntities()) {
            if (entity instanceof MobEntity mob) MOBS.add(mob);
        }
        List<double[]> players = new ArrayList<>();
        for (PlayerEntity player : world.getPlayers()) {
            if (!player.isSpectator()) players.add(new double[] {player.getX(), player.getY(), player.getZ()});
        }
        double[] flat = new double[players.size() * 3];
        for (int i = 0; i < players.size(); i++) System.arraycopy(players.get(i), 0, flat, i * 3, 3);
        int count = MOBS.size();
        if (results.length < count) {
            results = new double[count * 2];
            positions = new double[count * 6];
        }
        for (int i = 0; i < count; i++) {
            MobEntity mob = MOBS.get(i);
            positions[i * 3] = mob.getX();
            positions[i * 3 + 1] = mob.getY();
            positions[i * 3 + 2] = mob.getZ();
        }
        ParallelDistances.compute(positions, count, flat, results);
        for (int i = 0; i < count; i++) CACHE.put(MOBS.get(i).getId(), results[i]);
        MOBS.clear();
        cachedWorld = world;
        lastParallelMs = (System.nanoTime() - start) / 1_000_000.0;
    }

    public static double sqToPlayer(MobEntity mob) {
        if (mob.getEntityWorld() == cachedWorld) {
            double cached = CACHE.getOrDefault(mob.getId(), -1.0);
            if (cached >= 0) return cached;
        }
        PlayerEntity player = mob.getEntityWorld().getClosestPlayer(mob, -1);
        return player == null ? Double.MAX_VALUE : mob.squaredDistanceTo(player);
    }
}
