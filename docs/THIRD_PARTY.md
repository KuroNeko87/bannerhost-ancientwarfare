# Other people's work

The jar contains nothing but the code in `src/main` and the license. This is a record of what the projects state, not legal advice.

| Project | License | How it is used |
|---|---|---|
| [Bannerhost](https://github.com/KuroNeko87/bannerhost) by KuroNeko87 | GPL-3.0-only | Its public API is called. Needed in the game |
| [Ancient Warfare 2, port to 1.21.1](https://github.com/KuroNeko87/ancientwarfare2), after Ancient Warfare 2 by Shadowmage, P3pp3rF1y and contributors, and its fork Tweaked. Its CHANGES.md names everybody | GPL-3.0-or-later | Its public classes `HiredPeople` and `HiredOrders` are called. Needed in the game |
| [NeoForge](https://neoforged.net) | LGPL-2.1 | Mod loader |
| [ModDevGradle](https://github.com/neoforged/ModDevGradle), Gradle | LGPL-2.1, Apache-2.0 | Building. The Gradle wrapper is in this repository |

`tools/prepare.sh` downloads these for one purpose: Bannerhost cannot be compiled without them, because it supports them. They are not needed in the game, not part of this repository and not passed on. Whoever runs the script gets them from Modrinth under their own terms:

Better Combat 2.4.0, playerAnimator 2.0.4, Cloth Config 15.0.166, Spell Engine 1.10.9, Spell Power 1.6.0, Curios 9.6.1, Numismatic Overhaul Reforged Again 2.0.1, owo-lib 0.12.15.6-beta.1.

Minecraft is a trademark of Mojang. This is no official product of Mojang, Microsoft or any of the projects above.
