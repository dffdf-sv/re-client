# RE Client — Agent Instructions

## Project identity
- Project: RE Client
- Target game: Minecraft Java 1.21.11
- Runtime: Java 21
- Loader: Fabric
- Primary platform: Windows 10/11
- Keep branding, names, artwork and UI original. Do not copy Lunar Client assets or code.

## Architecture
- \`core/\` contains Minecraft-independent shared code and shared Fabric client runtime code.
- \`lite/\` is the lightweight Fabric mod.
- \`full/\` is the feature-rich Fabric mod.
- \`launcher/\` is reserved for the standalone launcher.
- Lite and Full must use the shared source from \`core/\`; avoid maintaining duplicate implementations.
- Keep edition-specific functionality behind an explicit edition value.

## Development rules
- Preserve Minecraft 1.21.11 compatibility unless a version change is explicitly requested.
- Use the version properties in \`gradle.properties\`; do not hard-code dependency versions in module build files.
- Use Java 21 language features only.
- Client code must remain client-only and must not be loaded by a dedicated server.
- Do not add cheats, exploit modules, anti-cheat bypasses, or server-side modifications.
- Do not distribute Minecraft game assets, libraries, or proprietary game files.
- Microsoft authentication for the future launcher must use an authorised OAuth flow and must never store passwords.
- Do not add UI controls that do nothing. Mark unfinished future work clearly in documentation instead.
- Keep configuration in the user's config directory and handle missing/corrupt config files safely.
- Keep both editions buildable after each change.

## Required checks
- Run \`gradle build\` (or the Gradle wrapper once generated) before claiming a build passes.
- For Fabric changes, build both \`:lite:build\` and \`:full:build\`.
- Fix compiler errors rather than hiding them.
- When Minecraft/Fabric APIs change, verify method signatures against the target version's documentation.
- Update README and changelog when user-visible functionality changes.
- Never claim a feature was tested unless the relevant test or build was actually run.
