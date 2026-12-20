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

package com.epicnicity322.playmoresounds.bukkit;

import com.epicnicity322.epicpluginlib.bukkit.lang.MessageSender;
import com.epicnicity322.epicpluginlib.bukkit.logger.Logger;
import com.epicnicity322.epicpluginlib.core.EpicPluginLib;
import com.epicnicity322.epicpluginlib.core.config.ConfigurationHolder;
import com.epicnicity322.epicpluginlib.core.logger.ConsoleLogger;
import com.epicnicity322.epicpluginlib.core.logger.ErrorReport;
import com.epicnicity322.epicpluginlib.core.util.PathUtils;
import com.epicnicity322.playmoresounds.bukkit.command.CommandLoader;
import com.epicnicity322.playmoresounds.bukkit.command.subcommands.AddonsSubCommand;
import com.epicnicity322.playmoresounds.bukkit.command.subcommands.EditorSubCommand;
import com.epicnicity322.playmoresounds.bukkit.command.subcommands.ListSubCommand;
import com.epicnicity322.playmoresounds.bukkit.gui.inventories.EditorInventory;
import com.epicnicity322.playmoresounds.bukkit.gui.inventories.ListInventory;
import com.epicnicity322.playmoresounds.bukkit.listeners.*;
import com.epicnicity322.playmoresounds.bukkit.region.RegionManager;
import com.epicnicity322.playmoresounds.bukkit.sound.SoundManager;
import com.epicnicity322.playmoresounds.bukkit.util.ListenerRegister;
import com.epicnicity322.playmoresounds.bukkit.util.UpdateManager;
import com.epicnicity322.playmoresounds.core.PlayMoreSounds;
import com.epicnicity322.playmoresounds.core.addons.AddonManager;
import com.epicnicity322.playmoresounds.core.addons.PMSAddon;
import com.epicnicity322.playmoresounds.core.addons.StartTime;
import com.epicnicity322.playmoresounds.core.config.Configurations;
import com.epicnicity322.playmoresounds.core.sound.SoundType;
import com.epicnicity322.playmoresounds.core.util.LoadableHashSet;
import com.epicnicity322.playmoresounds.core.util.PMSHelper;
import com.epicnicity322.yamlhandler.YamlConfigurationLoader;
import org.apache.maven.artifact.versioning.ComparableVersion;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.AdvancedPie;
import org.bstats.charts.SimplePie;
import org.bukkit.Bukkit;
import org.bukkit.plugin.UnknownDependencyException;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import static com.epicnicity322.playmoresounds.core.PlayMoreSounds.errorHandler;
import static com.epicnicity322.playmoresounds.core.PlayMoreSounds.logger;

public final class PlayMoreSoundsPlugin extends JavaPlugin {
    private static final @NotNull MessageSender lang = new MessageSender(() -> Configurations.CONFIG.config().getString("Language").orElse("EN_US"), Configurations.LANGUAGE_EN_US.defaultConfig());
    private static final @NotNull LoadableHashSet<String> serverPlugins = new LoadableHashSet<>();
    private static final @NotNull AddonManager addonManager = new AddonManager(serverPlugins);
    private static @Nullable PlayMoreSoundsPlugin instance;
    private static boolean enabled = false;
    private static boolean disabled = false;

    static {
        lang.addLanguage("EN_US", Configurations.LANGUAGE_EN_US);
        lang.addLanguage("ES_LA", Configurations.LANGUAGE_ES_LA);
        lang.addLanguage("PT_BR", Configurations.LANGUAGE_PT_BR);
        lang.addLanguage("ZH_CN", Configurations.LANGUAGE_ZH_CN);
    }

    private final @NotNull ListenerRegister listenerRegister = new ListenerRegister(this);
    private final @NotNull CommandLoader commandLoader = new CommandLoader(this);
    private final @NotNull SoundManager soundManager = new SoundManager(this);

    public PlayMoreSoundsPlugin() {
        // Checking if EpicPluginLib is outdated.
        if (EpicPluginLib.VERSION.compareTo(new ComparableVersion("3.1")) < 0) {
            throw new UnknownDependencyException("You are running an outdated version of EpicPluginLib, make sure you are using 3.1 or newer.");
        }

        instance = this;
        PlayMoreSounds.setLogger(new Logger(PMSHelper.isChristmas() ? "&f[&4PlayMoreSounds&f]&7 " : "&6[&9PlayMoreSounds&6]&e ", getLogger()));
        PlayMoreSounds.setLang(lang);
    }

    /**
     * @return PlayMoreSounds' {@link MessageSender} containing every message from language files.
     */
    public static @NotNull MessageSender lang() {
        return lang;
    }

