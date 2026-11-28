# Rift changelog

## 1.x (latest)
- Fix: admins can now close/remove countdowns.
- Fix: NeoForge launch (libraryDirectory) – needs test.
- New: beta update channel (admin: "Beta" + "Full release" button; players: Settings → Beta).
- New: all pets are 3D (panda, fox, owl, bunny, penguin, bee, axolotl, wolf, robot).
- New: 3D previews for capes, skins and emotes.
- New: cape PNG upload in the cape editor.
- New in-game widgets: Weather & time of day, Statistics (play time/deaths), Radar (markers/players).
- New in-game key H: send your coordinates to chat.
- Cloud: Mojang token check is cached; in-game cosmetic errors show "Server error".
- New: macbuild (Mac installer .dmg; run on a Mac, needs Node.js).
- Fix: in-game cloud address is now re-read until found ("server not reachable" in the cosmetics tab).
- Cloud address: admin-only field in Settings, "Save for everyone" stores it in the feed (cloud.json) and it survives updates.
- In-game cloud errors show "Can't reach server" again.
- Reimagined Intro is now always included (Fabric/NeoForge) with all required dependencies (FancyMenu, Konkrete, Melody, Drippy Loading Screen, WaterMedia) – downloaded once.
- Fix: Reimagined Intro crash (FancyMenu: path not found) – game working directory is now the profile folder and FancyMenu folders are pre-created.
- New: in-game menu style "Rift" (rounded corners, default) or "Vanilla" (oak frame) – Design tab.
- New: friends – add by Rift code, online status, profile with skin + cosmetics preview (launcher); friends tab in the in-game menu. Worker needs redeploy (worker/deploy.bat).
- New: local servers can be shared with friends (free tunnel, bore.pub) and friends get invitations ("Join" starts the game on the server).
- New: import Modrinth modpacks from a .mrpack file (Profiles page); setup screen resumes at the step you left.
- New: macbuild.bat for Windows – GitHub builds the Mac .dmg for you (Actions → mac; download from the mac-latest release).
- New: Mods tab – provider dropdown (Modrinth / CurseForge; CurseForge needs a free API key set by the admin in Settings), search fixed (stale results no longer overwrite new ones, live search while typing).
- New: a scheduled update less than 24 h away shows a small countdown at the top automatically.
- New: toasts and invitations redesigned (icons, progress bar, bounce in/out).
- Fix: the same update prompted again after installing – update popup is marked as seen when you click Update; if a hot update fails to start, the next launcher start shows the reason (needs the new installer for the loader part).
- New: .mrpack import also in the Mods tab. Mod install: required dependencies listed only by version ID are installed too.
- New: Mods tab drag & drop. Drop .jar (Mods tab), .zip (resource packs/shaders/data packs tab) or .mrpack (any tab, creates a new profile) onto the window.

## 2.2.0
- New: "My mods" manager (per-mod Update button, version switcher incl. downgrade, enable/disable switch, remove, filter, Update all).
- New: profile templates (PvP, Survival Plus, Shader, Minimal) for any MC version.
- New: share a profile via a 10-char code or a Minecraft-style chunk image that can be scanned/dropped in (needs updated cloud worker.js).
- New: "Moments" (profile card): press N in game to mark a moment; launcher shows it with the nearest screenshot.
- New in-game widget: CPS (left | right clicks per second; sampled per tick).
- New (admin): admins can start the game during maintenance/mandatory-update lock; "Install locally" button in Admin → Update installs a ZIP only on this PC (not sent to players).
- Fix: Hotwire now loads from Modrinth project 'irenehotwire' (Fabric, 1.21.1-1.21.11 and 26.x).
- New: first start of a Fabric profile asks for Hotwire / Cheat mode (changeable later in Profiles → Edit).
- Change: Cheat mode is OFF by default in game; the pause menu has a Cheat on/off button (applies at next start). Meteor is only installed when it is on.
- Change: pause menu PvP button toggles on/off (restores your previous settings); new Hotwire button opens its menu.
