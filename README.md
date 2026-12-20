# RE Client

An original Fabric-based Minecraft client project with two editions:

- **RE Client Lite** — a lightweight Fabric mod for existing installations.
- **RE Client Full** — an expanded client with more modules and visual options.
- **Standalone launcher** — planned separately; the launcher module is not yet implemented.

Target: **Minecraft Java 1.21.11**, **Java 21**, **Fabric Loader**, and **Fabric API**.

## Current features

### Shared menu
- Press **Right Shift** to open the custom RE Client menu.
- Dark, accent-colour interface with HUD, Visual, Performance and General categories.
- Search modules by name or description.
- Toggle modules directly from the menu.
- Open the HUD editor or client configuration from the top navigation.

### HUD modules
Lite includes FPS, coordinates, direction, keystrokes, armor status, held item information and movement speed.

Full includes all Lite HUD modules plus biome, local clock, server ping, world time and Java memory.

### Full-only client modules
- **Custom Crosshair** — draw a crosshair in the selected accent colour.
- **Zoom** — enable the module, then hold **C** to zoom. The original FOV is restored when released.
- **Toggle Sprint** — automatically sprint while moving forward, provided you are not sneaking or using an item.

### Configuration
The in-game Config page stores settings in the client config file:
- Accent colour presets.
- HUD backgrounds on/off.
- 12-hour or 24-hour clock.
- Decimal or block coordinates.
- Full edition zoom FOV presets.
- Reset all settings.

### HUD editor
Open **Right Shift → HUD Editor**. Drag individual HUD widgets to move them. Choose which widgets are visible in the Modules page. Use Reset layout to restore default positions.

## Build

Install Java 21 and Gradle 9.9.4, then run:

\`\`\`powershell
gradle build
\`\`\`

Build one edition:

\`\`\`powershell
gradle :lite:build
gradle :full:build
\`\`\`

Run a development client:

\`\`\`powershell
gradle :lite:runClient
gradle :full:runClient
\`\`\`

Jars are written to lite/build/libs/ and full/build/libs/. Install one edition jar into the mods folder of a Minecraft 1.21.11 Fabric profile with the matching Fabric API. Do not install Lite and Full together.

## Standalone launcher roadmap

The separate launcher will use Microsoft sign-in through an authorised OAuth application, official Minecraft version metadata, Fabric Loader installation, an isolated game directory and memory settings. It will not bundle proprietary Minecraft files.

## Legal

RE Client is an independent project and is not affiliated with Mojang Studios, Microsoft or Lunar Client. It does not bundle Minecraft game files.
