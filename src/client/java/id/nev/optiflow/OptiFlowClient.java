package id.nev.optiflow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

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

    @Override
    public void onInitializeClient() {
        ClientDiagnostics diagnostics = new ClientDiagnostics();
        ClientTickEvents.START_CLIENT_TICK.register(diagnostics::onTickStart);
        ClientTickEvents.END_CLIENT_TICK.register(diagnostics::onTickEnd);
        OptiFlowHud.register(diagnostics);
        LOGGER.info("OptiFlow initialized. Diagnostics HUD is enabled.");
    }
}
