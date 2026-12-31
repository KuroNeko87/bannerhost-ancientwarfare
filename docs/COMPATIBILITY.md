# Which versions go together

"Tested" means the complete `interopTest` on a real server, on the day given.

| Bridge | Bannerhost | Its API | Ancient Warfare 2 | NeoForge | Result |
|---|---|---|---|---|---|
| 0.1.0 | 0.9.2 of `feature/public-command-api`, `69ceff1` | 1.1 | 3.0.0-alpha.12, `c451a7b` | 21.1.269 | Tested 2026-12-31, 15 of 15 |
| 0.1.0 | The same | 1.1 | 3.0.0-alpha.12, `13b5a47` | 21.1.269 | Tested 2026-12-31, 15 of 15 |
| 0.1.0 | 0.9.2 of the main line, `b7518fd` | none | any | 21.1.269 | Game starts, bridge idle. Tested |
| 0.1.0 | with API | 1.1 | Before `9b3f35e` (3.0.0-alpha.9). Tried with `2c27dcb` | 21.1.269 | Game starts, bridge idle. Tested |
| 0.1.0 | any | generation 2 or later | any | | Not supported |

Bannerhost's branch with the API and its published version have the same number, 0.9.2, until the API is part of a release. So the bridge looks for the interface itself and not at the number.

Not tested: together with other mods, Minecraft 1.20.1 (Ancient Warfare has a port for it, Bannerhost has no API there), and a client with a window.

## The rule for updates

- The bridge uses only `com.kuroneko87.bannerhost.api` and `net.shadowmage.ancientwarfare.npc.api`. A new version of either mod that keeps these works without a new bridge.
- Bannerhost's API is experimental and may change. Then a new bridge is needed, and a line in this table.
- A combination is written here only after `interopTest` has run with it. To try one: `ANCIENT_WARFARE_COMMIT=<commit> tools/prepare.sh ancientwarfare`, then `./gradlew interopTest -Pancient_warfare=<version>`.
