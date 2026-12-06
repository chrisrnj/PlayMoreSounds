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

package com.epicnicity322.playmoresounds.core.sound;

import com.epicnicity322.epicpluginlib.core.EpicPluginLib;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * The sounds available on the running server, read from the platform's sound registry.
 * <p>
 * PlayMoreSounds used to ship a hardcoded list of the sounds of Minecraft 1.17 to 1.19, which is not only outdated
 * but also wrong for the current versions, since sounds are added, renamed and removed on every game drop. The list of
 * available sounds is now read from the server itself, so every sound of the running version is available, including
 * the ones added by data packs and resource packs.
 * <p>
 * The keys are stored in the 'namespace:key' format, exactly as the registry returns them.
 *
 * @see SoundType
 */
public final class SoundRegistry {
    private static final @NotNull String DEFAULT_NAMESPACE = "minecraft:";
    private static final @NotNull Set<String> keys = load();

    private SoundRegistry() {
    }

    /**
     * @return An unmodifiable set with every sound key available on this server, empty if the registry could not be read.
     */
    public static @NotNull Set<String> getKeys() {
        return keys;
    }

    /**
     * @return Whether the sound registry could be read on this platform.
     */
    public static boolean isEmpty() {
        return keys.isEmpty();
    }

    /**
     * Checks if a sound exists on this server. The default namespace is optional, so both 'block.note_block.pling' and
     * 'minecraft:block.note_block.pling' are accepted.
     *
     * @param sound The sound key to check.
     * @return Whether the sound is present on the registry, false if the registry could not be read.
     */
    public static boolean contains(@NotNull String sound) {
        return keys.contains(sound) || keys.contains(DEFAULT_NAMESPACE + sound);
    }

    /**
     * Removes the default namespace from a sound key, keys from other namespaces are kept as they are.
     *
     * @param key The sound key.
     * @return The key without the 'minecraft:' prefix.
     */
    public static @NotNull String normalize(@NotNull String key) {
        return key.startsWith(DEFAULT_NAMESPACE) ? key.substring(DEFAULT_NAMESPACE.length()) : key;
    }

    /**
     * The name used to refer to a sound key in configurations, commands and inventories. The name is the key without
     * the default namespace, upper cased and with dots and slashes replaced by underscores, which is the same pattern
     * used by {@link SoundType} constants. Example: 'minecraft:block.note_block.pling' becomes
     * 'BLOCK_NOTE_BLOCK_PLING'.
     *
     * @param key The sound key.
     * @return The name of the sound.
     */
    public static @NotNull String toName(@NotNull String key) {
        return toName(key, true);
    }

    /**
     * The name used to refer to a sound key from a namespace other than the default one, the namespace is kept to avoid
     * ambiguity. Example: 'mymod:block.note_block.pling' becomes 'MYMOD_BLOCK_NOTE_BLOCK_PLING'.
     *
     * @param key The sound key.
     * @return The namespaced name of the sound.
     */
    public static @NotNull String toNamespacedName(@NotNull String key) {
        return toName(key, false);
    }

    private static @NotNull String toName(@NotNull String key, boolean removeDefaultNamespace) {
        String name = key;

        int colon = name.indexOf(':');

        if (colon >= 0) {
            String namespace = name.substring(0, colon);

            if (!removeDefaultNamespace || !namespace.equals("minecraft")) {
                name = namespace + "_" + name.substring(colon + 1);
            } else {
                name = name.substring(colon + 1);
            }
        }

        return name.replace('.', '_').replace('/', '_').toUpperCase(Locale.ROOT);
    }

    private static @NotNull Set<String> load() {
        var loaded = new LinkedHashSet<String>();

        try {
            switch (EpicPluginLib.Platform.current()) {
                case BUKKIT -> BukkitSounds.load(loaded);
                case SPONGE -> SpongeSounds.load(loaded);
                default -> {
                    // Unknown platform, no sounds can be read.
                }
            }
        } catch (Throwable t) {
            // The registry is not available on this platform or version, PlayMoreSounds falls back to the sounds
            // known by SoundType.
            loaded.clear();
        }

        return Collections.unmodifiableSet(loaded);
    }

    private static final class BukkitSounds {
        private static void load(@NotNull Set<String> keys) {
            for (org.bukkit.Sound sound : org.bukkit.Registry.SOUNDS) {
                keys.add(sound.getKey().toString());
            }
        }
    }

    private static final class SpongeSounds {
        private static void load(@NotNull Set<String> keys) {
            var registry = org.spongepowered.api.Sponge.game().registry(org.spongepowered.api.registry.RegistryTypes.SOUND_TYPE);

            registry.stream().forEach(sound -> {
                var key = registry.valueKey(sound);

                if (key != null) keys.add(key.formatted());
            });
        }
    }
}
