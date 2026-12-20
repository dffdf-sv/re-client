# RE Client

An original Fabric-based Minecraft client project with two editions:

- **RE Client Lite** — a small Fabric mod for an existing Fabric installation.
- **RE Client Full** — a larger Fabric client mod with the same shared core and additional HUD modules.
- **Standalone launcher** — a separate module planned for Microsoft sign-in, isolated game files and launching. It is not implemented in this first milestone.

The initial target is **Minecraft Java 1.21.11**, **Java 21**, **Fabric Loader**, and **Fabric API**.

## Current implementation

This first foundation milestone includes:

- A shared configuration and module catalogue.
- A Right Shift key binding in both editions.
- An in-game dark client menu.
- Click-to-toggle HUD modules with settings saved to \`config/re-client.properties\`.
- Lite HUD modules: FPS, coordinates and direction.
- Full HUD modules: FPS, coordinates, direction, biome, clock and ping.
- A GitHub Actions build workflow.

The menu and HUD are the first client features, not a claim that the full launcher or every planned client feature is complete.

## Build

Install a Java 21 JDK and Gradle 9.9, then run:

\`\`\`powershell
gradle build
\`\`\`

Build a single edition:

\`\`\`powershell
gradle :lite:build
gradle :full:build
\`\`\`

Run a development client:

\`\`\`powershell
gradle :lite:runClient
gradle :full:runClient
\`\`\`

The remapped Fabric jars are written to:

- \`lite/build/libs/\`
- \`full/build/libs/\`

## Install

1. Install Minecraft Java 1.21.11.
2. Install Fabric Loader for Minecraft 1.21.11.
3. Install the matching Fabric API release.
4. Put **one** RE Client edition jar in the Fabric \`mods\` folder.
5. Start the Fabric profile and press **Right Shift** in-game.

Do not put Lite and Full in the same mods folder at the same time: they deliberately share the same key binding and configuration.

## Configuration

The client creates \`config/re-client.properties\` in the active game directory. Module toggles are saved automatically. The accent colour and HUD position can be edited there.

## Roadmap

- [x] Initial Gradle multi-project structure.
- [x] Shared config and module catalogue.
- [x] Right Shift menu and initial HUD modules.
- [ ] Search, category navigation polish and module settings.
- [ ] Drag-and-drop HUD editor and saved layouts.
- [ ] Full edition visual and performance modules.
- [ ] Standalone launcher UI.
- [ ] Microsoft account authentication and official game-file installation.
- [ ] Launcher-based version/loader management and launch process.
- [ ] Release packaging and installer.

## Legal

RE Client is an independent project and is not affiliated with Mojang Studios, Microsoft, or Lunar Client. Minecraft must be obtained through an authorised Minecraft account and launcher. This project does not bundle Minecraft game files.
