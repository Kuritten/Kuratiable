package dev.throng;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.throng.core.Config;
import dev.throng.core.LoadController;
import dev.throng.core.PathBudget;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Throng implements ModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("throng");
    public static Config config = new Config();
    /** Load ratio is server tick time divided by the 50 ms budget. */
    public static final LoadController SERVER_LOAD = new LoadController(new double[] {0.8, 1.0, 1.5}, 100, 0.05);
    public static final PathBudget PATHS = new PathBudget();
    public static long skippedThinks;
    public static long skippedMobTicks;
    private static long tickStart;

    @Override
    public void onInitialize() {
        config = loadConfig();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            SERVER_LOAD.reset();
            tickStart = 0;
        });
        ServerTickEvents.START_SERVER_TICK.register(server -> {
            tickStart = System.nanoTime();
            int level = level();
            PATHS.newTick(level == 0 ? Integer.MAX_VALUE : config.pathBudget[level - 1]);
        });
        ServerTickEvents.START_WORLD_TICK.register(Distances::prepare);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> Distances.clear());
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (tickStart != 0) SERVER_LOAD.sample((System.nanoTime() - tickStart) / 50_000_000.0);
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
                ThrongCommand.register(dispatcher));
    }

    public static int level() {
        return config.enabled ? SERVER_LOAD.level() : 0;
    }

    private static Config loadConfig() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("throng.json");
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            if (Files.exists(file)) {
                Config loaded = gson.fromJson(Files.readString(file), Config.class);
                if (loaded != null) return loaded.sanitize();
            } else {
                Files.writeString(file, gson.toJson(new Config()));
            }
        } catch (Exception e) {
            LOG.warn("Could not read {}, using defaults", file, e);
        }
        return new Config();
    }
}
