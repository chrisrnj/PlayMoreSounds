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
//import org.bukkit.event.player.PlayerSwapHandItemsEvent;
//import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.api.entity.Entity;
import org.spongepowered.api.entity.living.player.Player;
//import org.spongepowered.api.event.Listener;
//import org.spongepowered.api.event.Order;

//import java.util.Objects;

//TODO:
public final class SwapHandsListener extends SinglePMSListener {
    private final @NotNull SoundManager<Player, Entity> soundManager;

    public SwapHandsListener(@NotNull PlatformUtil platformUtil, @NotNull SoundManager<Player, Entity> soundManager) {
        super(platformUtil, "Swap Hands");
        this.soundManager = soundManager;
    }

//    @Listener(order = Order.POST)
//    public void onSwapHands(PlayerSwapHandItemsEvent event) {
//        ItemStack mainHand = event.getMainHandItem();
//        ItemStack offHand = event.getOffHandItem();
//
        // If the items are equal the sound will not play.
        //noinspection ConstantValue - items may be null on older versions.
//        if (((mainHand == null || mainHand.getType().isAir()) && (offHand == null || offHand.getType().isAir())) || Objects.equals(mainHand, offHand))
//            return;
//
//        if (!event.isCancelled() || !sound.cancellable()) {
//            soundManager.play(sound, event.getPlayer());
//        }
//    }
}
