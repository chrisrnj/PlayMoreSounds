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

package com.epicnicity322.playmoresounds.bukkit.util;

import com.epicnicity322.epicpluginlib.bukkit.reflection.ReflectionUtil;
import com.epicnicity322.epicpluginlib.core.logger.ErrorReport;
import com.epicnicity322.playmoresounds.bukkit.PlayMoreSoundsPlugin;
import com.epicnicity322.playmoresounds.bukkit.listeners.*;
import com.epicnicity322.playmoresounds.bukkit.sound.PlayableSound;
import com.epicnicity322.playmoresounds.core.util.PMSHelper;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static com.epicnicity322.playmoresounds.core.PlayMoreSounds.errorHandler;
import static com.epicnicity322.playmoresounds.core.PlayMoreSounds.logger;

public final class ListenerRegister {
    /**
     * Scary sounds of Halloween event.
     */
    private static final @NotNull List<String> scarySounds = Arrays.asList("ENTITY_GHAST_AMBIENT", "ENTITY_GHAST_HURT",
            "ENTITY_ENDER_DRAGON_GROWL", "ENTITY_ENDERMAN_SCREAM", "ENTITY_GHAST_SCREAM");
    private final @NotNull HashSet<PMSListener> listeners = HashSet.newHashSet(26);

    public ListenerRegister(@NotNull PlayMoreSoundsPlugin plugin) {
        listeners.add(new OnAsyncPlayerChat(plugin));
        listeners.add(new OnCraftItem(plugin));
        listeners.add(new OnEntityDamageByEntity(plugin));
        listeners.add(new OnFurnaceExtract(plugin));
        listeners.add(new OnInventoryClick(plugin));
        listeners.add(new OnInventoryClose(plugin));
        listeners.add(new OnPlayerAnimation(plugin));
        listeners.add(new OnPlayerBedEnter(plugin));
        listeners.add(new OnPlayerBedLeave(plugin));
        listeners.add(new OnPlayerCommandPreprocess(plugin));
        listeners.add(new OnPlayerDeath(plugin));
        listeners.add(new OnPlayerDropItem(plugin));
        listeners.add(new OnPlayerEditBook(plugin));
        listeners.add(new OnPlayerGameModeChange(plugin));
        listeners.add(new OnPlayerItemHeld(plugin));
        listeners.add(new OnPlayerKick(plugin));
        listeners.add(new OnPlayerLevelChange(plugin));
        listeners.add(new OnPlayerRespawn(plugin));
        listeners.add(new OnPlayerSwapHandItems(plugin));
        listeners.add(new OnPlayerToggleFlight(plugin));
        listeners.add(new OnPlayerToggleSneak(plugin));
        listeners.add(new OnPortalCreate(plugin));
        listeners.add(new OnRegionEnterLeave(plugin));
        listeners.add(new OnWeatherChange(plugin));

        // Jump events are only available on PaperMC.
        if (ReflectionUtil.getClass("com.destroystokyo.paper.event.player.PlayerJumpEvent") != null)
            listeners.add(new OnPlayerJump(plugin));
        if (ReflectionUtil.getClass("com.destroystokyo.paper.event.entity.EntityJumpEvent") != null)
            listeners.add(new OnEntityJump(plugin));
    }

    /**
     * Adds a listener to the list of listeners to be loaded on {@link #loadListeners()}.
     *
     * @param listener The listener to add to be registered.
     */
    public void addListener(@NotNull PMSListener listener) {
        listeners.add(listener);
    }

    /**
     * Removes a listener from the list of listeners to be loaded on {@link #loadListeners()}.
     *
     * @param listener The listener to remove.
     */
    public void removeListener(@NotNull PMSListener listener) {
        listeners.remove(listener);
    }

    /**
     * @return A set with all the listeners that are being loaded on {@link #loadListeners()}.
     */
    public @NotNull Set<PMSListener> getListeners() {
        return Collections.unmodifiableSet(listeners);
    }

    /**
     * Registers all sound listeners.
     *
     * @return The amount of listeners that were loaded.
     */
    public int loadListeners() {
        int loadedListeners = 0;
        boolean halloween = PMSHelper.halloweenEvent();
        ErrorReport report = errorHandler();

        for (PMSListener listener : listeners) {
            try {
                listener.load();

                if (halloween && listener.getRichSound() != null && !listener.getName().equals("Change Held Item")) {
                    Random random = new Random();
                    for (PlayableSound sound : listener.getRichSound().getChildSounds()) {
                        sound.setSound(scarySounds.get(random.nextInt(scarySounds.size() - 1)));
                        sound.setPitch(1);
                        sound.setVolume(10);
                    }
                }

                if (listener.isLoaded())
                    ++loadedListeners;
            } catch (Exception ex) {
                logger().log("&cCould not load the listener " + listener.getName() + ".");
                report = report.handle(ex, listener.getName() + " listener load exception:");
            }
        }

        return loadedListeners;
    }
}
