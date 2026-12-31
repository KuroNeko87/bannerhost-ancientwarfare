// SPDX-License-Identifier: GPL-3.0-only
package com.kuroneko87.bannerhost_ancientwarfare;

import com.kuroneko87.bannerhost.api.BannerhostApi;
import com.kuroneko87.bannerhost.api.diplomacy.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.shadowmage.ancientwarfare.core.access.*;
import net.shadowmage.ancientwarfare.npc.api.HiredPeople;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * What Ancient Warfare knows about its hired people of every trade, told to Bannerhost: whose they are, whether two players belong together, and whether
 * the land allows fights between players.
 */
final class Belonging implements AllegianceProvider {
    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Bridge.ID, "hired_people");

    @Override public boolean speaksFor(EntityType<?> type) { var id = EntityType.getKey(type); return id.getNamespace().equals("ancientwarfarenpc") && id.getPath().startsWith("aw_npc_"); }

    @Override @Nullable public UUID serves(Entity e) { return HiredPeople.ownerOf(e).orElse(null); }

    /** One's own are known through the owner. This is about teams and allies. */
    @Override @Nullable public Relationship relationship(Entity from, Entity to) {
        UUID a = player(from), b = player(to);
        if (a == null || b == null || a.equals(b) || !(from.level() instanceof ServerLevel level)) return null;
        return switch (Access.relation(level.getServer(), named(level.getServer(), a), named(level.getServer(), b))) {
            case SAME, TEAM, ALLY -> Relationship.ALLY;
            case UNKNOWN -> Relationship.NEUTRAL; // never a reason to attack
            case NONE -> null;
        };
    }

    /** Fights between the people of two players only where the server and the land allow fights between players. The same rule as among Ancient Warfare's own. */
    @Override public boolean forbidsHarm(Entity from, Entity to) {
        UUID a = player(from), b = player(to);
        return a != null && b != null && !a.equals(b) && to.level() instanceof ServerLevel level && !Access.allows(level, to.blockPosition(), named(level.getServer(), a), Access.Action.FIGHT_PLAYERS);
    }

    @Nullable private static UUID player(Entity e) { return HiredPeople.ownerOf(e).or(() -> BannerhostApi.get().serves(e)).orElse(null); }
    /** Minecraft's own teams know names only. */
    private static Owner named(MinecraftServer server, UUID id) {
        var here = server.getPlayerList().getPlayer(id);
        if (here != null) return Owner.of(here);
        var known = server.getProfileCache() == null ? null : server.getProfileCache().get(id).orElse(null);
        return new Owner(id, known == null ? "" : known.getName());
    }
}
