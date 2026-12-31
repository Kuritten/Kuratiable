package dev.throng;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.throng.core.Config;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;
import java.util.function.Consumer;

final class ThrongCommand {
    private ThrongCommand() {}

    static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("throng")
                .requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                .then(CommandManager.literal("status").executes(c -> status(c.getSource())))
                .then(CommandManager.literal("on").executes(c -> toggle(c.getSource(), true)))
                .then(CommandManager.literal("off").executes(c -> toggle(c.getSource(), false)))
                .then(featureCommand())
                .then(CommandManager.literal("spawn")
                        .then(CommandManager.argument("count", IntegerArgumentType.integer(1, 10_000))
                                .executes(c -> spawn(c.getSource(), IntegerArgumentType.getInteger(c, "count"))))));
    }

    private static LiteralArgumentBuilder<ServerCommandSource> featureCommand() {
        LiteralArgumentBuilder<ServerCommandSource> root = CommandManager.literal("feature");
        Config c = Throng.config;
        add(root, "goals", on -> c.throttleGoals = on);
        add(root, "paths", on -> c.limitPaths = on);
        add(root, "mobticks", on -> c.skipMobTicks = on);
        add(root, "pushing", on -> c.reducePushing = on);
        add(root, "randomticks", on -> c.reduceRandomTicks = on);
        add(root, "multicore", on -> c.multicore = on);
        add(root, "culling", on -> c.cullEntities = on);
        add(root, "particles", on -> c.reduceParticles = on);
        add(root, "slowanimations", on -> c.slowTextureAnimations = on);
        add(root, "freezeanimations", on -> c.freezeTextureAnimations = on);
        return root;
    }

    private static void add(LiteralArgumentBuilder<ServerCommandSource> root, String name, Consumer<Boolean> setter) {
        LiteralArgumentBuilder<ServerCommandSource> feature = CommandManager.literal(name);
        for (boolean on : new boolean[] {true, false}) {
            String state = on ? "on" : "off";
            feature.then(CommandManager.literal(state).executes(c -> {
                setter.accept(on);
                c.getSource().sendFeedback(() -> Text.literal(name + " " + state + " until restart"), true);
                return 1;
            }));
        }
        root.then(feature);
    }

    private static int status(ServerCommandSource source) {
        String line = String.format(Locale.ROOT,
                "Throng %s | tick %.1f ms | level %d | goal checks skipped %d | path searches deferred %d",
                Throng.config.enabled ? "on" : "off",
                Throng.SERVER_LOAD.average() * 50, Throng.level(),
                Throng.skippedThinks, Throng.PATHS.refused());
        source.sendFeedback(() -> Text.literal(line), false);
        Runtime runtime = Runtime.getRuntime();
        String more = String.format(Locale.ROOT, "mob ticks skipped %d | memory %d MB | multicore %s",
                Throng.skippedMobTicks, (runtime.totalMemory() - runtime.freeMemory()) >> 20,
                Throng.config.multicore
                        ? String.format(Locale.ROOT, "%.2f ms on %d cores", Distances.lastParallelMs, runtime.availableProcessors())
                        : "off");
        source.sendFeedback(() -> Text.literal(more), false);
        return 1;
    }

    private static int toggle(ServerCommandSource source, boolean on) {
        Throng.config.enabled = on;
        source.sendFeedback(() -> Text.literal("Throng " + (on ? "on" : "off") + " until restart"), true);
        return 1;
    }

    /** Stress test: a grid of cows around the caller. Remove with /kill @e[tag=throng_test] */
    private static int spawn(ServerCommandSource source, int count) {
        Vec3d at = source.getPosition();
        int side = (int) Math.ceil(Math.sqrt(count));
        int spawned = 0;
        for (int i = 0; i < count; i++) {
            BlockPos pos = BlockPos.ofFloored(
                    at.x + (i % side - side / 2) * 2, at.y, at.z + (i / side - side / 2) * 2);
            CowEntity cow = EntityType.COW.spawn(source.getWorld(), pos, SpawnReason.COMMAND);
            if (cow != null) {
                ((MobEntity) cow).setPersistent();
                cow.addCommandTag("throng_test");
                spawned++;
            }
        }
        int total = spawned;
        source.sendFeedback(() -> Text.literal("Spawned " + total + " cows"), true);
        return total;
    }
}
