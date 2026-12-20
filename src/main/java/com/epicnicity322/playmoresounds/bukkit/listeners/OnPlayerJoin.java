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

import com.epicnicity322.epicpluginlib.bukkit.reflection.ReflectionUtil;
import com.epicnicity322.epicpluginlib.core.logger.ConsoleLogger;
import com.epicnicity322.playmoresounds.bukkit.region.RegionManager;
import com.epicnicity322.playmoresounds.bukkit.region.SoundRegion;
import com.epicnicity322.playmoresounds.bukkit.region.events.RegionEnterEvent;
import com.epicnicity322.playmoresounds.bukkit.sound.PlayableRichSound;
import com.epicnicity322.playmoresounds.bukkit.util.UpdateManager;
import com.epicnicity322.playmoresounds.core.config.Configurations;
import com.google.common.io.BaseEncoding;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.Nullable;

import static com.epicnicity322.playmoresounds.bukkit.PlayMoreSoundsPlugin.lang;
import static com.epicnicity322.playmoresounds.core.PlayMoreSounds.logger;
import static com.epicnicity322.playmoresounds.core.PlayMoreSounds.taskFactory;

public final class OnPlayerJoin implements Listener {
    // 1.17 does not have this method.
    private static final boolean hasCustomResourcePackPrompt = ReflectionUtil.getMethod(Player.class, "setResourcePack", String.class, byte[].class, String.class) != null;
    private static @Nullable PlayableRichSound firstJoin;
    private static @Nullable PlayableRichSound joinServer;
    private static boolean resourcePack = false;
    private static byte[] resourcePackHash;

    public static void load() {
        var config = Configurations.CONFIG.config();
        var sounds = Configurations.SOUNDS.config();
        firstJoin = PMSListener.getRichSound(sounds.getConfigurationSection("First Join"));
        joinServer = PMSListener.getRichSound(sounds.getConfigurationSection("Join Server"));
        resourcePack = config.getBoolean("Resource Packs.Request").orElse(false);

        if (resourcePack && !config.getString("Resource Packs.URL").orElse("").isEmpty()) {
            String hexadecimalHash = config.getString("Resource Packs.Hash").orElse("");

            if (hexadecimalHash.isBlank()) {
                resourcePackHash = null;
                logger().log("The provided resource pack hash is invalid.", ConsoleLogger.Level.WARN);
            } else {
                try {
                    resourcePackHash = BaseEncoding.base16().decode(hexadecimalHash);
                    if (resourcePackHash.length != 20) {
                        resourcePackHash = null;
                        logger().log("The provided resource pack hash is not 20 bytes long.", ConsoleLogger.Level.WARN);
                    }
                } catch (IllegalArgumentException e) {
                    resourcePackHash = null;
                    logger().log("The provided resource pack hash is invalid.", ConsoleLogger.Level.WARN);
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var location = player.getLocation();

        // Playing join sound
        if (player.hasPlayedBefore()) {
            if (joinServer != null) joinServer.play(player);
        } else if (firstJoin != null) firstJoin.play(player);

        // Send update available message.
        if (UpdateManager.updateAvailable() != null && player.hasPermission("playmoresounds.update.joinmessage"))
            lang().send(player, false, "&2* &aPlayMoreSounds has a new update available!\n&2* &aDownload it using &7&n/pms update download&a command.");

        var config = Configurations.CONFIG.config();

        // Calling region enter event.
        for (SoundRegion region : RegionManager.getRegions()) {
            if (!region.isInside(location)) continue;

            var regionEnterEvent = new RegionEnterEvent(region, player, location, location);

            // Checking if event should be played only when player accepts resource pack.
            if (resourcePack) {
                OnPlayerResourcePackStatus.waitUntilResourcePackStatus(player, () -> Bukkit.getPluginManager().callEvent(regionEnterEvent));
            } else {
                Bukkit.getPluginManager().callEvent(regionEnterEvent);
            }
        }

        // Calling biome enter event.
        String biome = location.getBlock().getBiome().name();
        String world = location.getWorld().getName();
        var biomesConfig = Configurations.BIOMES.config();

        if (biomesConfig.getBoolean(world + "." + biome + ".Enter.Enabled").orElse(false) || biomesConfig.getBoolean(world + "." + biome + ".Loop.Enabled").orElse(false)) {
            // Checking if event should be played only when player accepts resource pack.
            if (resourcePack) {
                OnPlayerResourcePackStatus.waitUntilResourcePackStatus(player, () -> OnPlayerMove.checkBiomeEnterLeaveSounds(null, player, location, location, false));
            } else {
                OnPlayerMove.checkBiomeEnterLeaveSounds(null, player, location, location, false);
            }
        }

        String url = config.getString("Resource Packs.URL").orElse("");

        // Setting the player's resource pack.
        if (resourcePack && !url.isEmpty()) taskFactory().entity().delayed(player, 3, t -> {
            if (hasCustomResourcePackPrompt) {
                player.setResourcePack(url, resourcePackHash, lang().getColored("Resource Packs.Request Message"));
            } else {
                player.setResourcePack(url, resourcePackHash);
            }
        }, null);
    }
}
