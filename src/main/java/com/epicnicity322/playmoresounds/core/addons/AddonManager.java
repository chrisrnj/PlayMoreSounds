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

package com.epicnicity322.playmoresounds.core.addons;

import com.epicnicity322.epicpluginlib.core.logger.ConsoleLogger;
import com.epicnicity322.playmoresounds.core.PlayMoreSoundsVersion;
import com.epicnicity322.playmoresounds.core.addons.exceptions.InvalidAddonException;
import com.epicnicity322.playmoresounds.core.config.Configurations;
import com.epicnicity322.playmoresounds.core.util.LoadableHashSet;
import com.epicnicity322.playmoresounds.core.util.PMSHelper;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;

import static com.epicnicity322.playmoresounds.core.PlayMoreSounds.errorHandler;
import static com.epicnicity322.playmoresounds.core.PlayMoreSounds.logger;

public class AddonManager {
    static final @NotNull LinkedHashSet<AddonClassLoader> addonClassLoaders = new LinkedHashSet<>();
    private final @NotNull LoadableHashSet<String> serverPlugins;

    public AddonManager(@NotNull LoadableHashSet<String> serverPlugins) {
        this.serverPlugins = serverPlugins;
    }

    /**
     * Gets all proper addon jars from Addons folder and loads their classes on PMSAddon Runner thread. Addons can only be registered once.
     *
     * @throws IOException                   If it was not possible to read Addons folder.
     * @throws UnsupportedOperationException If addons were already registered.
     * @throws IllegalStateException         If the server has not registered all plugins yet.
     */
    public void registerAddons() throws IOException {
        synchronized (addonClassLoaders) {
            if (!addonClassLoaders.isEmpty())
                throw new UnsupportedOperationException("Addons were already registered.");
        }

        if (!serverPlugins.isLoaded())
            throw new IllegalStateException("Can not register addons if the server has not registered all plugins yet.");

        Path addonsFolder = Configurations.DATA_FOLDER.resolve("Addons");

        if (Files.notExists(addonsFolder)) Files.createDirectories(addonsFolder);

        var addons = new ArrayList<AddonDescription>();
        var addonNames = new HashSet<String>();

        // Parsing and getting addon descriptions.
        try (var fileStream = Files.list(addonsFolder)) {
            fileStream.filter(file -> file.getFileName().toString().endsWith(".jar")).forEach(jar -> {
                try {
                    var description = new AddonDescription(jar);
                    String name = description.getName();

                    // Checking if an addon with the same name was registered before.
                    if (addonNames.contains(name)) {
                        logger().log("&eTwo or more addons named '" + name + "' were found, only registering one of them.", ConsoleLogger.Level.WARN);
                        return;
                    }

                    var fixedName = name.toLowerCase().contains("addon") ? name : name + " addon";

                    // Checking if addon api-version is compatible.
                    if (description.getApiVersion().compareTo(PlayMoreSoundsVersion.VERSION) > 0) {
                        logger().log("&c" + fixedName + " was made for PlayMoreSounds v" + description.getApiVersion() + ". You are currently on " + PlayMoreSoundsVersion.VERSION_STRING + ".", ConsoleLogger.Level.WARN);
                        return;
                    }
                    // Checking if server has the required plugins by this addon.
                    if (!serverPlugins.containsAll(description.getRequiredPlugins())) {
                        logger().log("&c" + fixedName + " could not be loaded because it depends on the plugin" + PMSHelper.correctNounNumber(": ", "s: ", description.getRequiredPlugins().size()) + description.getRequiredPlugins(), ConsoleLogger.Level.WARN);
                        return;
                    }

                    addonNames.add(name);
                    addons.add(description);
                } catch (InvalidAddonException e) {
                    logger().log("&c" + e.getMessage(), ConsoleLogger.Level.WARN);
                } catch (Exception e) {
                    logger().log("&cException while registering the addon '" + jar.getFileName() + "&e': " + e.getMessage(), ConsoleLogger.Level.WARN);
                    errorHandler().handle(e, "Path: " + jar.toAbsolutePath() + "\nRegister as addon exception:");
                }
            });
        }

        // Removing addons that are missing dependencies.
        addons.removeIf(description -> {
            if (!addonNames.containsAll(description.getRequiredAddons())) {
                var name = description.getName();
                logger().log("&c" + (name.toLowerCase().contains("addon") ? name : name + " addon") + " could not be loaded because it depends on the other " + PMSHelper.correctNounNumber("addon: ", "addons: ", description.getRequiredAddons().size()) + description.getRequiredAddons(), ConsoleLogger.Level.WARN);
                addonNames.remove(description.getName());
                return true;
            }

            return false;
        });

        // Ensuring addons are ordered to be loaded after its dependencies.
        try {
            AddonUtil.sortInTopologicalOrder(addons);
        } catch (StackOverflowError e) {
            logger().log("&cAddons could not be registered because there are two or more addons with circular dependencies, aka addons that say they depend on each other.", ConsoleLogger.Level.ERROR);
            logger().log("&cThis is probably due to a third party addon, try deleting the last addon you installed and restart your server.", ConsoleLogger.Level.ERROR);
            return;
        }

        // Instantiating addons main class.
        addons.forEach(description -> {
            var name = description.getName();

            try {
                synchronized (addonClassLoaders) {
                    addonClassLoaders.add(new AddonClassLoader(description.jar, description));
                }
            } catch (InvalidAddonException e) {
                logger().log("&c" + e.getMessage(), ConsoleLogger.Level.WARN);
            } catch (Throwable t) {
                logger().log("&cException while initializing " + (name.toLowerCase().contains("addon") ? name : name + " addon") + ". Please contact the addon " + PMSHelper.correctNounNumber("author: ", "authors: ", description.getAuthors().size()) + description.getAuthors(), ConsoleLogger.Level.ERROR);
                errorHandler().handle(t, "Addon Author(s): " + description.getAuthors() + "\nPath: " + description.jar.toAbsolutePath() + "\nInstantiate main class exception:");
            }
        });
    }

