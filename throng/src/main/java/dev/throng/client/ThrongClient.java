package dev.throng.client;

import dev.throng.Throng;
import dev.throng.core.LoadController;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class ThrongClient implements ClientModInitializer {
    /** Load ratio is target FPS divided by actual FPS. */
    public static final LoadController FRAME_LOAD = new LoadController(new double[] {1.1, 1.4, 2.0}, 5, 0.3);
    private static int ticks;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null) {
                FRAME_LOAD.reset();
            } else if (client.isWindowFocused() && ++ticks % 20 == 0) {
                FRAME_LOAD.sample((double) Throng.config.targetFps / Math.max(1, client.getCurrentFps()));
            }
        });
    }

    public static int level() {
        return Throng.config.enabled ? FRAME_LOAD.level() : 0;
    }
}
