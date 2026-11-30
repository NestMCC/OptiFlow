# OptiFlow

OptiFlow is a client-side Fabric mod for Minecraft Java Edition. It combines lightweight performance diagnostics with a configurable visual Auto-Optimize preset.

## Current target

- Minecraft Java 1.21.11
- Fabric Loader 0.20.1 or newer
- Fabric API 0.141.6+1.21.11
- Java 21

## Features

### Auto-Optimize

On client startup, OptiFlow can apply a conservative visual preset:

- Turn clouds off when the current Minecraft options API supports it.
- Turn entity shadows off.
- Save the supported settings to Minecraft's options.
- Update matching entries in `options.txt` without replacing unrelated settings.

The first run creates `config/optiflow.properties`. Edit it to customize the behavior:

```properties
autoOptimize=true
disableClouds=true
disableEntityShadows=true
```

Set `autoOptimize=false` to disable automatic changes. Set either visual option to `false` to leave that setting unchanged. The mod does not change render distance, simulation distance, resolution, JVM arguments, allocated memory, or gameplay rules.

### Diagnostics HUD

The read-only diagnostics HUD displays FPS, average and P95 client tick time, heap usage, and slow/severe tick counts. Press **F8** to toggle it.

The diagnostics are observational: OptiFlow does not force garbage collection or resize the JVM heap.

## Build

Run `gradle build` with Gradle 9.x and Java 25 or newer because the current Fabric Loom snapshot requires Java 25 to run. The mod is still compiled with Java 21 bytecode (`options.release = 21`) for Minecraft 1.21.11 compatibility. GitHub Actions builds the mod and uploads the JAR files as the `OptiFlow-JAR` artifact.

## License

OptiFlow's original source files are provided under the MIT License in this repository. Third-party libraries retain their own licenses.
