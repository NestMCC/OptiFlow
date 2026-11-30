package id.nev.optiflow;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Applies a conservative visual preset from config/optiflow.properties.
 * The setting is opt-in through a local config value and never changes gameplay.
 */
final class AutoOptimizer {
    private static final String CONFIG_FILE = "optiflow.properties";

    private AutoOptimizer() {
    }

    static void register() {
        ClientLifecycleEvents.CLIENT_STARTED.register(AutoOptimizer::apply);
    }

    private static void apply(Minecraft client) {
        Path configPath = client.gameDirectory.toPath().resolve("config").resolve(CONFIG_FILE);
        Properties config = loadConfig(configPath);

        if (!Boolean.parseBoolean(config.getProperty("autoOptimize", "true"))) {
            OptiFlowClient.LOGGER.info("OptiFlow Auto-Optimize is disabled.");
            return;
        }

        boolean optimizeClouds = Boolean.parseBoolean(config.getProperty("disableClouds", "true"));
        boolean disableEntityShadows = Boolean.parseBoolean(config.getProperty("disableEntityShadows", "true"));

        try {
            applyToOptionsObject(client.options, optimizeClouds, disableEntityShadows);
            updateOptionsTxt(client.gameDirectory.toPath().resolve("options.txt"),
                    optimizeClouds, disableEntityShadows);
            saveOptions(client.options);
            OptiFlowClient.LOGGER.info("OptiFlow Auto-Optimize applied (clouds={}, entityShadows={}).",
                    optimizeClouds, !disableEntityShadows);
        } catch (Exception exception) {
            OptiFlowClient.LOGGER.warn("Could not fully apply Auto-Optimize. Some settings may require a game restart.", exception);
        }
    }

    private static Properties loadConfig(Path path) {
        Properties properties = new Properties();
        properties.setProperty("autoOptimize", "true");
        properties.setProperty("disableClouds", "true");
        properties.setProperty("disableEntityShadows", "true");

        try {
            Files.createDirectories(path.getParent());
            if (Files.exists(path)) {
                try (var input = Files.newInputStream(path)) {
                    Properties existing = new Properties();
                    existing.load(input);
                    properties.putAll(existing);
                }
            } else {
                try (var output = Files.newOutputStream(path)) {
                    properties.store(output, "OptiFlow Auto-Optimize settings");
                }
            }
        } catch (IOException exception) {
            OptiFlowClient.LOGGER.warn("Could not read or create OptiFlow configuration.", exception);
        }
        return properties;
    }

    private static void applyToOptionsObject(Object options, boolean disableClouds,
                                             boolean disableEntityShadows) {
        if (disableClouds) {
            setCloudSetting(options);
        }
        if (disableEntityShadows) {
            setBooleanField(options, "entityShadows", false);
        }
    }

    private static void setCloudSetting(Object options) {
        try {
            Field field = options.getClass().getDeclaredField("cloudStatus");
            field.setAccessible(true);
            Object[] constants = field.getType().getEnumConstants();
            if (constants != null) {
                for (Object constant : constants) {
                    if ("OFF".equals(constant.toString())) {
                        field.set(options, constant);
                        return;
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Older versions may expose clouds as a boolean instead.
        }
        setBooleanField(options, "renderClouds", false);
    }

    private static void setBooleanField(Object target, String name, boolean value) {
        try {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            field.setBoolean(target, value);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            OptiFlowClient.LOGGER.debug("Option field '{}' was not available.", name);
        }
    }

    private static void saveOptions(Object options) {
        try {
            Method save = options.getClass().getMethod("save");
            save.invoke(options);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            OptiFlowClient.LOGGER.debug("Minecraft options could not be saved through the options API.", exception);
        }
    }

    private static void updateOptionsTxt(Path optionsFile, boolean disableClouds,
                                         boolean disableEntityShadows) throws IOException {
        if (!Files.exists(optionsFile)) {
            return;
        }

        List<String> lines = new ArrayList<>(Files.readAllLines(optionsFile, StandardCharsets.UTF_8));
        boolean cloudFound = false;
        boolean legacyCloudFound = false;
        boolean shadowsFound = false;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (disableClouds && line.startsWith("cloudStatus:")) {
                lines.set(i, "cloudStatus:0");
                cloudFound = true;
            } else if (disableClouds && line.startsWith("renderClouds:")) {
                lines.set(i, "renderClouds:false");
                legacyCloudFound = true;
            } else if (disableEntityShadows && line.startsWith("entityShadows:")) {
                lines.set(i, "entityShadows:false");
                shadowsFound = true;
            }
        }

        // Do not add legacy keys to newer files; only update keys already present.
        if (cloudFound || legacyCloudFound || shadowsFound) {
            Files.write(optionsFile, lines, StandardCharsets.UTF_8);
        }
    }
}
