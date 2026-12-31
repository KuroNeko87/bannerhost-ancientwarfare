# Bannerhost and Ancient Warfare

A small mod between [Bannerhost](https://github.com/KuroNeko87/bannerhost) and the 1.21.1 port of Ancient Warfare 2. Hired soldiers can serve in Bannerhost's squads. Both mods work without it and without each other, and neither knows it.

**State: 0.1.0, not released.** Soldiers can be put on the roster and keep their place through packing, revival and sale by the rules of Ancient Warfare. They cannot be given orders yet: Ancient Warfare has no public place for that, see [the request](docs/REQUEST_TO_ANCIENT_WARFARE.md).

It uses only `com.kuroneko87.bannerhost.api` and `net.shadowmage.ancientwarfare.npc.api`, and saves nothing of its own.

Building needs three jars in `libs/`: `bannerhost-api-1.21.1-1.1.jar`, `bannerhost-1.21.1-0.9.2.jar` from the branch `feature/public-command-api`, and `ancientwarfare-1.21.1-3.0.0-alpha.12.jar`. `gradlew runCheck` starts a server with both mods, plays the checks and stops.

By KuroNeko87. License GPL-3.0-only.
