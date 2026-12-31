# Bannerhost and Ancient Warfare

> **Experimental, version 0.1.0. There is no release to download, and hired soldiers cannot be given orders yet.** See [what does not work](docs/LIMITATIONS.md).

A small mod between [Bannerhost](https://github.com/KuroNeko87/bannerhost), which leads armies, and the 1.21.1 port of [Ancient Warfare 2](https://github.com/KuroNeko87/ancientwarfare2), which has towns, trades and hired people. With it, hired soldiers can serve in Bannerhost's squads beside Bannerhost's own.

Both mods are complete without it and without each other. Neither knows the other, and neither knows this one.

## What it does

- Take the Command Horn and use it on a combat NPC you have hired: he joins your army.
- He has a place in a squad and is listed on the army screen with his name, health and place.
- He keeps that place when you pack him up and unpack him, when he falls and is revived, and after a restart. It is the same person in a new body.
- A copy of his contract is somebody else. If you sell him, he leaves your army at once, and the new owner decides for himself.
- Teams and owners of Ancient Warfare decide who may command him.

Everything about hiring, food, wages, death and revival stays with Ancient Warfare. The bridge writes nothing into his data and saves nothing of its own.

## Requirements

| | |
|---|---|
| Minecraft 1.21.1, NeoForge 21.1 | |
| Bannerhost **with its public API** | 1.1.0-alpha.1, today only from the branch `feature/public-command-api`. The release line, up to 1.0.0, does not have it |
| Ancient Warfare 2 for 1.21.1 | From 3.0.0-alpha.10 on |

[Which versions exactly](docs/COMPATIBILITY.md). With a version that is too old the game starts, the log says what is missing, and the bridge does nothing.

## Installation

There is no release yet. To try it, build it as below and put three jars into `mods`, on the server and on every client: Bannerhost, Ancient Warfare and this one. Use a copy of your world.

Taking the bridge out again harms nothing: soldiers stay where they are, and their places in the squads are kept for when it returns.

## Building

Java 21 and git. The first step builds both core mods from the exact commits named in [gradle.properties](gradle.properties):

```
tools/prepare.sh
./gradlew build
```

The jar is in `build/libs`. The same sources give the same file, byte for byte. On Windows run `prepare.sh` in Git Bash. `GRADLE=gradle tools/prepare.sh` uses an installed Gradle.

## Tests

```
./gradlew interopTest
```

starts a real server with both real mods, plays 12 checks, stops it, and starts a second one that has to find everybody again. [What is checked](docs/TESTS.md).

## More

[Roadmap](docs/ROADMAP.md), [changes](CHANGELOG.md), [limitations](docs/LIMITATIONS.md), [what is asked of Ancient Warfare](docs/REQUEST_TO_ANCIENT_WARFARE.md), [other people's work](docs/THIRD_PARTY.md)

By KuroNeko87. License: [GPL-3.0-only](LICENSE).
