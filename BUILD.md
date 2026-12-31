# Build Instructions

## Prerequisites

- **JDK 25** (Eclipse Temurin, Oracle, or Microsoft OpenJDK 25)
- **Internet access** (to download Gradle 9.9.4, Fabric Loom 1.20.2, Minecraft 26.4, Fabric Loader 0.20.1, and Fabric API 0.169.4+26.4)
- **Gradle 9.9.4+** installed locally (only needed once if generating the Gradle wrapper JAR)

## Steps

1. Generate the Gradle wrapper binary (this archive omits `gradle-wrapper.jar` since it was packaged offline):

   ```bash
   gradle wrapper --gradle-version 9.9.4
   ```

2. Build the client-side mod JAR:

   ```bash
   ./gradlew clean build
   ```

   On Windows:

   ```powershell
   .\gradlew.bat clean build
   ```

3. Locate the compiled JAR at:

   ```text
   build/libs/cherishedworlds-fabric-19.0.0+26.4.jar
   ```

4. Optional: launch the Minecraft 26.4 development client to test in-game:

   ```bash
   ./gradlew runClient
   ```

## Installation

1. Install **Fabric Loader 0.20.1** (or newer compatible with 26.4) for Minecraft 26.4.
2. Place **Fabric API 0.169.4+26.4** and `cherishedworlds-fabric-19.0.0+26.4.jar` into your `.minecraft/mods` folder.
3. Launch Minecraft 26.4 with Java 25.

## Quick Troubleshooting

- **Mixin target mismatch on `extractContent` or `mouseClicked`**: Minecraft 26.4 refactored `GuiGraphicsExtractor` to carry `mouseX()`, `mouseY()`, and `partialTicks()` directly on the extractor. Verify the exact parameter list of `WorldSelectionList.WorldListEntry#extractContent` and `ServerSelectionList.OnlineServerEntry#extractContent` in the decompiled 26.4 sources (`./gradlew genSources`) if Gradle reports a signature mismatch.
- **`MixinServerSelectionList` field name**: If `onlineServers` or `refreshEntries` differs in 26.4's `ServerSelectionList`, adjust the `@Shadow` / `@Inject` target to match the unobfuscated Mojang class inspected via `./gradlew genSources`.
