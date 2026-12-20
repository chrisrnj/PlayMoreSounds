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

package com.epicnicity322.playmoresounds.bukkit.command;

import com.epicnicity322.epicpluginlib.bukkit.command.Command;
import com.epicnicity322.epicpluginlib.bukkit.command.CommandManager;
import com.epicnicity322.playmoresounds.bukkit.PlayMoreSoundsPlugin;
import com.epicnicity322.playmoresounds.bukkit.command.subcommands.*;
import com.epicnicity322.playmoresounds.core.PlayMoreSoundsVersion;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import static com.epicnicity322.playmoresounds.bukkit.PlayMoreSoundsPlugin.lang;

public final class CommandLoader {
    private final @NotNull LinkedHashSet<Command> commands = LinkedHashSet.newLinkedHashSet(13);

    public CommandLoader(@NotNull PlayMoreSoundsPlugin plugin) {
        commands.add(new AddonsSubCommand());
        commands.add(new CheckSubCommand());
        commands.add(new ConfirmSubCommand());
        commands.add(new EditorSubCommand());
        commands.add(new HelpSubCommand());
        commands.add(new ListSubCommand());
        commands.add(new PlaySubCommand());
        commands.add(new RegionSubCommand(plugin));
        commands.add(new ReloadSubCommand());
        commands.add(new StopSoundSubCommand());
        commands.add(new ToggleSubCommand());
        commands.add(new UpdateSubCommand());
    }

    public void loadCommands(@NotNull PlayMoreSoundsPlugin plugin) {
        CommandManager.registerCommand(Objects.requireNonNull(plugin.getCommand("playmoresounds")), commands, (label, sender, args) -> {
            lang().send(sender, false, lang().get("Description.Header").replace("<version>", PlayMoreSoundsVersion.VERSION_STRING));
            lang().send(sender, false, "&6Author: &7Epicnicity322");
            //noinspection deprecation
            lang().send(sender, false, "&6Description: &7" + plugin.getDescription().getDescription());

            if (sender.hasPermission("playmoresounds.help"))
                lang().send(sender, false, lang().get("Description.Help").replace("<label>", label));
            else lang().send(sender, false, lang().get("Description.No Permission"));
        }, (label, sender, args) -> lang().send(sender, lang().get("General.Unknown Command").replace("<label>", label)));
    }

    /**
     * Adds a sub command to PlayMoreSounds' main command.
     *
     * @param command The command to add.
     */
    public void addCommand(@NotNull Command command) {
        commands.add(command);
    }

    /**
     * @return An unmodifiable view of PlayMoreSounds' registered sub commands.
     */
    public @NotNull Set<Command> commands() {
        return Collections.unmodifiableSet(commands);
    }
}
