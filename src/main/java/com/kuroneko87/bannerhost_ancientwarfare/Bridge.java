// SPDX-License-Identifier: GPL-3.0-only
package com.kuroneko87.bannerhost_ancientwarfare;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Between two mods that do not know each other. Uses nothing but the public classes of both, and saves nothing of its own.
 * If one of them is too old to have these classes, the bridge says so and does nothing. It never keeps a game from starting.
 */
@Mod(Bridge.ID)
public final class Bridge {
    public static final String ID = "bannerhost_ancientwarfare";
    static final Logger LOG = LoggerFactory.getLogger(ID);

    public Bridge(IEventBus bus) {
        if (!has("com.kuroneko87.bannerhost.api.RegisterUnitsEvent")) LOG.error("This Bannerhost has no public interface for units of other mods. The bridge does nothing.");
        else if (!has("net.shadowmage.ancientwarfare.npc.api.HiredPeople")) LOG.error("This Ancient Warfare does not say who its hired people are. The bridge does nothing.");
        else Registration.begin(bus);
    }
    private static boolean has(String name) { try { Class.forName(name, false, Bridge.class.getClassLoader()); return true; } catch (ClassNotFoundException e) { return false; } }
}
