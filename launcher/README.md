# Standalone launcher module

The standalone launcher is planned as a separate Java 21 application.

This first milestone deliberately does not provide fake sign-in or Play buttons. The launcher will be implemented with:

- Microsoft OAuth sign-in through an authorised application registration.
- Official Minecraft version metadata and asset/library resolution.
- Fabric Loader installation and launch.
- Separate game directory and RAM settings.
- Safe session/token handling; never collect or store Microsoft passwords.

Until that work is complete, install RE Client Full as a Fabric mod in an existing Minecraft installation.
