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
import com.epicnicity322.playmoresounds.bukkit.util.UpdateManager;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import static com.epicnicity322.playmoresounds.bukkit.PlayMoreSoundsPlugin.lang;

public final class UpdateSubCommand extends Command implements Helpable {
    @Override
    public @NotNull String getName() {
        return "update";
    }

    @Override
    public @NotNull CommandRunnable onHelp() {
        return (label, sender, args) -> lang().send(sender, false, lang().get("Help.Update").replace("<label>", label));
    }

    @Override
    public @NotNull String getPermission() {
        return "playmoresounds.update";
    }

    @Override
    protected @NotNull CommandRunnable getNoPermissionRunnable() {
        return (label, sender, args) -> lang().sendKey(sender, "General.No Permission");
    }

    @Override
    public void run(@NotNull String label, @NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length > 1 && args[1].equalsIgnoreCase("download")) {
            UpdateManager.downloadLatest(sender, args.length > 2 && args[2].equalsIgnoreCase("--force"));
            return;
        }

        UpdateManager.check(sender);
    }
}
