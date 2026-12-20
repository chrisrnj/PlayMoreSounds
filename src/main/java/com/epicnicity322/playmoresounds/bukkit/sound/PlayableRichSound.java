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

package com.epicnicity322.playmoresounds.bukkit.sound;

import com.epicnicity322.epicpluginlib.core.scheduler.Scheduled;
import com.epicnicity322.playmoresounds.core.PlayMoreSounds;
import com.epicnicity322.playmoresounds.core.sound.RichSound;
import com.epicnicity322.yamlhandler.ConfigurationSection;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Supplier;

public class PlayableRichSound extends RichSound<PlayableSound> implements Delayable {
    public PlayableRichSound(@NotNull String name, boolean enabled, boolean cancellable, @Nullable Collection<PlayableSound> childSounds) {
        super(name, enabled, cancellable, childSounds);
    }

    public PlayableRichSound(@NotNull ConfigurationSection section) {
        super(section);
    }

    @Override
    protected @NotNull PlayableSound newCoreSound(@NotNull ConfigurationSection section) {
        return new PlayableSound(section);
    }

    @Override
    public void play(@Nullable Player player, @NotNull Location sourceLocation) {
        if (isEnabled() && !getChildSounds().isEmpty()) {
            var event = new PlayRichSoundEvent(player, sourceLocation, this);

            Bukkit.getPluginManager().callEvent(event);

            if (event.isCancelled()) return;

            for (PlayableSound s : getChildSounds())
                s.play(player, event.location);
        }
    }

    @Override
    public @NotNull RichPlayResult playDelayable(@Nullable Player player, @NotNull Location sourceLocation) {
        if (isEnabled() && !getChildSounds().isEmpty()) {
            var event = new PlayRichSoundEvent(player, sourceLocation, this);

            Bukkit.getPluginManager().callEvent(event);

            if (event.isCancelled()) return new RichPlayResult(Collections.emptyList(), Collections.emptyList());

            var listeners = new HashSet<Player>();
            var tasks = new ArrayList<Scheduled>();

            for (PlayableSound s : getChildSounds()) {
                ChildPlayResult result = s.playDelayable(player, event.location);
                listeners.addAll(result.listeners());
                if (result.delayedTask() != null) tasks.add(result.delayedTask());
            }

            return new RichPlayResult(listeners, tasks);
        }

        return new RichPlayResult(Collections.emptyList(), Collections.emptyList());
    }

    /**
     * Plays the sound repeatedly after the time set on period.
     * The {@link Scheduled} will be cancelled if the sound is disabled, has no child sounds or if the player is no
     * longer online, in case there is one.
     * {@link PlayRichSoundEvent} will be called every time the sound is played by this loop.
     *
     * @param player         The player to play the sound.
     * @param sourceLocation The location where the sound will play.
     * @param delay          The time in ticks to wait before playing the first sound.
     * @param period         The time in ticks to wait before playing the sound again.
     * @param breaker        A boolean that will run in the loop, if the boolean is true the loop will be cancelled.
     * @return The {@link Scheduled} of the loop that can be used to cancel later.
     * @throws IllegalStateException If PlayMoreSounds was not instantiated by bukkit yet.
     */
    public @NotNull Scheduled playInLoop(@Nullable Player player, @NotNull Supplier<Location> sourceLocation, long delay, long period, @Nullable Supplier<Boolean> breaker) {
        Supplier<Boolean> finalBreaker = () -> !isEnabled() || getChildSounds().isEmpty() || (player != null && !player.isOnline()) || (breaker != null && breaker.get());

        if (isEnabled() && !getChildSounds().isEmpty()) {
            return PlayMoreSounds.taskFactory().global().repeating(delay, period, t -> {
                if (finalBreaker.get()) {
                    if (!t.done()) t.cancel();
                    return;
                }

                play(player, sourceLocation.get());
            });
        } else {
            return new Scheduled() {
                @Override
                public void cancel() {
                }

                @Override
                public int bukkitId() {
                    return 0;
                }

                @Override
                public UUID spongeId() {
                    return null;
                }

                @Override
                public boolean done() {
                    return false;
                }
            };
        }
    }
}
