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

package com.epicnicity322.playmoresounds.core;

import com.epicnicity322.epicpluginlib.core.EpicPluginLib;
import com.epicnicity322.epicpluginlib.core.logger.ErrorHandler;
import com.epicnicity322.epicpluginlib.core.util.PathUtils;
import com.epicnicity322.playmoresounds.core.sound.SoundCategory;
import com.epicnicity322.playmoresounds.core.sound.SoundType;
import com.epicnicity322.playmoresounds.core.util.PMSHelper;
import org.apache.maven.artifact.versioning.ComparableVersion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.Objects;

public final class PlayMoreSoundsCore {
    /**
     * The oldest minecraft version this version of PlayMoreSounds supports. Older servers are refused by the
     * api-version set in plugin.yml, this is only used for the error handler.
     */
    private static final @NotNull ComparableVersion minSupportedVersion = new ComparableVersion("26.1");
    private static final @NotNull Path folder;
    private static final @NotNull ErrorHandler errorHandler;
    private static final boolean papermc;

    static {
        if (EpicPluginLib.Platform.current() == EpicPluginLib.Platform.BUKKIT) {
            folder = Path.of("plugins", "PlayMoreSounds");
            // com.destroystokyo.paper.PaperConfig was moved to io.papermc.paper.configuration on newer versions.
            papermc = PMSHelper.classExists("io.papermc.paper.configuration.Configuration") || PMSHelper.classExists("com.destroystokyo.paper.ParticleBuilder");
        } else {
            folder = Path.of("config", "playmoresounds");
            papermc = false;
        }

        if (Files.notExists(folder)) {
            try {
                Files.createDirectories(folder);
            } catch (IOException e) {
                System.err.println("Something went wrong while creating PlayMoreSounds data folder, the plugin must be disabled immediately.");
                e.printStackTrace();
            }
        }

        // Removing error reports if the server was reloaded
        var dummyErrorHandler = new DummyErrorHandler(folder, "PlayMoreSounds", PlayMoreSoundsVersion.version,
                Collections.singleton("Epicnicity322"), "https://github.com/Epicnicity322/PlayMoreSounds/");

        if (Objects.equals(System.getProperty("PlayMoreSounds Enabled"), "true")) {
            System.out.println("PlayMoreSounds NOTICE: A reload was detected and since PlayMoreSounds does not support reloads, all PlayMoreSounds errors thrown from now on will not be logged.");
            errorHandler = dummyErrorHandler;
        } else if (EpicPluginLib.Platform.version().compareTo(minSupportedVersion) < 0) {
            errorHandler = dummyErrorHandler;
        } else {
            errorHandler = new ErrorHandler(folder, "PlayMoreSounds", PlayMoreSoundsVersion.version,
                    Collections.singleton("Epicnicity322"), "https://github.com/Epicnicity322/PlayMoreSounds/");
        }

        System.setProperty("PlayMoreSounds Enabled", "true");

        // Creating available sounds file
        var availableSounds = folder.resolve("available sounds.txt");
        StringBuilder data = new StringBuilder("""
                A list of sounds and sound categories available in this minecraft version.
                This file is not a configuration and any information stored here is not used anywhere in the plugin.
                This file is restored everytime the server starts.
                
                Sound names can be used in configurations, commands and inventories, the minecraft key of the sound is
                the value after the arrow. Custom sounds from a resource pack are not listed here, but they can be used
                by setting their namespaced key (for example: chat.badum).
                
                Sound categories are available for this version:
                """);

        for (var category : SoundCategory.values()) {
            data.append("\n- ").append(category.name());
        }

        Map<String, String> sounds = SoundType.getPresentSounds();
        Set<String> present = SoundType.getPresentSoundNames();
        StringBuilder removed = new StringBuilder();

        data.append("\n\n").append(present.size()).append(" sounds available for version ").append(EpicPluginLib.Platform.version()).append(":\n");

        for (Map.Entry<String, String> sound : sounds.entrySet()) {
            if (present.contains(sound.getKey())) {
                data.append("\n- ").append(sound.getKey()).append(" -> ").append(sound.getValue());
            } else {
                removed.append("\n- ").append(sound.getKey()).append(" -> ").append(sound.getValue());
            }
        }

        if (removed.length() != 0) {
            data.append("\n\nThe following sounds are not present on this minecraft version anymore. Configurations using them still load, but nothing is played. Use the minecraft key of the sound you want instead:\n").append(removed);
        }

        try {
            Files.deleteIfExists(availableSounds);
            PathUtils.write(data.toString(), availableSounds);
        } catch (IOException ex) {
            errorHandler.report(ex, "Fail to create available sounds file:");
        }
    }

    /**
     * If the running server implementation is PaperMC or a fork of PaperMC.
     */
    public static boolean isPaper() {
        return papermc;
    }

    /**
     * @return The folder where all PlayMoreSounds' configurations are stored.
     */
    public static @NotNull Path getFolder() {
        return folder;
    }

    /**
     * @return PlayMoreSounds' error handling class.
     */
    public static @NotNull ErrorHandler getErrorHandler() {
        return errorHandler;
    }

    private static final class DummyErrorHandler extends ErrorHandler {
        public DummyErrorHandler(@NotNull Path errorFolder, @NotNull String pluginName, @NotNull String pluginVersion, @NotNull Collection<String> authors, @Nullable String website) {
            super(errorFolder, pluginName, pluginVersion, authors, website);
        }

        @Override
        public void report(@NotNull Throwable throwable, @NotNull String title) {
            // Do nothing.
        }
    }
}
