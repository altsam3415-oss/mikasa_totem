# Mikasa Totem (Fabric 26.3 + GeckoLib 5.5.7) - Made by WSam

STATUS: source project. NOT compiled or run in-game by the author's tooling (no network/Minecraft in that sandbox).
Lines marked `VERIFY` use GeckoLib 5 / Minecraft 26.3 names the author could not check. Build, then send the errors back.

## Build (no local setup): GitHub
1. Create a GitHub repo, upload this folder's contents.  2. Actions tab -> `build` -> run.  3. Download artifact `mikasa-totem-jar`.

## Build locally
Java 25 + Gradle (current): `gradle build` -> `build/libs/mikasa-totem-1.0.0.jar`

## Install
Minecraft 26.3, Fabric Loader 0.19.5+, Fabric API 0.167.0+26.3, GeckoLib 5.5.7 (Fabric 26.3), Java 25.
Put the jar + Fabric API + GeckoLib in `mods/`. Every vanilla Totem of Undying you carry is automatically converted into her (set REPLACE_VANILLA_TOTEM=false in MikasaMod to stop). She keeps the revive-on-death effect. Get her directly: `/give @s mikasa_totem:mikasa_totem` (or Creative > Tools & Utilities).
