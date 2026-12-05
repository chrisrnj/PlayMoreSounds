/*
 * PlayMoreSounds - A bukkit plugin that manages and plays sounds.
 * Copyright (C) 2022 Christiano Rangel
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

import com.epicnicity322.playmoresounds.bukkit.PlayMoreSounds;
import com.epicnicity322.playmoresounds.bukkit.gui.InventoryUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * An anvil inventory used to get text input from a player.
 * <p>
 * This used to be done with net.minecraft classes, which are no longer accessible since Paper 26.1 removed its
 * remapper. The anvil is now opened with the {@link HumanEntity#openAnvil(org.bukkit.Location, boolean)} API, and the
 * text typed by the player is read with {@link AnvilInventory#getRenameText()}.
 * <p>
 * The anvil window title can no longer be set through the API, so the {@code title} given to the constructor is only
 * used as a fallback message. The item put in the first slot is the one defined in the configuration section
 * 'Input Getter Inventory.Input Item'.
 */
public final class InputGetterInventory implements Listener {
    /**
     * The slot of the anvil's result item, the player must click it to confirm the input.
     */
    private static final int RESULT_SLOT = 2;

    private final @NotNull UUID playerId;
    private final @NotNull String title;
    private final @NotNull Consumer<String> inputConsumer;
    private final @NotNull AtomicBoolean open = new AtomicBoolean(false);

    public InputGetterInventory(@NotNull Player player, @NotNull String title, @NotNull Consumer<String> inputConsumer) {
        this.playerId = player.getUniqueId();
        this.title = title;
        this.inputConsumer = inputConsumer;
    }

    public void openInventory() {
        if (PlayMoreSounds.getInstance() == null) throw new IllegalStateException("PlayMoreSounds is not loaded.");

        Player player = Bukkit.getPlayer(playerId);

        if (player == null || !player.isOnline()) {
            open.set(false);
            return;
        }

        if (open.get()) {
            return;
        } else {
            open.set(true);
            // Checking if an inventory was opened before and should be closed.
            if (player.getOpenInventory().getTopInventory().getType() != InventoryType.CRAFTING) {
                player.closeInventory();
            }
        }

        // The anvil is opened through the API, 'true' forces it to open even though there is no anvil block nearby.
        InventoryView view = player.openAnvil(null, true);

        if (view == null || !(view.getTopInventory() instanceof AnvilInventory anvil)) {
            if (view != null) player.closeInventory();
            open.set(false);
            return;
        }

        anvil.setItem(0, InventoryUtils.getItemStack("Input Getter Inventory.Input Item"));

        // Registering events.
        Bukkit.getPluginManager().registerEvents(this, PlayMoreSounds.getInstance());
    }

    public void closeInventory() {
        Player player = Bukkit.getPlayer(playerId);

        if (player == null || !player.isOnline()) {
            HandlerList.unregisterAll(this);
            open.set(false);
        } else {
            player.closeInventory();
        }
    }

    public boolean isOpen() {
        return open.get();
    }

    /**
     * The title this inventory was created with. The anvil window title can't be set through the API anymore.
     *
     * @return The title given to the constructor.
     */
    public @NotNull String getTitle() {
        return title;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    private void onInventoryClick(InventoryClickEvent event) {
        HumanEntity player = event.getWhoClicked();

        if (!player.getUniqueId().equals(playerId)) return;

        // Nothing can be taken from or put into this inventory.
        event.setCancelled(true);

        if (event.getRawSlot() != RESULT_SLOT) return;
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        String input = getInput(event.getView(), clicked);

        player.closeInventory();
        inputConsumer.accept(input);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    private void onInventoryDrag(InventoryDragEvent event) {
        if (!event.getWhoClicked().getUniqueId().equals(playerId)) return;

        event.setCancelled(true);
    }

    @EventHandler
    private void onInventoryClose(InventoryCloseEvent event) {
        if (!event.getPlayer().getUniqueId().equals(playerId)) return;

        // Making sure the input item is not lost nor given to the player.
        event.getView().getTopInventory().clear();
        HandlerList.unregisterAll(this);
        open.set(false);
    }

    /**
     * Gets the text the player typed in the anvil's rename field.
     *
     * @param view   The view of the anvil inventory.
     * @param result The item in the anvil's result slot.
     * @return The text typed by the player, never null.
     */
    @SuppressWarnings("deprecation")
    private static @NotNull String getInput(@NotNull InventoryView view, @NotNull ItemStack result) {
        Inventory top = view.getTopInventory();

        if (top instanceof AnvilInventory anvil) {
            String renameText = anvil.getRenameText();

            if (renameText != null && !renameText.isEmpty()) return renameText;
        }

        // Fallback for servers where the rename text is not available: the result item is named after the input.
        ItemMeta meta = result.getItemMeta();
        String displayName = meta == null ? null : meta.getDisplayName();

        return displayName == null ? "" : displayName;
    }
}
