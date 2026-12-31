// SPDX-License-Identifier: GPL-3.0-only
package com.kuroneko87.bannerhost_ancientwarfare_check;

import com.kuroneko87.bannerhost.api.BannerhostApi;
import com.kuroneko87.bannerhost.api.diplomacy.Relationship;
import com.kuroneko87.bannerhost.api.unit.*;
import com.kuroneko87.bannerhost.api.order.MilitaryOrder;
import com.kuroneko87.bannerhost.foreign.*;
import com.kuroneko87.bannerhost.host.*;
import com.kuroneko87.bannerhost_ancientwarfare.Registration;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.shadowmage.ancientwarfare.core.access.*;
import net.shadowmage.ancientwarfare.npc.api.HiredPeople;
import net.shadowmage.ancientwarfare.npc.AncientWarfareNpc;
import net.shadowmage.ancientwarfare.npc.entity.*;
import net.shadowmage.ancientwarfare.npc.item.*;
import net.shadowmage.ancientwarfare.npc.item.CommandBatonItem.Mode;
import net.shadowmage.ancientwarfare.npc.town.TownHallBlockEntity;

import java.util.*;
import java.util.function.*;

/** Both real mods and the bridge on a real server. Looks inside both, which the bridge itself never does. */
final class Play {
    Play() { NeoForge.EVENT_BUS.register(this); }
    private record Step(int after, Runnable what) {}
    private final Deque<Step> steps = new ArrayDeque<>(); private int wait, passed, failed;
    private MinecraftServer server; private ServerLevel level; private ServerPlayer ann, ben; private BlockPos at; private HiredNpc a, b, c; private UUID person, other; private ItemStack contract, copy;

    private void step(int after, Runnable r) { steps.add(new Step(after, r)); }
    private void check(String name, BooleanSupplier ok) { step(0, () -> { boolean y; String why = ""; try { y = ok.getAsBoolean(); } catch (RuntimeException e) { y = false; why = " " + e; } if (y) passed++; else failed++; say((y ? "PASS " : "FAIL ") + name + (y ? "" : " [" + view() + why + "]")); }); }
    private Optional<UnitView> view() { return person == null ? Optional.empty() : BannerhostApi.get().unit(Registration.SOLDIER, person); }
    /** Asked as the army screen does: anew for everybody who is not here. */
    private UnitState state() { HostStore.get().foreign.look(); return view().map(UnitView::state).orElse(null); }
    private HiredNpc hire(ServerPlayer by, int x, ItemStack what) { return NpcContractItem.hire(level, what, at.offset(x, 0, 0), Owner.of(by)); }
    private void squad(int n) { var u = HostStore.get().foreign.unit(new com.kuroneko87.bannerhost.foreign.Unit.Key(Registration.SOLDIER, person)); HostStore.get().foreign.assign(u.key, n); }

