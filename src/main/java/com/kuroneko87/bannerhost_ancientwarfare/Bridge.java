// SPDX-License-Identifier: GPL-3.0-only
package com.kuroneko87.bannerhost_ancientwarfare;

import com.kuroneko87.bannerhost.api.RegisterUnitsEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.LoggerFactory;

/** Between two mods that do not know each other. Uses nothing but the public classes of both, and saves nothing of its own. */
@Mod(Bridge.ID)
public final class Bridge {
    public static final String ID = "bannerhost_ancientwarfare";
    /** Saved in worlds by Bannerhost. Never changes. */
    public static final ResourceLocation SOLDIER = ResourceLocation.fromNamespaceAndPath(ID, "soldier");
    private static final ResourceLocation HIRED = ResourceLocation.fromNamespaceAndPath("ancientwarfarenpc", "aw_npc_combat");

    public Bridge(IEventBus bus) { bus.addListener(Bridge::register); }

    @SuppressWarnings("unchecked")
    private static void register(RegisterUnitsEvent e) {
        var type = (EntityType<? extends PathfinderMob>) BuiltInRegistries.ENTITY_TYPE.getOptional(HIRED).orElse(null);
        if (type == null) { LoggerFactory.getLogger(ID).error("This Ancient Warfare has no {}. The bridge does nothing.", HIRED); return; }
        soldiers(e, type);
    }
    private static <T extends PathfinderMob> void soldiers(RegisterUnitsEvent e, EntityType<T> type) { var a = new HiredSoldier<T>(); e.unit(SOLDIER, type, a).person(a).combat(a); }
}
