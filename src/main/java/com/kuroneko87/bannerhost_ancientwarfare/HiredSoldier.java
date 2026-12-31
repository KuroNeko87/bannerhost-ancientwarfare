// SPDX-License-Identifier: GPL-3.0-only
package com.kuroneko87.bannerhost_ancientwarfare;

import com.kuroneko87.bannerhost.api.order.*;
import com.kuroneko87.bannerhost.api.unit.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.shadowmage.ancientwarfare.npc.api.HiredPeople;

import java.util.Set;
import java.util.UUID;

/**
 * Who, whose and where: {@link HiredPeople} answers. What he does for Bannerhost: nothing yet, because Ancient Warfare has no public place
 * for orders from outside. Until it has, he stands on the roster, keeps his squad through packing and revival, and obeys his baton alone.
 */
final class HiredSoldier<T extends PathfinderMob> implements UnitAdapter<T>, PersonSource<T>, Combatant<T> {
    @Override public boolean eligible(T s) { return HiredPeople.personOf(s).isPresent(); }
    @Override public UUID owner(T s) { return HiredPeople.ownerOf(s).orElse(null); }
    @Override public boolean mayCommand(T s, ServerPlayer p, boolean lent) { return HiredPeople.mayCommand(s, p); }

    @Override public Set<ResourceLocation> orders(T s) { return Set.of(); }
    @Override public OrderStatus offer(T s, MilitaryOrder o) { return OrderStatus.rejected(Component.translatable("bannerhost_ancientwarfare.no_orders")); }
    @Override public OrderStatus check(T s, MilitaryOrder o) { return OrderStatus.revoked(Component.translatable("bannerhost_ancientwarfare.no_orders")); }
    @Override public void release(T s, MilitaryOrder o, Release why) {}

    @Override public UUID personOf(T s) { return HiredPeople.personOf(s).orElse(null); }
    @SuppressWarnings("unchecked") @Override public T bodyOf(MinecraftServer server, UUID person) { return (T) HiredPeople.find(server, person).orElse(null); }
    // Ancient Warfare does not say yet whether somebody is packed up, fallen or lost. "Not here" is right in every case, and nothing is forgotten.

    @Override public LivingEntity target(T s) { return s.getTarget(); }
}
