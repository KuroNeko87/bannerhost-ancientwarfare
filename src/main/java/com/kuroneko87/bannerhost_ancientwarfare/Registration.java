// SPDX-License-Identifier: GPL-3.0-only
package com.kuroneko87.bannerhost_ancientwarfare;

import com.kuroneko87.bannerhost.api.RegisterUnitsEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.neoforged.bus.api.IEventBus;

/** Loaded only when both mods have what it names. */
public final class Registration {
    private Registration() {}
    /** Saved in worlds by Bannerhost. Never changes. */
    public static final ResourceLocation SOLDIER = ResourceLocation.fromNamespaceAndPath(Bridge.ID, "soldier");
    private static final ResourceLocation HIRED = ResourceLocation.fromNamespaceAndPath("ancientwarfarenpc", "aw_npc_combat");

    static void begin(IEventBus bus) { bus.addListener(Registration::register); }

    @SuppressWarnings("unchecked")
    private static void register(RegisterUnitsEvent e) {
        var type = (EntityType<? extends PathfinderMob>) BuiltInRegistries.ENTITY_TYPE.getOptional(HIRED).orElse(null);
        if (type == null) Bridge.LOG.error("This Ancient Warfare has no {}. The bridge does nothing.", HIRED); else { soldiers(e, type); e.allegiance(Belonging.ID, new Belonging()); }
    }
    private static <T extends PathfinderMob> void soldiers(RegisterUnitsEvent e, EntityType<T> type) { var a = new HiredSoldier<T>(); e.unit(SOLDIER, type, a).person(a).combat(a).formation(a); }
}
