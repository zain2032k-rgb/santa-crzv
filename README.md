# crzv client (Fabric, Minecraft 1.21.11)

Build: push this folder to a GitHub repo, open the **Actions** tab, run **build**, download the
`crzv-client-jar` artifact. Put the jar in `.minecraft/mods` together with **Fabric API 0.141.3+1.21.11**.

Local build: install JDK 21 + Gradle 9.2.1, then `gradle build` -> `build/libs/crzv-client-1.0.0.jar`.

Controls: **Right Shift** opens the menu. Click a keybind chip, press a key (Backspace or right-click clears).
Freelook is bound to Left Alt (hold). The three-line button opens a module's options and live preview.
Config is stored in `config/crzv.properties`.