    @SubscribeEvent public void started(ServerStartedEvent e) {
        server = e.getServer(); level = server.overworld(); at = new BlockPos(8, level.getSharedSpawnPos().getY(), 8); level.setChunkForced(0, 0, true);
        if ("read".equals(System.getProperty("bridge.check"))) { again(); return; }
        step(60, () -> { ann = join(1, "Ann"); ben = join(2, "Ben"); at = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, at); a = hire(ann, 0, NpcContractItem.of(HiredKind.COMBAT)); b = hire(ann, 3, NpcContractItem.of(HiredKind.WORKER)); }); step(3, () -> person = HiredPeople.personOf(a).orElse(null));
        check("a hired soldier can serve, a worker cannot", () -> BannerhostApi.get().enlist(ann, a) == null && BannerhostApi.get().enlist(ann, b) != null);
        check("nobody else can take him in", () -> { BannerhostApi.get().dismiss(Registration.SOLDIER, person); boolean no = BannerhostApi.get().enlist(ben, a) != null; return no && BannerhostApi.get().enlist(ann, a) == null; });
        step(0, () -> squad(3)); check("he is on the roster with his person", () -> view().map(v -> v.squad() == 3 && v.owner().equals(ann.getUUID()) && v.person().equals(person) && !v.person().equals(a.getUUID()) && v.state() == UnitState.ACTIVE).orElse(false));
        step(0, () -> contract = a.packUp()); step(3, () -> {}); check("A4 packed: known at once, without asking again", () -> view().map(UnitView::state).orElse(null) == UnitState.PACKED); check("packed up he keeps his place, and is known to be packed", () -> state() == UnitState.PACKED && view().get().squad() == 3);
        step(0, () -> a = hire(ann, 0, contract)); step(3, () -> {}); check("and comes back to it in a new body", () -> state() == UnitState.ACTIVE && view().get().squad() == 3 && view().get().entity().equals(a.getUUID()) && HiredPeople.personOf(a).orElseThrow().equals(person));
        step(0, () -> { copy = NpcContractItem.of(HiredKind.COMBAT); contract = a.packUp(); copy = contract.copy(); }); step(3, () -> { a = hire(ann, 0, contract); c = hire(ann, 3, copy); }); step(25, () -> {});
        check("a copied contract is somebody else", () -> state() == UnitState.ACTIVE && view().get().entity().equals(a.getUUID()) && !HiredPeople.personOf(c).orElseThrow().equals(person) && BannerhostApi.get().unit(c).isEmpty());
        step(0, () -> contract = a.packUp()); step(3, () -> a = hire(ben, 0, contract)); step(25, () -> {}); check("sold, the assignment ends", () -> view().isEmpty() && BannerhostApi.get().unit(a).isEmpty());
        check("the new owner takes him in himself", () -> BannerhostApi.get().enlist(ann, a) != null && BannerhostApi.get().enlist(ben, a) == null && view().get().owner().equals(ben.getUUID()) && view().get().squad() == 0);
        step(0, () -> a.setOwner(Owner.of(ann))); step(25, () -> {}); check("also without a contract, within a second", () -> view().isEmpty());
        step(0, () -> { level.setBlockAndUpdate(at.offset(-4, 0, 0), AncientWarfareNpc.TOWN_HALL.get().defaultBlockState()); hall = (TownHallBlockEntity) level.getBlockEntity(at.offset(-4, 0, 0)); hall.setOwner(Owner.of(ann)); hall.call(); BannerhostApi.get().enlist(ann, a); squad(2); kill(a); }); step(30, () -> {});
        check("fallen with a town hall he waits for a priest", () -> state() == UnitState.AWAITING_REVIVAL && view().get().squad() == 2);
        step(0, () -> hall.forget()); step(45, () -> {}); check("given up there, he leaves the roster", () -> !serves());
        orders();
        sides();
        step(0, () -> { a = hire(ann, 0, NpcContractItem.of(HiredKind.COMBAT)); c = hire(ann, 3, NpcContractItem.of(HiredKind.COMBAT)); }); step(3, () -> { person = HiredPeople.personOf(a).orElseThrow(); BannerhostApi.get().enlist(ann, a); squad(4); var keep = person; person = other = HiredPeople.personOf(c).orElseThrow(); BannerhostApi.get().enlist(ann, c); squad(5); person = keep;
            level.setBlockAndUpdate(at.offset(0, 0, 4), net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState()); });
        step(0, () -> { feed(a); alone(a); Command.go(ann, at.offset(9, 0, 9)); }); step(10, () -> {}); check("an order before the restart", () -> order(MilitaryOrder.GUARD) && a.command() == null);
        step(0, () -> ((net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(at.offset(0, 0, 4))).setItem(0, c.packUp())); step(3, () -> {});
        check("nothing of Bannerhost is written into his data", () -> { var t = new net.minecraft.nbt.CompoundTag(); a.saveWithoutId(t); return !t.toString().toLowerCase(Locale.ROOT).contains("bannerhost"); });
        step(0, () -> { 
            // For the second server: who was there, in which squad, and a contract in a chest.
            try { var t = new net.minecraft.nbt.CompoundTag(); t.putUUID("Here", person); t.putUUID("Packed", other); net.minecraft.nbt.NbtIo.write(t, java.nio.file.Path.of("people.dat")); } catch (java.io.IOException x) { throw new java.io.UncheckedIOException(x); }
            end(); });
    }
    /** Bannerhost's own soldiers and Ancient Warfare's hired people. None of the latter is on a roster here. */
    private void sides() {
        step(0, () -> { a = NpcContractItem.hire(level, NpcContractItem.of(HiredKind.WORKER), at, Owner.of(ann)); b = NpcContractItem.hire(level, NpcContractItem.of(HiredKind.COMBAT), at.offset(3, 0, 0), Owner.of(ben)); a.setNoAi(true); b.setNoAi(true); own = own(ann, 0, 6); his = own(ben, 3, 6); });
        check("one's own worker is a friend of one's own soldier, both ways", () -> is(own, a, Relationship.ALLY) && is(a, own, Relationship.ALLY) && !BannerhostApi.get().mayHarm(own, a));
        check("a stranger's soldier is neither friend nor enemy", () -> is(own, b, Relationship.NEUTRAL) && is(his, a, Relationship.NEUTRAL) && is(his, b, Relationship.ALLY));
        step(0, () -> { var t = server.getScoreboard().addPlayerTeam("red"); server.getScoreboard().addPlayerToTeam("Ann", t); server.getScoreboard().addPlayerToTeam("Ben", t); }); check("in one team they are friends", () -> is(own, b, Relationship.ALLY) && is(b, own, Relationship.ALLY));
        step(0, () -> server.getPlayerList().remove(ben)); step(5, () -> {}); check("also when Ben is offline", () -> server.getPlayerList().getPlayer(ben.getUUID()) == null && is(own, b, Relationship.ALLY));
        step(0, () -> { ben = join(2, "Ben"); server.getScoreboard().removePlayerTeam(server.getScoreboard().getPlayerTeam("red")); }); check("without the team no longer", () -> is(own, b, Relationship.NEUTRAL));
        check("another mod's alliance counts, and one that cannot answer makes nobody an enemy", () -> { war(true); boolean y = is(own, b, Relationship.ENEMY); Access.register("check", (Access.Teams) (sv, x, z) -> Relation.ALLY); y &= is(own, b, Relationship.ALLY); Access.register("check", (Access.Teams) (sv, x, z) -> { throw new IllegalStateException("on purpose"); }); y &= is(own, b, Relationship.NEUTRAL); Access.register("check", (Access.Teams) null); return y & is(own, b, Relationship.ENEMY); });
        check("at war he may strike him, but not on land that forbids it", () -> { boolean y = BannerhostApi.get().mayHarm(own, b); Access.register("check", (Access.Claims) (l, x, o, w) -> w == Access.Action.FIGHT_PLAYERS ? Verdict.DENY : Verdict.ALLOW); return y && !BannerhostApi.get().mayHarm(own, b) && !BannerhostApi.get().mayHarm(b, own); });
        step(0, () -> { was = b.getHealth(); own.moveTo(b.getX(), b.getY(), b.getZ() + 1.5); }); step(100, () -> {}); check("there he does not even try", () -> b.getHealth() == was && own.getTarget() == null);
        step(0, () -> Access.register("check", (Access.Claims) null)); step(100, () -> {}); check("elsewhere he does", () -> b.getHealth() < was || !b.isAlive());
        check("a monster is an enemy as before, a cow is not", () -> { foe = enemy(9, 9); var cow = EntityType.COW.create(level); boolean y = is(own, foe, Relationship.ENEMY) && is(own, cow, Relationship.NEUTRAL) && is(own, ann, Relationship.ALLY); foe.discard(); return y; });
        step(0, () -> { war(false); for (var e : List.of(a, b, his)) e.discard(); own.discard(); });
    }
    private com.kuroneko87.bannerhost.soldier.Soldier own, his; private float was;
    private boolean is(Entity x, Entity y, Relationship r) { return BannerhostApi.get().relationship(x, y) == r; }
    private void war(boolean on) { var A = com.kuroneko87.bannerhost.allegiance.Stance.ENEMY; com.kuroneko87.bannerhost.allegiance.Allegiance.setDiplomacy("player:" + ann.getUUID(), "player:" + ben.getUUID(), on ? A : com.kuroneko87.bannerhost.allegiance.Stance.NEUTRAL); }
    private com.kuroneko87.bannerhost.soldier.Soldier own(ServerPlayer of, int x, int z) { var s = com.kuroneko87.bannerhost.Bannerhost.SOLDIER.get().create(level); var v = spot(x, z); s.moveTo(v.x, v.y, v.z); s.standing.owner = of.getUUID(); s.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD)); level.addFreshEntity(s); return s; }

    /** Every order, in every direction it can go wrong. */
    private void orders() {
        step(0, () -> { a = man(0, Items.IRON_SWORD); b = man(2, Items.IRON_SWORD); c = man(4, Items.BOW); }); step(3, () -> { person = HiredPeople.personOf(a).orElseThrow(); for (var m : men()) BannerhostApi.get().enlist(ann, m); to(ann, 0, -3); all(); Command.assign(ann, 1); Command.selectNone(ann); Command.select(ann, 1); Command.formation(ann, com.kuroneko87.bannerhost.military.Formation.NONE); });
        check("follow: all three hear it", () -> (n = Command.follow(ann)) == 3 && order(MilitaryOrder.FOLLOW)); step(0, () -> to(ann, 0, 14)); step(160, () -> {}); check("and come along", () -> men().stream().allMatch(m -> m.distanceTo(ann) < 7));
        check("go: they are sent", () -> (n = Command.go(ann, at.offset(4, 0, 4))) == 3); step(160, () -> {}); check("and arrive", () -> men().stream().allMatch(m -> m.position().distanceTo(spot(4, 4)) < 4) && order(MilitaryOrder.GUARD));
        for (var f : new com.kuroneko87.bannerhost.military.Formation[]{com.kuroneko87.bannerhost.military.Formation.LINE, com.kuroneko87.bannerhost.military.Formation.COLUMN, com.kuroneko87.bannerhost.military.Formation.WEDGE}) {
            step(0, () -> { Command.formation(ann, f); Command.go(ann, at.offset(4, 0, 9)); }); step(140, () -> {}); check("in their places: " + f, () -> men().stream().allMatch(m -> off(m) < 1.6) && men().stream().map(m -> member(m).slot()).distinct().count() == 3);
        }
        step(0, () -> Command.formation(ann, com.kuroneko87.bannerhost.military.Formation.LINE)); step(20, () -> {}); check("the archer stands behind the swords", () -> { var v = Vec3.directionFromRotation(0, HostStore.get().squad(ann.getUUID(), 1).facing); return member(a).slot().subtract(member(c).slot()).dot(v) > 1 && member(b).slot().subtract(member(c).slot()).dot(v) > 1; });
        step(0, () -> { foe = enemy(4, 18); n = Command.attack(ann, foe); }); check("attack: this one, now", () -> n == 3 && order(MilitaryOrder.ATTACK) && men().stream().allMatch(m -> m.getTarget() == foe));
        step(90, () -> {}); check("they go there and strike", () -> a.distanceTo(foe) < 6 && foe.getHealth() < 1000); step(0, () -> two = enemy(-6, 18)); step(0, () -> n = Command.attack(ann, two)); check("another one: at once, although the first still stands", () -> n == 3 && men().stream().allMatch(m -> m.getTarget() == two));
        step(40, () -> { to(ann, 4, -2); n = Command.retreat(ann); }); check("retreat: they leave the fight", () -> n == 3 && men().stream().allMatch(m -> m.getTarget() == null)); step(70, () -> {}); check("and get away from it", () -> men().stream().allMatch(m -> m.distanceTo(two) > 10));
        step(0, () -> { Command.hold(ann, true); Command.retreat(ann); }); step(220, () -> {}); check("holding their places the swords do not run back to it", () -> off(a) < 1.6 && off(b) < 1.6); step(0, () -> Command.hold(ann, false));
        step(0, () -> { foe.discard(); two.discard(); Command.go(ann, at.offset(4, 0, 4)); }); step(120, () -> { foe = enemy(4, 12); Command.attack(ann, foe); }); step(30, () -> foe.discard()); step(140, () -> {}); check("the enemy gone, they take their places again", () -> { return order(MilitaryOrder.GUARD) && men().stream().allMatch(m -> off(m) < 1.6); });
        // What once did not match, A1 to A4 in docs/REQUEST_TO_ANCIENT_WARFARE.md. A4 is above.
        for (var f : new com.kuroneko87.bannerhost.military.Formation[]{com.kuroneko87.bannerhost.military.Formation.WEDGE, com.kuroneko87.bannerhost.military.Formation.COLUMN, com.kuroneko87.bannerhost.military.Formation.LINE}) {
            step(0, () -> { to(ann, 4, 2); Command.formation(ann, f); Command.go(ann, at.offset(f == com.kuroneko87.bannerhost.military.Formation.COLUMN ? 9 : 4, 0, 4)); restless = 0; }); step(200, () -> {}); for (int i = 0; i < 10; i++) step(4, () -> { for (var m : men()) if ((m.tasks() & NpcTask.MOVE.bit()) != 0) restless++; });
            check("A2 in place nobody goes on looking for a way: " + f, () -> restless == 0 && men().stream().allMatch(m -> off(m) < 1.2));
        }
        step(0, () -> { Command.hold(ann, true); Command.go(ann, at.offset(4, 0, 4)); foe = enemy(8, 18); }); step(60, () -> {}); check("A1 the archer sees an enemy", () -> c.getTarget() == foe); step(0, () -> Command.go(ann, at.offset(12, 0, 4))); step(100, () -> {});
        check("A1 holding, he goes along when the place moves, like the swords", () -> men().stream().allMatch(m -> off(m) < 1.6) && member(c).slot().distanceTo(spot(12, 4)) < 5); step(0, () -> foe.setHealth(1000)); step(120, () -> {}); check("A1 and shoots from there", () -> foe.getHealth() < 1000 && off(c) < 1.6);
        step(0, () -> { foe.discard(); Command.hold(ann, false); Command.go(ann, at.offset(4, 0, 4)); }); step(150, () -> foe = enemy(4, 34)); step(120, () -> {}); check("A3 an enemy 30 blocks from the post is left alone", () -> men().stream().allMatch(m -> m.getTarget() == null && off(m) < 1.6));
        step(0, () -> two = enemy(4, 22)); step(120, () -> {}); check("A3 one 18 blocks away is fought", () -> men().stream().allMatch(m -> m.getTarget() == two) && a.distanceTo(two) < 6); step(0, () -> two.discard()); step(160, () -> {}); check("A3 but not the next one behind him: they come back", () -> men().stream().allMatch(m -> m.getTarget() == null && off(m) < 1.6));
        check("A3 an order to attack has no such limit", () -> Command.attack(ann, foe) == 3 && men().stream().allMatch(m -> m.getTarget() == foe)); step(140, () -> {}); check("A3 and is carried out", () -> a.distanceTo(foe) < 6 && order(MilitaryOrder.ATTACK)); step(0, () -> { foe.discard(); Command.go(ann, at.offset(4, 0, 4)); }); step(160, () -> {});
        step(0, () -> { to(ann, 4, 2); alone(b); Command.go(ann, at.offset(12, 0, 4)); }); step(80, () -> { Command.selectNone(ann); Command.select(ann, 1); n = Command.regroup(ann); }); step(120, () -> {}); check("regroup: the one sent away is back in his place", () -> n == 3 && men().stream().allMatch(m -> off(m) < 1.6));
        step(0, () -> { var q = HostStore.get().squad(ann.getUUID(), 1); q.routeDimension = level.dimension().location().toString(); q.route.clear(); q.route.addAll(List.of(at.offset(0, 0, 4), at.offset(12, 0, 4))); com.kuroneko87.bannerhost.Config.PATROL_REST.set(1); n = Command.patrol(ann); start = q.order.pos(); });
        for (int i = 0; i < 40; i++) step(10, () -> { var p = HostStore.get().squad(ann.getUUID(), 1).order.pos(); if (!p.equals(start) && men().stream().allMatch(m -> m.position().distanceTo(Vec3.atBottomCenterOf(start)) > 5)) walked = true; }); check("patrol: they reach a point and go on to the next", () -> n == 3 && walked);
        step(0, () -> n = Command.garrison(ann, at.offset(4, 0, 6))); step(150, () -> {}); check("garrison: everybody at a post of his own", () -> n == 3 && men().stream().map(m -> unit(m).held().post()).distinct().count() == 3 && men().stream().allMatch(m -> m.position().distanceTo(Vec3.atBottomCenterOf(unit(m).held().post().pos())) < 3.5));
        step(0, () -> { Command.go(ann, at.offset(4, 0, 4)); to(ann, -6, -2); });
        // Baton and horn. Whoever speaks last is heard.
        step(0, () -> a.obey(Mode.MOVE, at.offset(-6, 0, 4), null)); step(25, () -> {}); check("the baton takes him back, and Ann can read it", () -> !commanded(a) && a.command() != null && view().get().reason() != null && commanded(b));
        step(100, () -> {}); check("he stays with the baton's order", () -> !commanded(a) && a.position().distanceTo(spot(-6, 4)) < 8);
        check("the horn calls him again", () -> { alone(a); return Command.go(ann, at.offset(0, 0, 4)) == 1 && commanded(a) && a.command() == null; });
        step(0, () -> { for (int i = 0; i < 10; i++) { a.obey(Mode.MOVE, at.offset(-14, 0, 4), null); Command.go(ann, at.offset(i % 3, 0, 4)); } }); check("ten times to and fro, the horn last", () -> commanded(a) && a.command() == null);
        step(0, () -> { for (int i = 0; i < 10; i++) { Command.go(ann, at.offset(i % 3, 0, 4)); a.obey(Mode.MOVE, at.offset(-14, 0, 4), null); } }); step(25, () -> {}); check("ten times, the baton last", () -> !commanded(a) && a.command() != null);
        step(0, () -> { Command.go(ann, at.offset(0, 0, 4)); a.follow(ann); }); step(25, () -> {}); check("told by hand to follow, the same", () -> !commanded(a) && ann.getUUID().equals(a.following()));
        step(0, () -> { a.follow(null); Command.go(ann, at.offset(0, 0, 4)); old = unit(a).held(); Command.follow(ann); net.shadowmage.ancientwarfare.npc.api.HiredOrders.end(a, old.id()); }); step(25, () -> {}); check("an old order taken back does not end the new one", () -> commanded(a) && order(MilitaryOrder.FOLLOW));
        // His own needs, and what he cannot do.
        step(0, () -> { a.setFood(0); n = Command.go(ann, at.offset(8, 0, 4)); }); check("hungry: he has the order but does not count", () -> n == 0 && commanded(a) && view().get().reason() != null && view().get().reason().getString().equals("Hungry"));
        step(0, () -> feed(a)); step(100, () -> {}); check("fed, he does it", () -> view().get().reason() == null && a.position().distanceTo(spot(8, 4)) < 4);
        step(0, () -> { b.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getTag(HiredKind.MEDIC_TOOLS).orElseThrow().get(0))); foe = enemy(4, 14); alone(b); }); check("a medic goes, but does not attack", () -> Command.attack(ann, foe) == 0 && b.getTarget() != foe && Command.go(ann, at.offset(4, 0, 4)) == 1);
        check("an enemy he may not harm is refused with a reason, and he keeps his order", () -> { foe.discard(); alone(a); Command.go(ann, at.offset(8, 0, 4)); var before = unit(a).held(); var s = HostStore.get().foreign.order(ann, unit(a).key, new MilitaryOrder(UUID.randomUUID(), MilitaryOrder.ATTACK, MilitaryOrder.Urgency.COMMAND, null, null, null, ann.getUUID())); return s == ForeignUnits.Outcome.REFUSED && unit(a).held() == before && view().get().reason() != null; });
        check("Ben cannot order him", () -> HostStore.get().foreign.order(ben, unit(a).key, new MilitaryOrder(UUID.randomUUID(), MilitaryOrder.FOLLOW, MilitaryOrder.Urgency.COMMAND, null, ben.getUUID(), null, null)) == ForeignUnits.Outcome.NO_RIGHT);
        // The body goes, the order with it.
        step(0, () -> { Command.go(ann, at.offset(8, 0, 4)); contract = a.packUp(); }); step(3, () -> a = hire(ann, 0, contract)); step(25, () -> {}); check("unpacked he is in his squad and waits for a new order", () -> state() == UnitState.ACTIVE && !commanded(a) && view().get().squad() == 1);
        check("and takes it", () -> { alone(a); return Command.go(ann, at.offset(8, 0, 4)) == 1 && order(MilitaryOrder.GUARD); });
        step(0, () -> { old = unit(a).held(); a.setOwner(Owner.of(ben)); }); step(25, () -> {}); check("sold: no order is left in him", () -> view().isEmpty() && net.shadowmage.ancientwarfare.npc.api.HiredOrders.ask(a, old.id()) == net.shadowmage.ancientwarfare.npc.api.HiredOrders.Answer.OTHER_TASK);
        step(0, () -> { person = HiredPeople.personOf(c).orElseThrow(); alone(c); Command.go(ann, at.offset(4, 0, 4)); old = unit(c).held(); BannerhostApi.get().dismiss(Registration.SOLDIER, person); }); check("let go: he is free at once", () -> net.shadowmage.ancientwarfare.npc.api.HiredOrders.ask(c, old.id()) == net.shadowmage.ancientwarfare.npc.api.HiredOrders.Answer.OTHER_TASK);
        step(0, () -> { person = HiredPeople.personOf(b).orElseThrow(); alone(b); Command.follow(ann); ann.teleportTo(server.getLevel(net.minecraft.world.level.Level.NETHER), 0, 90, 0, 0, 0); }); step(110, () -> {}); check("Ann in another world: he stands guard", () -> order(MilitaryOrder.GUARD)); step(0, () -> { ann.teleportTo(level, 0, 0, 0, 0, 0); to(ann, 0, -3); });
        step(20, () -> { BannerhostApi.get().enlist(ann, c); person = HiredPeople.personOf(c).orElseThrow(); alone(c); Command.go(ann, at); level.removeBlock(at.offset(-4, 0, 0), false); kill(c); }); step(30, () -> {}); check("fallen without a town hall he is dead, and leaves the roster", () -> !serves());
        step(0, () -> { for (var m : men()) if (m.isAlive()) m.packUp(); });
    }
    private int restless; private BlockPos start; private boolean walked; private int n; private Zombie foe, two; private MilitaryOrder old; private TownHallBlockEntity hall;
    private List<HiredNpc> men() { return List.of(a, b, c); }
    private HiredNpc man(int x, Item weapon) { var m = hire(ann, x, NpcContractItem.of(HiredKind.COMBAT)); m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(weapon)); feed(m); return m; }
    private static void feed(HiredNpc m) { m.setFood(24000); }
    private static void kill(HiredNpc m) { m.hurt(m.damageSources().fellOutOfWorld(), 10000); }
    private Zombie enemy(int x, int z) { var e = EntityType.ZOMBIE.create(level); e.setNoAi(true); e.setPersistenceRequired(); e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000); e.setHealth(1000); e.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); var v = spot(x, z); e.moveTo(v.x, v.y, v.z); level.addFreshEntity(e); return e; }
    private Vec3 spot(int x, int z) { return Vec3.atBottomCenterOf(at.offset(x, 0, z)); }
    private void to(ServerPlayer p, int x, int z) { var v = spot(x, z); p.teleportTo(v.x, v.y, v.z); level.getChunkSource().move(p); }
    private Unit unit(HiredNpc m) { return HostStore.get().foreign.unit(new Unit.Key(Registration.SOLDIER, HiredPeople.personOf(m).orElseThrow())); }
    private Foreign member(HiredNpc m) { return unit(m).here(); }
    private double off(HiredNpc m) { var s = member(m).slot(); return s == null ? 99 : Math.hypot(m.getX() - s.x, m.getZ() - s.z); }
    private boolean commanded(HiredNpc m) { return unit(m).held() != null; }
    private boolean order(net.minecraft.resources.ResourceLocation kind) { return view().map(v -> v.order() != null && v.order().kind().equals(kind)).orElse(false); }
    private boolean serves() { HostStore.get().foreign.look(); return view().map(v -> v.state() != UnitState.PERMANENTLY_DEAD).orElse(false); }
    private void all() { Command.selectNone(ann); for (var m : men()) Command.pick(ann, member(m)); }
    private void alone(HiredNpc m) { Command.selectNone(ann); Command.pick(ann, member(m)); }
    /** A player as the server knows one, without a window. */
    private ServerPlayer join(int id, String name) {
        var cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(new GameProfile(new UUID(7, id), name), false); var p = new ServerPlayer(server, level, cookie.gameProfile(), cookie.clientInformation());
        var c = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND); new io.netty.channel.embedded.EmbeddedChannel(c); net.neoforged.neoforge.network.registration.NetworkRegistry.configureMockConnection(c);
        server.getPlayerList().placeNewPlayer(c, p, cookie); p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.getAbilities().invulnerable = true; p.teleportTo(level, at.getX(), at.getY(), at.getZ() - 3, 0, 0); level.getChunkSource().move(p); return p;
    }

    /** A new start of the server on the same world. */
    private void again() {
        step(100, () -> { ann = null; try { var t = net.minecraft.nbt.NbtIo.read(java.nio.file.Path.of("people.dat")); person = t.getUUID("Here"); other = t.getUUID("Packed"); } catch (java.io.IOException x) { throw new java.io.UncheckedIOException(x); } at = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, at); });
        check("after a restart he is in his squad", () -> state() == UnitState.ACTIVE && view().get().squad() == 4 && view().get().entity().equals(HiredPeople.find(server, person).orElseThrow().getUUID()));
        step(60, () -> {}); check("and does what he was told before it, without Ann", () -> order(MilitaryOrder.GUARD) && HiredPeople.find(server, person).orElseThrow().position().distanceTo(spot(9, 9)) < 4);
        step(0, () -> person = other); check("the one in the chest has kept his place", () -> state() == UnitState.PACKED && view().get().squad() == 5);
        step(0, () -> { var chest = level.getEntitiesOfClass(HiredNpc.class, new net.minecraft.world.phys.AABB(at).inflate(30)); for (var p : BlockPos.betweenClosed(at.offset(-2, -6, 0), at.offset(2, 6, 8))) if (level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity x) c = NpcContractItem.hire(level, x.getItem(0), at.offset(6, 0, 0), new Owner(new UUID(7, 1), "Ann")); }); step(3, () -> {});
        check("and comes out of it to his squad", () -> state() == UnitState.ACTIVE && view().get().squad() == 5);
        step(0, this::end);
    }
    private void end() { say("RESULT " + passed + " passed, " + failed + " failed"); server.halt(false); }
    private static void say(String line) { Check.say(line); }

    @SubscribeEvent public void tick(ServerTickEvent.Post e) {
        while (!steps.isEmpty()) {
            if (wait++ < steps.peek().after) return;
            wait = 0; var s = steps.poll();
            try { s.what.run(); } catch (RuntimeException x) { failed++; say("FAIL step threw " + x); x.printStackTrace(); }
        }
    }
}
