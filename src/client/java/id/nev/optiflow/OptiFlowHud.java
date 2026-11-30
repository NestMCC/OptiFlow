package id.nev.optiflow;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

/**
 * Lightweight, read-only diagnostics overlay.
 */
final class OptiFlowHud {
    private static final Identifier HUD_ID =
            Identifier.fromNamespaceAndPath(OptiFlowClient.MOD_ID, "diagnostics");

    private static boolean enabled = true;

    private OptiFlowHud() {
    }

    static void register(ClientDiagnostics diagnostics) {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                HUD_ID,
                (graphics, deltaTracker) -> render(graphics, diagnostics)
        );
    }

    static void toggle() {
        enabled = !enabled;
        OptiFlowClient.LOGGER.info("Diagnostics HUD {}", enabled ? "enabled" : "disabled");
    }

    private static void render(GuiGraphics graphics, ClientDiagnostics diagnostics) {
        if (!enabled) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) {
            return;
        }

        int x = 6;
        int y = 6;
        int lineHeight = 10;
        int panelWidth = 174;
        int panelHeight = 77;

        graphics.fill(x - 3, y - 3, x + panelWidth, y + panelHeight, 0x90000000);
        graphics.drawString(client.font, "OptiFlow Diagnostics", x, y, 0xFFFF6666, true);
        y += lineHeight + 2;

        graphics.drawString(client.font, "FPS: " + client.getFps(), x, y, 0xFFFFFFFF, true);
        y += lineHeight;

        graphics.drawString(client.font,
                String.format(java.util.Locale.ROOT, "Tick avg: %.2f ms", diagnostics.averageTickMs()),
                x, y, 0xFFFFFFFF, true);
        y += lineHeight;

        graphics.drawString(client.font,
                String.format(java.util.Locale.ROOT, "Tick P95: %.2f ms", diagnostics.p95TickMs()),
                x, y, 0xFFFFFFFF, true);
        y += lineHeight;

        graphics.drawString(client.font,
                "Heap: " + formatMb(diagnostics.heapUsedBytes()) + " / "
                        + formatMb(diagnostics.heapMaxBytes()) + " MB",
                x, y, 0xFFFFFFFF, true);
        y += lineHeight;

        graphics.drawString(client.font,
                "Slow: " + diagnostics.slowTicks()
                        + " | Severe: " + diagnostics.severeTicks(),
                x, y, 0xFFFFCC66, true);
        y += lineHeight;

        graphics.drawString(client.font, "F8: Toggle HUD", x, y, 0xFFAAAAAA, true);
    }

    private static String formatMb(long bytes) {
        return bytes <= 0L ? "--" : Long.toString(bytes / (1024L * 1024L));
    }
}
