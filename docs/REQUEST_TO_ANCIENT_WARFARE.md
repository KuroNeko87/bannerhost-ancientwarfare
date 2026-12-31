# What the bridge needs from Ancient Warfare

State on 2026-12-31. The bridge runs with Ancient Warfare 3.0.0-alpha.12 as it is, 11 of 11 checks on a real server: hired soldiers stand on Bannerhost's roster with their person, keep their squad through packing, come back to it in a new body, copies are strangers, and a sale ends the assignment. **They cannot be given orders**, because there is no public place for them.

This is the interface for soldiers that [X-01](https://github.com/KuroNeko87/ancientwarfare2/blob/port/1.21.1/docs/MODERNIZATION_BACKLOG.md) describes as requirements, written out. It names no other mod and is as useful to anybody else. Names are proposals.

```java
package net.shadowmage.ancientwarfare.npc.api;

/** For other mods: orders to hired soldiers. Server thread only. */
public final class HiredOrders {
    /** Follow a player, go to a place and stay there, attack one enemy. Exactly one of the three is set. */
    public record Task(UUID id, @Nullable UUID follow, @Nullable GlobalPos post, @Nullable UUID attack, boolean atOnce) {}
    public enum Answer { ON_IT, OWN_NEEDS_FIRST, REFUSED, OTHER_TASK, DONE }

    public static boolean isSoldier(Entity entity);               // eligibility
    public static boolean canAttack(Entity entity);               // supported orders. False for a medic, for example
    public static Answer give(Entity entity, Task task);          // acquisition
    public static Answer ask(Entity entity, UUID task);           // status
    public static void place(Entity entity, UUID task, @Nullable Vec3 at, boolean stay); // a place in the ranks, null for none
    public static void end(Entity entity, UUID task);             // release
}
```

## Rules

1. **The last word counts.** A new task replaces the one before. A baton order by somebody who may give it empties the seat, and `ask` answers `OTHER_TASK` from then on.
2. **Old messages do nothing.** `ask`, `place` and `end` name the task they mean. If the soldier has another one, nothing happens.
3. **It ends by itself.** If nobody has asked about a task for 100 ticks, it is over. Then no mistake in another mod can leave a soldier standing around.
4. **Not saved.** After loading he has no task from outside. Whoever gave it gives it again.
5. **Rights stay where they are.** `give` does not check them. The caller asks `HiredPeople.mayCommand` first, every time.
6. **His own needs come first**: food, healing, sleep if that applies to soldiers. `OWN_NEEDS_FIRST` means that he keeps the task and goes on afterwards.
7. `REFUSED` for an attack on somebody he must not harm, and for everybody who is no soldier. He keeps the task he had.
8. While he has a task, the written patrol rests. Afterwards he takes it up again.
9. `atOnce`: leave the present fight and go. Otherwise fighting comes before walking, as with the baton's "attack area".

Rules 1 to 4 are what Bannerhost's `CommandSeat` does in 40 lines: one task, the time of the last question, comparison of ids.

## Where it could sit

A goal of its own below the baton's (`HiredGoals.Obey`) and above the written patrol. The baton sets its command and clears the seat in the same place.

## Also welcome, not needed

`HiredPeople.whereabouts(MinecraftServer, UUID)` with `LOADED, ASLEEP, PACKED, FALLEN, DEAD, UNKNOWN`. Without it the army screen says "Not here" for everybody without a body, which is correct but says less.

## Tests that both sides need

| | |
|---|---|
| Baton and outside task in quick alternation | The last one is what he does, `ask` agrees |
| `end` with an old id after a new `give` | Nothing changes |
| `give`, then 101 ticks without `ask` | He is free |
| Hungry with a task | `OWN_NEEDS_FIRST`, eats, goes on |
| Packed, fallen, sold, server restarted with a task | No task left, nothing in the saved data |
| Behaviour without any other mod | As before, all existing tests |
