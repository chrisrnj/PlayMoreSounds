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

package com.epicnicity322.playmoresounds.bukkit.command.subcommands;

import com.epicnicity322.epicpluginlib.bukkit.command.Command;
import com.epicnicity322.epicpluginlib.bukkit.command.CommandRunnable;
import com.epicnicity322.epicpluginlib.bukkit.command.TabCompleteRunnable;
import com.epicnicity322.epicpluginlib.core.config.ConfigurationHolder;
import com.epicnicity322.epicpluginlib.core.util.StringUtils;
import com.epicnicity322.playmoresounds.bukkit.gui.inventories.EditorInventory;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import static com.epicnicity322.playmoresounds.bukkit.PlayMoreSoundsPlugin.lang;
import static com.epicnicity322.playmoresounds.core.config.Configurations.editableConfigurations;

public final class EditorSubCommand extends Command implements Helpable {
    @Override
    public @NotNull CommandRunnable onHelp() {
        return (label, sender, args) -> lang().send(sender, false, lang().get("Help.Editor").replace("<label>", label));
    }

    @Override
    public @NotNull String getName() {
        return "editor";
    }

    @Override
    public @NotNull String[] getAliases() {
        return new String[]{"edit"};
    }

    @Override
    public @NotNull String getPermission() {
        return "playmoresounds.editor";
    }

    @Override
    protected @NotNull CommandRunnable getNoPermissionRunnable() {
        return (label, sender, args) -> lang().sendKey(sender, "General.No Permission");
    }

    @Override
    public int getMinArgsAmount() {
        return 2;
    }

    @Override
    protected @NotNull CommandRunnable getNotEnoughArgsRunnable() {
        return (label, sender, args) -> lang().send(sender, lang().get("General.Invalid Arguments").replace("<label>", label).replace("<label2>", args[0]).replace("<args>", lang().get("Editor Inventory.Config")));
    }

    @Override
    public void run(@NotNull String label, @NotNull CommandSender sender, @NotNull String[] args) {
        if (!(sender instanceof HumanEntity player)) {
            lang().sendKey(sender, "General.Not A Player");
            return;
        }

        String config = args[1];
        ConfigurationHolder holder = editableConfigurations().get(config);

        if (holder == null) {
            lang().sendKey(sender, "Editor Inventory.Unknown Config", config, StringUtils.listToString(editableConfigurations().keySet(), lang(), t -> t, true, false));
            return;
        }

        EditorInventory.of(holder).open(player);
    }

    @Override
    protected @NotNull TabCompleteRunnable getTabCompleteRunnable() {
        return (possibleCompletions, label, sender, args) -> {
            if (args.length == 2) {
                for (String editableConfig : editableConfigurations().keySet()) {
                    if (editableConfig.startsWith(args[1])) possibleCompletions.add(editableConfig);
                }
            }
        };
    }
}
