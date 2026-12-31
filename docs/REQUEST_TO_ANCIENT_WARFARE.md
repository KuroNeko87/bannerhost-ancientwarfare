# Between the bridge and Ancient Warfare

State on 2026-12-31, bridge 0.3.0 with Ancient Warfare 3.0.0-alpha.12.1, commit `6ce133d` of `port/1.21.1`: 75 of 75 checks pass with both real mods. **Two things are asked for**, below. Nothing is broken without them.

This page once asked for `HiredOrders` and `HiredPeople.whereabouts`. Both exist, with all the rules asked for. Four faults were found with the first build that had them, `e1508d9`, and are repaired:

| # | What happened | Now |
|---|---|---|
| A1 | An archer who holds his place did not go there while he had a target | He goes to his place first, also when it moves, and shoots from there. If he cannot reach it he shoots from as near as he gets |
| A2 | Somebody who stopped just short of his place searched a new path all the time | The last steps are straight. Without a way he tries ever more seldom |
| A3 | No limit to how far he ran from his post or leader | 24 blocks, `hired.outside_task_range` in `ancientwarfare-npc-server.toml`, 0 for none. Orders to attack and the baton have no limit |
| A4 | `whereabouts` said `UNKNOWN` while somebody was being packed up | `PACKED` from the first moment |

The checks for them are in `interopTest`. With `e1508d9` eight of them fail, with `6ce133d` none.

Two things Ancient Warfare decided differently from what was proposed, and both suit the bridge:

- Until he has reached his post once, the 24 blocks also count from the way he has come. Otherwise he would walk past enemies who hit him.
- A place whose height is wrong by up to 1.5 blocks counts as reached. Bannerhost's places on slopes can be.

## Asked for: friend and foe

`HiredPeople.ownerOf`, `Access.relation` and `Access.allows` were enough for friend and foe among players. Two things have no public answer. Names are proposals, and neither names another mod.

**B1. What a faction thinks of a player.**

```java
package net.shadowmage.ancientwarfare.npc.api;

/** For other mods: people of factions. Server thread only. */
public final class FactionPeople {
    public static Optional<String> factionOf(Entity entity);      // empty for everybody else
    public static boolean hostile(Entity entity, UUID player);    // standing below 0, or after him for a deed. The player may be offline
}
```

Without it Bannerhost's soldiers stand beside while brigands attack their owner's workers, until one of them is struck. `FactionNpc.isEnemy` has the rule already (`Standings.hostile` or `hunts`), but `hunts(UUID)` is private and neither class is meant for others.

**B2. Whose people somebody else's creatures are.**

```java
/** For other mods whose creatures serve players without being Minecraft's OwnableEntity. */
public final class OtherPeople {
    public static void register(String name, Function<Entity, @Nullable UUID> owner);   // same name replaces, null removes, as in Access
}
```

To be asked where `HiredNpc.ownerOf` and `FactionNpc.isEnemy` and `culprit` now ask for `HiredNpc` and `OwnableEntity`. Then

- factions meet Bannerhost's soldiers like the player they serve, as they do his hired people, and a kill counts for his standing,
- medics and priests heal them if they heal those of friends, and hired soldiers spare them,
- fights with the soldiers of strangers follow the same rules as with strangers' hired people (`attack_strangers`, PvP, claims).

An exception in such a function should count as "belongs to nobody", and be logged once.

| Test on both sides | |
|---|---|
| Standing below 0, at 0, changed while they look at each other | Enemy, not, and at once |
| Player offline | The same answer |
| A faction NPC and a creature of another mod whose owner it hates | Both fight |
| The creature kills him | Standing of the owner changes, as with a hired soldier |
| A medic and a wounded creature of the same owner | Healed. Of a stranger: not |
| Function throws | Nobody's, one line in the log |

## What the bridge relies on

- `give` replaces what was there, and `end`, `place` and `ask` with an old id do nothing. Bannerhost gives a new id with every order.
- `ask` within 100 ticks keeps a task. Bannerhost asks once a second.
- Tasks are not saved. Bannerhost remembers the order and gives it again after loading.
- `mayCommand` is asked with every order and every second.
