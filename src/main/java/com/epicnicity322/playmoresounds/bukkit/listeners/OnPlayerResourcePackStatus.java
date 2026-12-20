/*
 * PlayMoreSounds - A Minecraft plugin that manages and plays sounds.
 * Copyright (C) 2022-2026 Christiano Rangel
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.epicnicity322.playmoresounds.bukkit.listeners;

import com.epicnicity322.playmoresounds.bukkit.PlayMoreSoundsPlugin;
import com.epicnicity322.playmoresounds.core.config.Configurations;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.UUID;

import static com.epicnicity322.playmoresounds.bukkit.PlayMoreSoundsPlugin.lang;
import static com.epicnicity322.playmoresounds.core.PlayMoreSounds.errorHandler;

public final class OnPlayerResourcePackStatus implements Listener {
    private static final @NotNull OnPlayerResourcePackStatus instance = new OnPlayerResourcePackStatus();
    private static boolean loaded = false;
    private static @Nullable HashMap<UUID, Runnable> waitingUntilResourcePackStatus;

    private OnPlayerResourcePackStatus() {
    }

    public static synchronized void load(@NotNull PlayMoreSoundsPlugin plugin) {
        if (Configurations.CONFIG.config().getBoolean("Resource Packs.Request").orElse(false)) {
            if (!loaded) {
                Bukkit.getPluginManager().registerEvents(instance, plugin);
                loaded = true;
            }
        } else {
            if (loaded) {
                HandlerList.unregisterAll(instance);
                loaded = false;
            }
        }
    }

    public static synchronized void waitUntilResourcePackStatus(@NotNull Player player, @NotNull Runnable onAccept) {
        waitUntilResourcePackStatus(player.getUniqueId(), onAccept);
    }

    public static synchronized void waitUntilResourcePackStatus(@NotNull UUID player, @NotNull Runnable onAccept) {
        if (waitingUntilResourcePackStatus == null) {
            waitingUntilResourcePackStatus = new HashMap<>();
        } else {
            Runnable previousOnAccept = waitingUntilResourcePackStatus.get(player);

            if (previousOnAccept != null) {
                Runnable newOnAccept = onAccept;
                onAccept = () -> {
                    previousOnAccept.run();
                    newOnAccept.run();
                };
            }
        }
        waitingUntilResourcePackStatus.put(player, onAccept);
    }

    private static synchronized @Nullable Runnable removeWaiting(UUID player) {
        if (waitingUntilResourcePackStatus == null) return null;

        try {
            return waitingUntilResourcePackStatus.remove(player);
        } finally {
            if (waitingUntilResourcePackStatus.isEmpty()) waitingUntilResourcePackStatus = null;
        }
    }

    @SuppressWarnings("deprecation")
    @EventHandler
    public void onPlayerResourcePackStatus(PlayerResourcePackStatusEvent event) {
        var status = event.getStatus();
        if (status == PlayerResourcePackStatusEvent.Status.ACCEPTED) return;

        Player player = event.getPlayer();
        Runnable runnable = removeWaiting(player.getUniqueId());

        if (runnable != null) {
            try {
                runnable.run();
            } catch (Throwable t) {
                errorHandler().report(t, "Player Status Resource Runnable Error");
            }
        }

        if (status == PlayerResourcePackStatusEvent.Status.SUCCESSFULLY_LOADED) return;

        var config = Configurations.CONFIG.config();
        boolean force = config.getBoolean("Resource Packs.Force.Enabled").orElse(false) && !player.hasPermission("playmoresounds.resourcepacker.force.bypass");

        if (status == PlayerResourcePackStatusEvent.Status.FAILED_DOWNLOAD) {
            if (force && config.getBoolean("Resource Packs.Force.Even If Download Fail").orElse(true)) {
                player.kickPlayer(lang().getColored("Resource Packs.Kick Message.Download Fail"));
            } else {
                lang().sendKey(player, false, "Resource Packs.Failed Notice");
            }
        } else if (force && status == PlayerResourcePackStatusEvent.Status.DECLINED) {
            player.kickPlayer(lang().getColored("Resource Packs.Kick Message.Declined"));
        }
    }
}
