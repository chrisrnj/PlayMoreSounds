/*
 * PlayMoreSounds - A Minecraft plugin that manages and plays sounds.
 * Copyright (C) 2023-2026 Christiano Rangel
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

package com.epicnicity322.playmoresounds.sponge;

import com.epicnicity322.epicpluginlib.core.config.ConfigurationHolder;
import com.epicnicity322.epicpluginlib.core.logger.ConsoleLogger;
import com.epicnicity322.epicpluginlib.sponge.logger.Logger;
import com.epicnicity322.playmoresounds.core.PlayMoreSounds;
import com.epicnicity322.playmoresounds.core.config.Configurations;
import com.epicnicity322.playmoresounds.core.sound.SoundManager;
import com.epicnicity322.playmoresounds.core.util.PlatformUtil;
import com.epicnicity322.playmoresounds.core.util.PlayerUtil;
import com.epicnicity322.playmoresounds.core.util.SoundsToggleState;
import com.epicnicity322.playmoresounds.core.util.TaskFactory;
import com.epicnicity322.playmoresounds.sponge.util.ListenerRegister;
import com.epicnicity322.playmoresounds.sponge.util.SpongePlatformUtil;
import com.epicnicity322.playmoresounds.sponge.util.SpongePlayerUtil;
import com.epicnicity322.playmoresounds.sponge.util.SpongeTaskFactory;
import com.google.inject.Inject;
import org.bstats.sponge.Metrics;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.api.Game;
import org.spongepowered.api.Server;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.entity.living.player.Player;
import org.spongepowered.api.event.Listener;
import org.spongepowered.api.event.lifecycle.RefreshGameEvent;
import org.spongepowered.api.event.lifecycle.StartingEngineEvent;
import org.spongepowered.plugin.PluginContainer;
import org.spongepowered.plugin.builtin.jvm.Plugin;

import java.util.Map;

@Plugin("playmoresounds")
public final class PlayMoreSoundsPlugin {
    private final @NotNull Logger logger;
    private final @NotNull ListenerRegister listenerRegister;

    @Inject
    public PlayMoreSoundsPlugin(@NotNull PluginContainer plugin, @NotNull org.apache.logging.log4j.Logger logger, @NotNull Game game, @NotNull Metrics.Factory metricsFactory) {
        this.logger = new Logger("&6[&9PlayMoreSounds&6]&e ", logger);
        PlayMoreSounds.setLogger(this.logger);

        @NotNull PlatformUtil platformUtil = new SpongePlatformUtil(plugin, game);
        @NotNull PlayerUtil<Player, Entity> playerUtil = new SpongePlayerUtil(plugin, game);
        @NotNull TaskFactory<Entity> taskFactory = new SpongeTaskFactory(plugin, game);
        @NotNull SoundsToggleState<Player> toggleStates = new SoundsToggleState<>(playerUtil);
        @NotNull SoundManager<Player, Entity> soundManager = new SoundManager<>(playerUtil, toggleStates, taskFactory);
        listenerRegister = new ListenerRegister(platformUtil, soundManager);

        metricsFactory.make(8393);
    }

    /**
     * Reloads all configurations and listeners of PlayMoreSounds.
     *
     * @return Whether all configurations loaded successfully.
     */
    public boolean reload() {
        logger.log("Loading configurations...");
        Map<ConfigurationHolder, Exception> exceptions = Configurations.manager().loadConfigurations();

        exceptions.forEach((config, exception) -> {
            logger.log("Something went wrong while loading the configuration '" + config.path().getFileName() + "':", ConsoleLogger.Level.ERROR);
            exception.printStackTrace();
            logger.log("Since the configuration could not be loaded, default values will be used.", ConsoleLogger.Level.ERROR);
        });

        listenerRegister.registerAll();

        return exceptions.isEmpty();
    }

    @Listener
    public void onServerStarting(final StartingEngineEvent<Server> event) {
        boolean success = reload();

        if (success) {
            logger.log("&aPlayMoreSounds was enabled successfully!");
        } else {
            logger.log("&cPlayMoreSounds had some issues while enabling.");
            logger.log("&cPlease go back in the log for more information.");
        }
    }

    @Listener
    public void onRefreshGame(final RefreshGameEvent event) {
        reload();
    }
}
