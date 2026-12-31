# Between the bridge and Ancient Warfare

State on 2026-12-31, bridge 0.2.0 with Ancient Warfare 3.0.0-alpha.12.1, commit `6ce133d` of `port/1.21.1`: **nothing is open.** 65 of 65 checks pass with both real mods.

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

## What the bridge relies on

- `give` replaces what was there, and `end`, `place` and `ask` with an old id do nothing. Bannerhost gives a new id with every order.
- `ask` within 100 ticks keeps a task. Bannerhost asks once a second.
- Tasks are not saved. Bannerhost remembers the order and gives it again after loading.
- `mayCommand` is asked with every order and every second.
