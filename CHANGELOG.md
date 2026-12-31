# Changes

The bridge has version numbers of its own. They say nothing about the versions of the two mods it connects, see [docs/COMPATIBILITY.md](docs/COMPATIBILITY.md).

## 0.3.0, 2026-12-31, experimental, not released

- Bannerhost knows whose Ancient Warfare's hired people are, workers and traders included, without their being on a roster. One's own are friends, and strangers' share the friends and enemies of their owner.
- Teams and allies as Ancient Warfare knows them, from `/team`, FTB Teams, Open Parties and Claims and other mods, count between Bannerhost's soldiers and hired people. If a team mod cannot answer, nobody is attacked.
- Where the server or the land forbids fights between players, Bannerhost's soldiers do not harm the hired people of others either.
- Needs Bannerhost's API 1.2.
- Not in it: factions such as brigands. Ancient Warfare has no public way to ask about them yet.

## 0.2.0, 2026-12-31, experimental, not released

- Orders: follow, go, guard, attack, and everything Bannerhost makes of them, such as retreat, regroup, formations, patrol and garrison. They go through `HiredOrders`, the public interface of Ancient Warfare.
- What a player points at is attacked at once, even if he is fighting somebody else. On duties such as patrols he finishes his fight first.
- The baton, a new owner or being told by hand to follow takes him back. He then waits until the horn calls him again.
- Hunger, and enemies he will not harm, are shown as reasons.
- Places in formations by what he holds: shield, sword, long weapon, bow. Medics stand behind.
- The army screen says "Packed" and "Fallen", and whoever is dead for good leaves the roster.
- Made for Ancient Warfare 3.0.0-alpha.12.1, in which guards stay within 24 blocks of their post, archers keep up with a formation that holds its places, and nobody searches for a path without end.
- Needs an Ancient Warfare with `HiredOrders`. With an older one the bridge does nothing. Places on the roster are kept until then.

## 0.1.0, 2026-12-31, experimental, not released

- Hired soldiers of Ancient Warfare can be taken into Bannerhost's army with the Command Horn and have a place in a squad.
- They keep it through packing, falling and restarts, by the identity that Ancient Warfare gives them. Copies are strangers, sales end the service.
- Rights are Ancient Warfare's: owner and teams, asked each time.
- With a core mod that is too old the bridge does nothing and says so.
- **Not in it:** orders. See [docs/LIMITATIONS.md](docs/LIMITATIONS.md).