    /**
     * Gets the addon manager for this platform.
     *
     * @return The addon manager.
     */
    public static @NotNull AddonManager addonManager() {
        return addonManager;
    }

    public static ListenerRegister listenerRegister() {
        return instance == null ? null : instance.listenerRegister;
    }

    public static CommandLoader commandLoader() {
        return instance == null ? null : instance.commandLoader;
    }

    public static SoundManager soundManager() {
        return instance == null ? null : instance.soundManager;
    }

    private static boolean loadConfigurations() {
        Map<ConfigurationHolder, Exception> exceptions = Configurations.manager().loadConfigurations();
        ErrorReport report = errorHandler();

        for (Map.Entry<ConfigurationHolder, Exception> entry : exceptions.entrySet()) {
            logger().log("Unable to load " + entry.getKey().path().getFileName() + " configuration.", ConsoleLogger.Level.ERROR);
            report = report.handle(entry.getValue(), "Configuration: " + entry.getKey().path() + "\nConfig load error:");
        }

        return exceptions.isEmpty();
    }

    public static boolean reload() {
        if (instance == null) throw new IllegalStateException("PlayMoreSounds is not loaded.");

        if (!loadConfigurations()) return false;

        RegionManager.saveAndUpdate();
        EditorInventory.clearCaches();
        ListInventory.load();

        // Listeners
        OnPlayerJoin.load();
        OnPlayerQuit.load();
        OnPlayerTeleport.load();
        OnPlayerResourcePackStatus.load(instance);
        instance.listenerRegister.loadListeners();
        WorldTimeListener.load();

        EditorSubCommand.load();
        ListSubCommand.load();
        UpdateManager.loadUpdater();

        return true;
    }

    public static @NotNull Path jarFile() {
        assert instance != null;
        return instance.getFile().toPath();
    }