    /**
     * Starts unloaded addons that have the specified start time on PMSAddon Runner thread.
     *
     * @param startTime The start time to start the addons.
     */
    public void startAddons(@NotNull StartTime startTime) {
        synchronized (addonClassLoaders) {
            if (addonClassLoaders.isEmpty()) return;
        }

        for (var addon : getAddons())
            if (addon.getDescription().getStartTime() == startTime && !addon.started && !addon.stopped)
                callOnStart(addon);
    }

    /**
     * Starts the specified addon on the main thread if it was not started yet.
     *
     * @param addon The addon to start.
     */
    public void startAddon(@NotNull PMSAddon addon) {
        if (!addon.started && !addon.stopped) callOnStart(addon);
    }

    private void callOnStart(@NotNull PMSAddon addon) {
        var name = addon.getDescription().getName();

        logger().log("&eStarting " + name + " v" + addon.getDescription().getVersion() + (name.toLowerCase().contains("addon") ? "." : " addon."));

        try {
            addon.onStart();
            addon.started = true;
            addon.loaded = true;
            AddonEventManager.callLoadUnloadEvent(addon);
        } catch (Throwable t) {
            logger().log("&cException while starting the addon '" + name + "': " + t.getMessage(), ConsoleLogger.Level.ERROR);
            errorHandler().handle(t, "Addon Author(s): " + addon.getDescription().getAuthors() + "\nPath: " + addon.getJar().toAbsolutePath() + "\nStart addon exception:");
        }
    }

    /**
     * Stops all registered addons.
     */
    public void stopAddons() {
        synchronized (addonClassLoaders) {
            if (addonClassLoaders.isEmpty()) return;
        }

        for (PMSAddon addon : getAddons())
            if (addon.started && !addon.stopped) callOnStop(addon);

        AddonClassLoader.clearCaches();
    }

    /**
     * Stops the specified addon if it was not stopped yet.
     */
    public void stopAddon(@NotNull PMSAddon addon) {
        if (addon.started && !addon.stopped) {
            callOnStop(addon);
            AddonClassLoader.clearCaches(addon.getClassLoader());
        }
    }

    private void callOnStop(@NotNull PMSAddon addon) {
        var name = addon.getDescription().getName();

        logger().log("&eStopping " + name + " v" + addon.getDescription().getVersion() + (name.toLowerCase().contains("addon") ? "." : " addon."));

        try {
            addon.onStop();
            addon.stopped = true;
        } catch (Throwable t) {
            logger().log("&cException while stopping the addon '" + name + "': " + t.getMessage(), ConsoleLogger.Level.ERROR);
            errorHandler().handle(t, "Addon Author(s): " + addon.getDescription().getAuthors() + "\nPath: " + addon.getJar().toAbsolutePath() + "\nStop addon exception:");
            return;
        }

        try {
            addon.getClassLoader().close();
            addon.loaded = false;
            AddonEventManager.callLoadUnloadEvent(addon);
        } catch (IOException e) {
            logger().log("&cUnable to close '" + addon + "' class loader, addon is still loaded.", ConsoleLogger.Level.ERROR);
            errorHandler().handle(e, "Addon Author(s): " + addon.getDescription().getAuthors() + "\nPath: " + addon.getJar().toAbsolutePath() + "\nAddonClassLoader close exception:");
        }
    }

    /**
     * @return An immutable set with all registered addons, in load order.
     */
    public @NotNull HashSet<PMSAddon> getAddons() {
        synchronized (addonClassLoaders) {
            var pmsAddons = new LinkedHashSet<PMSAddon>();

            for (AddonClassLoader loader : addonClassLoaders) {
                pmsAddons.add(loader.getAddon());
            }

            return pmsAddons;
        }
    }
}
