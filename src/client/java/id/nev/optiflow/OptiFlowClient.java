package id.nev.optiflow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * OptiFlow client entry point.
 *
 * This build is observational: it displays performance information and does
 * not alter Minecraft or JVM settings.
 */
public final class OptiFlowClient implements ClientModInitializer {
    public static final String MOD_ID = "optiflow";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private boolean f8WasDown;

    @Override
    public void onInitializeClient() {
        AutoOptimizer.register();
        ClientDiagnostics diagnostics = new ClientDiagnostics();
        ClientTickEvents.START_CLIENT_TICK.register(diagnostics::onTickStart);
        ClientTickEvents.END_CLIENT_TICK.register(diagnostics::onTickEnd);
        OptiFlowHud.register(diagnostics);
        ClientTickEvents.END_CLIENT_TICK.register(client -> handleHudToggle(client));
        LOGGER.info("OptiFlow initialized. Press F8 to toggle the diagnostics HUD.");
    }

    private boolean isF8Down(net.minecraft.client.Minecraft client) {
        try {
            java.lang.reflect.Field windowHandle = client.getWindow().getClass().getDeclaredField("window");
            windowHandle.setAccessible(true);
            long handle = windowHandle.getLong(client.getWindow());
            return GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_F8) == GLFW.GLFW_PRESS;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            LOGGER.debug("Could not read the GLFW window handle for the F8 HUD toggle.", exception);
            return false;
        }
    }

    private void handleHudToggle(net.minecraft.client.Minecraft client) {
        if (client.getWindow() == null) {
            return;
        }

        boolean f8Down = isF8Down(client);

        if (f8Down && !f8WasDown) {
            OptiFlowHud.toggle();
        }
        f8WasDown = f8Down;
    }
}
