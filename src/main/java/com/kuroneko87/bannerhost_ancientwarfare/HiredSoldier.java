// SPDX-License-Identifier: GPL-3.0-only
package com.kuroneko87.bannerhost_ancientwarfare;

import com.kuroneko87.bannerhost.api.formation.FormationMember;
import com.kuroneko87.bannerhost.api.order.*;
import com.kuroneko87.bannerhost.api.unit.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.shadowmage.ancientwarfare.npc.api.HiredOrders;
import net.shadowmage.ancientwarfare.npc.api.HiredPeople;

import java.util.*;

/**
 * Passes on, and decides nothing. {@link HiredPeople} answers who, whose and where, {@link HiredOrders} takes the orders.
 * How he walks, fights, eats and heals is Ancient Warfare's business.
 */
final class HiredSoldier<T extends PathfinderMob> implements UnitAdapter<T>, PersonSource<T>, Combatant<T>, FormationMember<T> {
    private static final Set<ResourceLocation> GOES = Set.of(MilitaryOrder.FOLLOW, MilitaryOrder.GUARD), FIGHTS = Set.of(MilitaryOrder.FOLLOW, MilitaryOrder.GUARD, MilitaryOrder.ATTACK);
    /** Which order his place belongs to. Gone with the body. An entry that is no longer true does no harm: Ancient Warfare compares the ids. */
    private final Map<T, UUID> has = new WeakHashMap<>();

    @Override public boolean eligible(T s) { return HiredOrders.isSoldier(s) && HiredPeople.personOf(s).isPresent(); }
    @Override public UUID owner(T s) { return HiredPeople.ownerOf(s).orElse(null); }
    @Override public boolean mayCommand(T s, ServerPlayer p, boolean lent) { return HiredPeople.mayCommand(s, p); }

    // ---- orders ----

    @Override public Set<ResourceLocation> orders(T s) { return HiredOrders.canAttack(s) ? FIGHTS : GOES; }
    @Override public OrderStatus offer(T s, MilitaryOrder o) {
        // What a player points at comes before the enemy he has now. A duty lets him finish.
        boolean now = o.urgency() == MilitaryOrder.Urgency.AT_ONCE || o.target() != null && o.urgency() == MilitaryOrder.Urgency.COMMAND;
        var said = HiredOrders.give(s, new HiredOrders.Task(o.id(), o.leader(), o.post(), o.target(), now));
        return switch (said) {
            case ON_IT, OWN_NEEDS_FIRST -> { has.put(s, o.id()); yield status(said); }
            case DONE -> OrderStatus.DONE;
            case REFUSED, OTHER_TASK -> OrderStatus.rejected(say(o.target() != null ? "not_him" : "refused"));
        };
    }
    @Override public OrderStatus check(T s, MilitaryOrder o) { return status(HiredOrders.ask(s, o.id())); }
    private static OrderStatus status(HiredOrders.Answer a) {
        return switch (a) {
            case ON_IT -> OrderStatus.ACTIVE;
            case OWN_NEEDS_FIRST -> OrderStatus.suspended(say("hungry"));
            case DONE -> OrderStatus.DONE;
            case REFUSED -> OrderStatus.failed(say("not_him"));
            case OTHER_TASK -> OrderStatus.revoked(say("other_task"));
        };
    }
    @Override public void release(T s, MilitaryOrder o, Release why) { has.remove(s, o.id()); HiredOrders.end(s, o.id()); }

    // ---- his place in the ranks ----

    @Override public Shape shape(T s) { return new Shape(role(s), 1.5); }
    private Role role(T s) {
        ItemStack main = s.getMainHandItem(), off = s.getOffhandItem();
        if (main.getItem() instanceof ProjectileWeaponItem) return Role.RANGED;
        if (!HiredOrders.canAttack(s)) return Role.CASTER; // a medic stands behind
        if (main.canPerformAction(ItemAbilities.SHIELD_BLOCK) || off.canPerformAction(ItemAbilities.SHIELD_BLOCK)) return Role.SHIELD;
        double[] reach = {0};
        main.forEachModifier(EquipmentSlotGroup.MAINHAND, (a, m) -> { if (a.is(Attributes.ENTITY_INTERACTION_RANGE) && m.operation() == AttributeModifier.Operation.ADD_VALUE) reach[0] += m.amount(); });
        return reach[0] >= 0.75 ? Role.LONG_WEAPON : Role.MELEE;
    }
    @Override public void place(T s, Vec3 at, Vec3 facing, boolean hold) { var id = has.get(s); if (id != null) HiredOrders.place(s, id, at, hold); }
    @Override public void leave(T s) { var id = has.get(s); if (id != null) HiredOrders.place(s, id, null, false); }

    // ---- who and where ----

    @Override public UUID personOf(T s) { return HiredPeople.personOf(s).orElse(null); }
    @SuppressWarnings("unchecked") @Override public T bodyOf(MinecraftServer server, UUID person) { return (T) HiredPeople.find(server, person).orElse(null); }
    @Override public UnitState whereabouts(MinecraftServer server, UUID person) {
        return switch (HiredPeople.whereabouts(server, person)) {
            case LOADED, ASLEEP -> UnitState.UNLOADED;
            case PACKED -> UnitState.PACKED;
            case FALLEN -> UnitState.AWAITING_REVIVAL;
            case DEAD -> UnitState.PERMANENTLY_DEAD;
            case UNKNOWN -> UnitState.TEMPORARILY_UNAVAILABLE;
        };
    }

    @Override public LivingEntity target(T s) { return s.getTarget(); }

    private static Component say(String what) { return Component.translatable("bannerhost_ancientwarfare." + what); }
}
