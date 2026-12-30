package dev.throng;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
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

final class ThrongCommand {
    private ThrongCommand() {}

    static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("throng")
                .requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                .then(CommandManager.literal("status").executes(c -> status(c.getSource())))
                .then(CommandManager.literal("on").executes(c -> toggle(c.getSource(), true)))
                .then(CommandManager.literal("off").executes(c -> toggle(c.getSource(), false)))
                .then(CommandManager.literal("spawn")
                        .then(CommandManager.argument("count", IntegerArgumentType.integer(1, 10_000))
                                .executes(c -> spawn(c.getSource(), IntegerArgumentType.getInteger(c, "count"))))));
    }

    private static int status(ServerCommandSource source) {
        String line = String.format(Locale.ROOT,
                "Throng %s | tick %.1f ms | level %d | goal checks skipped %d | path searches deferred %d",
                Throng.config.enabled ? "on" : "off",
                Throng.SERVER_LOAD.average() * 50, Throng.level(),
                Throng.skippedThinks, Throng.PATHS.refused());
        source.sendFeedback(() -> Text.literal(line), false);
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
