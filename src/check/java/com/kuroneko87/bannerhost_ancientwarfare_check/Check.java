// SPDX-License-Identifier: GPL-3.0-only
package com.kuroneko87.bannerhost_ancientwarfare_check;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Names nothing of the two core mods, so that it starts with versions that are too old as well. */
@Mod("bannerhost_ancientwarfare_check")
public final class Check {
    public Check() {
        if ("idle".equals(System.getProperty("bridge.check"))) NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> { say("PASS the server starts without what the bridge needs"); say("RESULT 1 passed, 0 failed"); e.getServer().halt(false); });
        else new Play();
    }
    static void say(String line) { System.out.println("[BRIDGE] " + line); try { java.nio.file.Files.writeString(java.nio.file.Path.of("results.txt"), line + "\n", java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND); } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); } }
}
