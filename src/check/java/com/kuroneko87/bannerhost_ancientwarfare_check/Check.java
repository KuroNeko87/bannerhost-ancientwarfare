// SPDX-License-Identifier: GPL-3.0-only
package com.kuroneko87.bannerhost_ancientwarfare_check;

import com.kuroneko87.bannerhost.api.BannerhostApi;
import com.kuroneko87.bannerhost.api.unit.*;
import com.kuroneko87.bannerhost.host.*;
import com.kuroneko87.bannerhost_ancientwarfare.Bridge;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.shadowmage.ancientwarfare.core.access.Owner;
import net.shadowmage.ancientwarfare.npc.api.HiredPeople;
import net.shadowmage.ancientwarfare.npc.entity.*;
import net.shadowmage.ancientwarfare.npc.item.NpcContractItem;

import java.util.*;
import java.util.function.*;

/** Both real mods and the bridge on a real server. Looks inside both, which the bridge itself never does. */
@Mod("bannerhost_ancientwarfare_check")
public final class Check {
    public Check() { NeoForge.EVENT_BUS.register(this); }
    private record Step(int after, Runnable what) {}
    private final Deque<Step> steps = new ArrayDeque<>(); private int wait, passed, failed;
    private MinecraftServer server; private ServerLevel level; private ServerPlayer ann, ben; private BlockPos at; private HiredNpc a, b, c; private UUID person; private ItemStack contract, copy;

    private void step(int after, Runnable r) { steps.add(new Step(after, r)); }
    private void check(String name, BooleanSupplier ok) { step(0, () -> { boolean y; String why = ""; try { y = ok.getAsBoolean(); } catch (RuntimeException e) { y = false; why = " " + e; } if (y) passed++; else failed++; System.out.println("[BRIDGE] " + (y ? "PASS " : "FAIL ") + name + (y ? "" : " [" + view() + why + "]")); }); }
    private Optional<UnitView> view() { return person == null ? Optional.empty() : BannerhostApi.get().unit(Bridge.SOLDIER, person); }
    private UnitState state() { return view().map(UnitView::state).orElse(null); }
    private HiredNpc hire(ServerPlayer by, int x, ItemStack what) { return NpcContractItem.hire(level, what, at.offset(x, 0, 0), Owner.of(by)); }
    private void squad(int n) { var u = HostStore.get().foreign.unit(new com.kuroneko87.bannerhost.foreign.Unit.Key(Bridge.SOLDIER, person)); HostStore.get().foreign.assign(u.key, n); }

    @SubscribeEvent public void started(ServerStartedEvent e) {
        server = e.getServer(); level = server.overworld(); at = new BlockPos(8, level.getSharedSpawnPos().getY(), 8); level.setChunkForced(0, 0, true);
        ann = new FakePlayer(level, new GameProfile(new UUID(7, 1), "Ann")); ben = new FakePlayer(level, new GameProfile(new UUID(7, 2), "Ben"));
        step(60, () -> { at = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, at); a = hire(ann, 0, NpcContractItem.of(HiredKind.COMBAT)); b = hire(ann, 3, NpcContractItem.of(HiredKind.WORKER)); }); step(3, () -> person = HiredPeople.personOf(a).orElse(null));
        check("a hired soldier can serve, a worker cannot", () -> BannerhostApi.get().enlist(ann, a) == null && BannerhostApi.get().enlist(ann, b) != null);
        check("nobody else can take him in", () -> { BannerhostApi.get().dismiss(Bridge.SOLDIER, person); boolean no = BannerhostApi.get().enlist(ben, a) != null; return no && BannerhostApi.get().enlist(ann, a) == null; });
        step(0, () -> squad(3)); check("he is on the roster with his person", () -> view().map(v -> v.squad() == 3 && v.owner().equals(ann.getUUID()) && v.person().equals(person) && !v.person().equals(a.getUUID()) && v.state() == UnitState.ACTIVE).orElse(false));
        step(0, () -> contract = a.packUp()); step(3, () -> {}); check("packed up he keeps his place", () -> state() == UnitState.TEMPORARILY_UNAVAILABLE && view().get().squad() == 3);
        step(0, () -> a = hire(ann, 0, contract)); step(3, () -> {}); check("and comes back to it in a new body", () -> state() == UnitState.ACTIVE && view().get().squad() == 3 && view().get().entity().equals(a.getUUID()) && HiredPeople.personOf(a).orElseThrow().equals(person));
        step(0, () -> { copy = NpcContractItem.of(HiredKind.COMBAT); var tag = new net.minecraft.nbt.CompoundTag(); contract = a.packUp(); copy = contract.copy(); }); step(3, () -> { a = hire(ann, 0, contract); c = hire(ann, 3, copy); }); step(25, () -> {});
        check("a copied contract is somebody else", () -> state() == UnitState.ACTIVE && view().get().entity().equals(a.getUUID()) && !HiredPeople.personOf(c).orElseThrow().equals(person) && BannerhostApi.get().unit(c).isEmpty());
        step(0, () -> contract = a.packUp()); step(3, () -> a = hire(ben, 0, contract)); step(25, () -> {}); check("sold, the assignment ends", () -> view().isEmpty() && BannerhostApi.get().unit(a).isEmpty());
        check("the new owner takes him in himself", () -> BannerhostApi.get().enlist(ann, a) != null && BannerhostApi.get().enlist(ben, a) == null && view().get().owner().equals(ben.getUUID()) && view().get().squad() == 0);
        step(0, () -> a.setOwner(Owner.of(ann))); step(25, () -> {}); check("also without a contract, within a second", () -> view().isEmpty());
        step(0, () -> { BannerhostApi.get().enlist(ann, a); squad(2); a.hurt(level.damageSources().genericKill(), 100000); }); step(30, () -> {}); check("fallen he is not here, and not forgotten", () -> state() == UnitState.TEMPORARILY_UNAVAILABLE && view().get().squad() == 2);
        check("nothing of Bannerhost is written into his data", () -> { var t = new net.minecraft.nbt.CompoundTag(); c.saveWithoutId(t); return !t.toString().toLowerCase(Locale.ROOT).contains("bannerhost"); });
        step(0, () -> { System.out.println("[BRIDGE] RESULT " + passed + " passed, " + failed + " failed"); server.halt(false); });
    }
    @SubscribeEvent public void tick(ServerTickEvent.Post e) {
        while (!steps.isEmpty()) {
            if (wait++ < steps.peek().after) return;
            wait = 0; var s = steps.poll();
            try { s.what.run(); } catch (RuntimeException x) { failed++; System.out.println("[BRIDGE] FAIL step threw " + x); x.printStackTrace(); }
        }
    }
}
