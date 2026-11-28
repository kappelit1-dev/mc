# Sprite Client (Fabric, Minecraft 1.21.11)

Black & white utility client. Client-side only: works in singleplayer and on any server (Aternos included), nothing to install server-side. Press **Right Shift** in-game for the menu. Hold **C** to zoom.
Toggles are saved to `config/spriteclient.properties`.

## Modules
- HUD: Watermark, Keystrokes, Armor Status
- Info: FPS, Coordinates, Speed, CPS, Compass, Clock
- Player: Auto Sprint, Always Sneak, Fullbright, Zoom, Flight (the server needs allow-flight=true or it will kick you for flying)

## Build
Needs JDK 21 and Gradle 9.2+ (Loom 1.14).

    gradle wrapper --gradle-version 9.2.1   # once
    ./gradlew build                          # jar in build/libs/

Drop the jar + Fabric API into your mods folder (Fabric Loader 0.18.1+).

If Gradle says a dependency version is missing, update the versions in gradle.properties from
https://fabricmc.net/develop (pick 1.21.11).

## Adding a module
1. Add a `Module` in `Modules.java`
2. Check `Modules.YOURS.enabled` in `SpriteClient.tick()` (logic) or `SpriteHud.render()` (overlay)

## No Java/Gradle installed? Build in the cloud
1. Make a free GitHub account and a new repo.
2. Upload everything in this folder (including the hidden `.github` folder) to the repo.
3. Open the repo's Actions tab, wait for "build" to go green, open the run and download the `sprite-client` artifact.
4. Unzip it and put `sprite-client-1.2.0.jar` (not the -sources one) in your mods folder with Fabric API.
