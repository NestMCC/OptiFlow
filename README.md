# OptiFlow

OptiFlow is an experimental, client-side diagnostics mod for Minecraft Java Edition.

## Current target

- Minecraft Java 1.21.11
- Fabric Loader 0.20.1 or newer
- Fabric API 0.141.6+1.21.11
- Java 21

## Current development scope

The initial development build passively samples client tick duration and JVM heap / garbage-collector statistics. It does not force garbage collection, resize the heap, change Android memory settings, or promise an FPS increase.

The HUD and user-facing configuration are planned for later versions. Treat this as an early development build, not a finished performance optimizer.

## Build

Run `gradle build` with Gradle 9.x and Java 21. The GitHub Actions workflow builds the project and uploads the resulting JAR files as an artifact.

## License

OptiFlow's original source files are provided under the MIT License in this repository. Third-party libraries retain their own licenses.
