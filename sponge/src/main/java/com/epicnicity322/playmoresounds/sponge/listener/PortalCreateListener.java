/*
 * PlayMoreSounds - A Minecraft plugin that manages and plays sounds.
 * Copyright (C) 2026 Christiano Rangel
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

package com.epicnicity322.playmoresounds.sponge.listener;

import com.epicnicity322.playmoresounds.core.listener.SinglePMSListener;
import com.epicnicity322.playmoresounds.core.sound.SoundManager;
import com.epicnicity322.playmoresounds.core.util.PlatformUtil;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.entity.living.player.Player;

//import org.bukkit.Location;
//import org.bukkit.event.world.PortalCreateEvent;

//TODO:
public final class PortalCreateListener extends SinglePMSListener {
    private final @NotNull SoundManager<Player, Entity> soundManager;

    public PortalCreateListener(@NotNull PlatformUtil platformUtil, @NotNull SoundManager<Player, Entity> soundManager) {
        super(platformUtil, "Portal Create");
        this.soundManager = soundManager;
    }

//    @Listener(order = Order.POST)
//    public void onPortalCreate(PortalCreateEvent event) {
//        if (!event.isCancelled() || !sound.cancellable()) {
//            Location loc = event.getBlocks().get(0).getLocation();
//            soundManager.play(sound, Emitter.loc(event.getWorld().getName(), loc.x(), loc.y(), loc.z()));
//        }
//    }
}
