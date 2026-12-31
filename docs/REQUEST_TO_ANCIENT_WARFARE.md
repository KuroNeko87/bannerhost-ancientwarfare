# Between the bridge and Ancient Warfare

State on 2026-12-31, bridge 0.2.0 with commit `e1508d9` of Ancient Warfare 2 (`port/1.21.1`). The jar handed over and the one built from this commit are the same, file for file.

`HiredOrders` and `HiredPeople.whereabouts`, which this page once asked for, exist, and **the bridge works with them as they are**: 53 of 53 checks with both real mods. All nine rules hold. The four points filled in later are fine too: following by hand ends a task, following and guarding are never `DONE`, `stay` means no pursuit, medics treat the wounded first.

## What does not match

Found with both mods running. None of it stops the bridge.

| # | What happens | How it was seen | Proposed |
|---|---|---|---|
| **A1** | **An archer with `stay` does not go to his place** while he has a target, also one out of bow range. In a moving formation he is left behind. The contract says that `place` may be called again when the place moves, and sword bearers do follow it | Enemy 25 to 30 blocks away, place moved by 8 blocks: after 200 ticks the swords are there, the archer has not moved and has not shot. `HiredGoals.Shoot` takes `MOVE` whenever there is a target, so `Errand` below it never runs | With a place farther away than `near()`, the way there comes first, and he shoots when he has arrived. Or: with `stay`, `Shoot` runs only while the target is in range, and not while he is away from his place |
| **A2** | **Somebody who stops just short of his place searches a new path all the time.** `walk` wants 1.0 block, but the game's paths can end about 1.4 blocks before the point | He stands 1.16, 1.35 and 1.42 blocks away, `getNavigation().isDone()` is true and the task `MOVE` stays set, in every sample for 10 seconds. `walk` then calls `moveTo` each time it runs, because `isDone()` skips the wait. With a whole army that costs time for nothing | Do not skip the wait if the last path ended without getting nearer. Or go the last blocks straight with `getMoveControl().setWantedPosition`, or accept 1.5 |
| **A3** | **No limit to how far he runs from his post**, except with `stay`. He notices enemies up to 35 blocks away, and from there the next one | Post at 0, one enemy after the other: he fought 30, 55 and 79 blocks away. After a retreat he turns round as soon as he has arrived. Bannerhost's own soldiers stop at 24 blocks from post or leader | With a task to follow or stay, no new target farther than some distance from the place, post or player, and drop the present one beyond it. A setting of Ancient Warfare is enough, about 24. Nothing in the interface has to change |
| **A4** | `whereabouts` says `UNKNOWN` instead of `PACKED` while the body is leaving the world | `packUp()` calls `discard()` before `People.note(..., PACKED)`. Whoever asks in `EntityLeaveLevelEvent` is too early. Death is in the right order | Note first, then discard. The army screen asks again, so players do not see it |

A1 and A3 are what players will notice. A2 is about speed. A4 is a line.

## What the bridge relies on

- `give` replaces what was there, and `end`, `place` and `ask` with an old id do nothing. Bannerhost gives a new id with every order.
- `ask` within 100 ticks keeps a task. Bannerhost asks once a second.
- Tasks are not saved. Bannerhost remembers the order and gives it again after loading.
- `mayCommand` is asked with every order and every second.
