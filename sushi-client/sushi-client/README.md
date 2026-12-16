# Sushi Client (Fabric, Minecraft 1.21.1)

Main-menu-only mod: custom Sushi Client loading screen, redesigned title logo, animated buttons, sounds.
Nothing in-game is changed. Works alongside Essential (Fabric) and Mod Menu.

## Install
1. Install Fabric Loader 0.16+ for 1.21.1, plus Fabric API.
2. Drop `sushi-client-1.0.0.jar` in `.minecraft/mods` (Essential can stay in there too).

## Build the jar
Option A - GitHub (no setup): create a repo, push this folder, open Actions -> latest run -> download the `sushi-client` artifact.
Option B - locally: install JDK 21 and Gradle 8.12+, then run `gradle build`. Jar is in `build/libs/`.

## Tweaking
- Colours / easing:  `ui/SushiTheme.java`
- Button look + animation: `ui/SushiButtons.java`
- Logo + wordmark: `ui/SushiLogo.java`
- Loading screen: `ui/SushiLoading.java`
- Sounds: `ui/SushiState.java` (vanilla sound events, no audio files needed)

## How Essential compatibility works
The TitleScreen class is never replaced and its widget list is never edited. Vanilla buttons are only restyled at
render time while the title screen is open; Essential's sidebar, skin preview and buttons are left alone.
All mixins use `require = 0`, so if a future update changes a target the mod falls back to vanilla instead of crashing.