    @Override
    public synchronized void onEnable() {
        if (enabled) {
            logger().log("onEnable was called even though PlayMoreSounds is already enabled!", ConsoleLogger.Level.ERROR);
            return;
        }

        boolean success = false;

        try {
            // Loading and registering addons:
            for (var plugin : Bukkit.getPluginManager().getPlugins()) {
                serverPlugins.add(plugin.getName());
            }

            serverPlugins.setLoaded(true);

            try {
                addonManager.registerAddons();
            } catch (UnsupportedOperationException ignored) {
                // Only thrown if addons were registered before, which is irrelevant.
            } catch (IOException ex) {
                logger().log("&cFailed to register addons.");
                errorHandler().handle(ex, "Addon registration error:");
            }

            addonManager.startAddons(StartTime.BEFORE_CONFIGURATIONS);

            if (loadConfigurations()) {
                logger().log("&6-> &eConfigurations loaded.");
            } else {
                logger().log("&6-> &4PlayMoreSounds enable was aborted because it failed to load configurations. Please check for any error log files in PlayMoreSounds' data folder.", ConsoleLogger.Level.ERROR);
                return;
            }

            RegionManager.saveAndUpdate();
            RegionManager.loadAutoSave();

            addonManager.startAddons(StartTime.BEFORE_LISTENERS);

            // Registering all listeners:
            var pm = Bukkit.getPluginManager();

            OnPlayerResourcePackStatus.load(this);
            // Registering region wand tool listener.
            pm.registerEvents(new OnPlayerInteract(), this);
            // Registering region enter event caller.
            OnPlayerJoin.load();
            pm.registerEvents(new OnPlayerJoin(), this);
            // Registering region enter and leave event caller.
            pm.registerEvents(new OnPlayerMove(), this);
            // Registering region leave event caller.
            OnPlayerQuit.load();
            pm.registerEvents(new OnPlayerQuit(), this);
            // Registering region enter and leave event caller.
            OnPlayerTeleport.load();
            pm.registerEvents(new OnPlayerTeleport(this), this);
            // TimeTrigger checks itself it does need to load or not on load method.
            WorldTimeListener.load();

            logger().log("&6-> &e" + listenerRegister.loadListeners() + " listeners loaded.");

            addonManager.startAddons(StartTime.BEFORE_COMMANDS);
            ListSubCommand.load();
            commandLoader.loadCommands(this);
            logger().log("&6-> &eCommands loaded.");
            success = true;
        } catch (Throwable t) {
            errorHandler().handle(t, "PMS Loading Error (Unknown):");
        } finally {
            if (success) {
                var serverVersion = EpicPluginLib.Platform.version();

                logger().log("&6============================================");
                logger().log("&aPlayMoreSounds has been enabled");
                logger().log("&a" + SoundType.getPresentSoundTypes().size() + " sounds available on " + serverVersion);
                logger().log("&6============================================");

                if (serverVersion.compareTo(new ComparableVersion("1.17")) < 0) {
                    logger().log("PlayMoreSounds detected you are on version " + serverVersion + ". This version is not supported so errors will no longer be logged.", ConsoleLogger.Level.WARN);
                } else if (serverVersion.compareTo(new ComparableVersion("26.4.99")) >= 0) {
                    logger().log("PlayMoreSounds detected you are on version " + serverVersion + ". This version was not tested and might throw errors.", ConsoleLogger.Level.WARN);
                }

                boolean bStats = false;

                try {
                    bStats = new YamlConfigurationLoader().load(Path.of("plugins", "bStats", "config.yml")).getBoolean("enabled").orElse(false);
                } catch (Exception ignored) {
                }

                if (bStats) {
                    var metrics = new Metrics(this, 7985);

                    metrics.addCustomChart(new AdvancedPie("running_addons", () -> addonManager.getAddons().stream().collect(Collectors.toMap(k -> k.getDescription().getName(), _ -> 1))));
                    metrics.addCustomChart(new SimplePie("checking_for_updates", () -> Boolean.toString(Configurations.CONFIG.config().getBoolean("Updater.Enabled").orElse(false))));
                    metrics.addCustomChart(new AdvancedPie("configurations_used", () -> Configurations.manager().configurations().stream().filter(c -> c.path().getParent().equals(Configurations.SOUNDS_FOLDER)).filter(c -> PMSHelper.anySoundEnabled(c.config())).collect(Collectors.toMap(k -> k.path().getFileName().toString(), _ -> 1))));

                    logger().log("&ePlayMoreSounds is using bStats as metrics collector.");
                }

                var now = LocalDateTime.now();
                var random = new Random();

                if (now.getMonth() == Month.OCTOBER && now.getDayOfMonth() == 31) {
                    if (random.nextBoolean()) logger().log("&6H&ea&6p&ep&6y&e H&6a&el&6l&eo&6w&ee&6e&en&6!");
                    else logger().log("&6T&er&6i&ec&6k&e o&6r&e T&6r&ee&6a&et&6?");
                }

                if (PMSHelper.isChristmas()) {
                    if (random.nextBoolean()) logger().log("&cMerry Christmas!");
                    else logger().log("&cHappy Christmas!");
                }

                if (Configurations.CONFIG.config().getBoolean("Updater.Enabled").orElse(true)) {
                    UpdateManager.check(null);
                    UpdateManager.loadUpdater();
                }

                addonManager.startAddons(StartTime.END);

                // Bukkit only runs a task once the server has fully loaded.
                Bukkit.getScheduler().runTask(this, () -> addonManager.startAddons(StartTime.SERVER_LOAD_COMPLETE));
            } else {
                logger().log("&6============================================", ConsoleLogger.Level.ERROR);
                logger().log("&cSomething went wrong while loading PMS", ConsoleLogger.Level.ERROR);
                logger().log("&cMake sure you read errors before reporting", ConsoleLogger.Level.ERROR);
                logger().log("&6============================================", ConsoleLogger.Level.ERROR);
                logger().log("Plugin disabled.", ConsoleLogger.Level.ERROR);
                Bukkit.getPluginManager().disablePlugin(this);
            }

            enabled = true;
        }
    }

    @Override
    public void onDisable() {
        // Checking if PlayMoreSounds was already disabled.
        if (disabled) return;

        RegionManager.saveAndUpdate();

        addonManager.stopAddons();

        try {
            PathUtils.deleteAll(Configurations.DATA_FOLDER.resolve("Temp"));
        } catch (IOException e) {
            errorHandler().handle(e, "Temp Folder Delete Exception:");
        }

        if (!AddonsSubCommand.ADDONS_TO_UNINSTALL.isEmpty()) {
            logger().log("Uninstalling requested addons...");

            ErrorReport report = errorHandler();
            for (PMSAddon addon : AddonsSubCommand.ADDONS_TO_UNINSTALL) {
                try {
                    Files.delete(addon.getJar());
                    logger().log("&a" + addon.getDescription().getName() + " addon was uninstalled.");
                } catch (Exception e) {
                    logger().log("&cUnable to uninstall " + addon.getDescription().getName() + " addon.");
                    report = report.handle(e, "Addon Uninstall Exception");
                }
            }

            AddonsSubCommand.ADDONS_TO_UNINSTALL.clear();
        }

        disabled = true;
    }
}