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
import com.epicnicity322.epicpluginlib.core.util.ObjectUtils;
import com.epicnicity322.playmoresounds.bukkit.gui.PMSInventory;
import com.epicnicity322.playmoresounds.bukkit.sound.SoundManager;
import com.epicnicity322.playmoresounds.core.config.Configurations;
import com.epicnicity322.playmoresounds.core.sound.SoundType;
import com.epicnicity322.yamlhandler.Configuration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;

import static com.epicnicity322.playmoresounds.bukkit.PlayMoreSoundsPlugin.lang;
import static com.epicnicity322.playmoresounds.core.PlayMoreSounds.taskFactory;

@SuppressWarnings("deprecation")
public final class ListInventory implements PMSInventory {
    private static final @NotNull HashMap<Integer, ArrayList<SoundType>> SOUND_PAGES = new HashMap<>(0);
    private static final @NotNull ArrayList<Material> SOUND_MATERIALS = new ArrayList<>(0);
    private static @NotNull List<ListInventory> listInventories = new ArrayList<>(0);
    private final @NotNull Inventory inventory;
    private final int page;
    private final @NotNull HashMap<Integer, Consumer<InventoryClickEvent>> buttons = new HashMap<>();

    private ListInventory(int page) {
        if (page > SOUND_PAGES.size()) page = SOUND_PAGES.size();
        else if (page < 1) page = 1;

        this.page = page;

        ArrayList<SoundType> soundList = SOUND_PAGES.get(page);
        int count = 18;
        int size = InventoryUtils.asContainerSize(count + soundList.size());
        var config = Configurations.CONFIG.config();

        inventory = Bukkit.createInventory(null, size, lang().getColoredWithVars("List.Inventory.Title", page, SOUND_PAGES.size()));

        if (page > 1) {
            inventory.setItem(0, InventoryUtils.getItemStack("List.Inventory.Items.Previous Page", config, lang(), this.page - 1));
            buttons.put(0, event -> {
                HumanEntity player = event.getWhoClicked();
                taskFactory().entity().delayed(player, 1, _ -> page(this.page - 1).open(player), null);
            });
        }

        inventory.setItem(4, InventoryUtils.getItemStack("List.Inventory.Items.Stop Sound", config, lang()));
        buttons.put(4, event -> SoundManager.stopSounds((Player) event.getWhoClicked(), null, 0));

        if (page != SOUND_PAGES.size()) {
            inventory.setItem(8, InventoryUtils.getItemStack("List.Inventory.Items.Next Page", config, lang(), this.page + 1));
            buttons.put(8, event -> {
                HumanEntity player = event.getWhoClicked();
                taskFactory().entity().delayed(player, 1, _ -> page(this.page + 1).open(player), null);
            });
        }

        InventoryUtils.fill(Material.BLACK_STAINED_GLASS_PANE, inventory, 9, count);

        Iterator<Material> soundMaterialsIterator = getIterator(page);

        for (SoundType sound : soundList) {
            if (!soundMaterialsIterator.hasNext()) soundMaterialsIterator = SOUND_MATERIALS.iterator();

            var soundItem = InventoryUtils.getItemStack("List.Inventory.Items.Sound", config, lang(), sound.name());
            soundItem.setType(soundMaterialsIterator.next());

            inventory.setItem(count, soundItem);
            buttons.put(count, event -> {
                Player player = (Player) event.getWhoClicked();
                player.playSound(player.getLocation(), sound.getSound().orElse("block.note_block.pling"), 10, 1);
            });
            count++;
        }
    }

    public static void load() {
        Configuration config = Configurations.CONFIG.config();
        int rowsPerPage = config.getNumber("List.Inventory.Rows Per Page").orElse(4).intValue();

        if (rowsPerPage > 4) rowsPerPage = 4;
        else if (rowsPerPage < 1) rowsPerPage = 1;

        SOUND_PAGES.clear();
        SOUND_PAGES.putAll(ObjectUtils.splitIntoPages(SoundType.getPresentSoundTypes(), rowsPerPage * 9));

        SOUND_MATERIALS.clear();
        config.getCollection("List.Inventory.Items.Sound.Material").forEach(obj -> {
            Material m = Material.matchMaterial(obj.toString());
            if (m != null && !m.isAir() && m.isItem()) SOUND_MATERIALS.add(m);
        });
        if (SOUND_MATERIALS.isEmpty()) {
            Configurations.CONFIG.defaultConfig().getCollection("List.Inventory.Items.Sound.Material").forEach(obj -> SOUND_MATERIALS.add(Material.valueOf(obj.toString())));
        }

        listInventories = new ArrayList<>(SOUND_PAGES.size());
        for (int i = 1; i <= SOUND_PAGES.size(); i++) listInventories.add(new ListInventory(i));
    }

    public static @NotNull ListInventory page(int page) {
        if (page > listInventories.size()) page = listInventories.size();
        if (page < 1) page = 1;
        return listInventories.get(page - 1);
    }

    private static Iterator<Material> getIterator(int page) {
        while (page > ListInventory.SOUND_MATERIALS.size()) page = page - ListInventory.SOUND_MATERIALS.size();
        return ListInventory.SOUND_MATERIALS.listIterator(page);
    }

    public int page() {
        return page;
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
