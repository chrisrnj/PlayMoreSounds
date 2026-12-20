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

package com.epicnicity322.playmoresounds.bukkit.gui.inventories;

import com.epicnicity322.epicpluginlib.bukkit.util.InventoryUtils;
import com.epicnicity322.playmoresounds.bukkit.gui.PMSInventory;
import com.epicnicity322.playmoresounds.core.config.Configurations;
import org.bukkit.Bukkit;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.function.Consumer;

import static com.epicnicity322.playmoresounds.bukkit.PlayMoreSoundsPlugin.lang;

@SuppressWarnings("deprecation")
public final class ConfirmationInventory implements PMSInventory {
    private final @NotNull Inventory inventory;
    private final @NotNull HashMap<Integer, Consumer<InventoryClickEvent>> buttons = new HashMap<>(2);

    /**
     * Creates an inventory that can be used to confirm an action.
     * Pressing any button on this inventory makes it close, that is before running the {@link Runnable}.
     *
     * @param title   The title, usually what the user is confirming, or null for no title.
     * @param confirm The runnable that will run when the users click confirm button.
     * @param cancel  The runnable that will run when the user click cancel button.
     */
    public ConfirmationInventory(@Nullable String title, @NotNull Runnable confirm, @Nullable Runnable cancel) {
        if (title == null) title = "";

        inventory = Bukkit.createInventory(null, 27, title);

        inventory.setItem(12, InventoryUtils.getItemStack("Confirm.Inventory.Items.Confirm", Configurations.CONFIG.config(), lang()));
        buttons.put(12, event -> {
            inventory.close();
            confirm.run();
        });
        inventory.setItem(14, InventoryUtils.getItemStack("Confirm.Inventory.Items.Cancel", Configurations.CONFIG.config(), lang()));
        buttons.put(14, event -> {
            inventory.close();
            if (cancel != null) cancel.run();
        });
    }

    @Override
    public @NotNull Inventory inventory() {
        return inventory;
    }

    @Override
    public @NotNull HashMap<Integer, Consumer<InventoryClickEvent>> buttons() {
        return buttons;
    }
}
