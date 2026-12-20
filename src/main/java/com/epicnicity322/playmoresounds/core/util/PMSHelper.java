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

package com.epicnicity322.playmoresounds.core.util;

import com.epicnicity322.playmoresounds.core.config.Configurations;
import com.epicnicity322.yamlhandler.Configuration;
import com.epicnicity322.yamlhandler.ConfigurationSection;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.HashSet;
import java.util.Map;
import java.util.regex.Pattern;

public final class PMSHelper {
    private static final @NotNull SecureRandom random = new SecureRandom();
    private static final @NotNull String chars = "AaBbCcDdEeFfGgHhIiJjKkLlMmNnOoPpQqRrSsTtUuVvWwXxYyZz0123456789";
    private static final int charsLength = chars.length();
    private static final @NotNull Pattern invalidNamespaceCharacters = Pattern.compile("[^a-z0-9_.-]");
    private static final @NotNull Pattern invalidKeyCharacters = Pattern.compile("[^a-z0-9/._-]");

    private PMSHelper() {
    }

    /**
     * Checks if any section has a defined 'Sound' node and that its 'Enabled' boolean on the RichSound is set to true.
     *
     * @param configuration The configuration to check.
     * @return Whether the config has any sound enabled.
     */
    public static boolean anySoundEnabled(@NotNull Configuration configuration) {
        for (Map.Entry<String, Object> node : configuration.getAbsoluteNodes().entrySet()) {
            String key = node.getKey();
            if (!key.endsWith(".Sound")) continue;
            String childSound = removeNode(key);
            String soundsSection = removeNode(childSound);
            String richSound = removeNode(soundsSection);
            if (configuration.getBoolean(richSound + ".Enabled").orElse(false)) return true;
            // could be sound group
            if (configuration.getBoolean(removeNode(richSound) + ".Enabled").orElse(false)) return true;
        }

        return false;
    }

    public static @NotNull HashSet<ConfigurationSection> findRichSounds(@NotNull Configuration configuration) {
        HashSet<ConfigurationSection> sounds = new HashSet<>();

        configuration.getAbsoluteNodes().forEach((key, value) -> {
            if (!key.endsWith(".Sound")) return;
            String childSound = removeNode(key);
            String soundsSection = removeNode(childSound);
            String richSound = removeNode(soundsSection);
            // could be sound group
            if (configuration.getBoolean(richSound + ".Enabled").isEmpty()) richSound = removeNode(richSound);
            if (configuration.getBoolean(richSound + ".Enabled").isPresent())
                sounds.add(configuration.getConfigurationSection(richSound));
        });

        return sounds;
    }

    private static @NotNull String removeNode(@NotNull String key) {
        int lastSeparator = key.lastIndexOf('.');
        if (lastSeparator < 0) return key;
        return key.substring(0, lastSeparator);
    }

    /**
     * Allows you to use a noun in the correct number: plural or singular.
     *
     * @param singular If the size is one.
     * @param plural   If the collection has more than one or zero elements.
     * @param size     The amount you are referring to.
     * @return The correct noun that should be used when referring to the amount of elements.
     */
    @Contract(value = "null,null,_ -> null", pure = true)
    public static String correctNounNumber(String singular, String plural, int size) {
        return size == 1 ? singular : plural;
    }

    /**
     * Generated a random string with characters A-Za-z0-9.
     *
     * @param length The length the random string should be.
     * @return The random string with random characters.
     */
    public static @NotNull String randomString(int length) {
        StringBuilder builder = new StringBuilder(length);

        for (int i = 0; i < length; ++i)
            builder.append(chars.charAt(random.nextInt(charsLength)));

        return builder.toString();
    }

    /**
     * @return True if Halloween Event is enabled and today is Halloween.
     */
    public static boolean halloweenEvent() {
        var now = LocalDateTime.now();

        return now.getMonth() == Month.OCTOBER && now.getDayOfMonth() == 31 && Configurations.CONFIG.config().getBoolean("Halloween Event").orElse(false);
    }

    /**
     * @return True if today is Christmas
     */
    public static boolean isChristmas() {
        var now = LocalDateTime.now();

        return now.getMonth() == Month.DECEMBER && now.getDayOfMonth() == 25;
    }

    /**
     * Repeats a char the specified amount of times.
     *
     * @param repeat The char to be repeated.
     * @param times  The times to repeat the char.
     * @return A string consisting of only the char repeated the amount of specified times.
     */
    public static @NotNull String repeatChar(char repeat, long times) {
        var builder = new StringBuilder();

        for (long l = 0; l < times; ++l) {
            builder.append(repeat);
        }

        return builder.toString();
    }

    /**
     * Tests if the string is a valid namespaced key. Namespaced keys have a namespace and a key, they are separated by a colon,
     * e.g: minecraft:test. The namespace must have only [a-z0-9_.-] characters and the key [a-z0-9/._-] characters, both
     * cannot be empty. If you use a string without a colon, the characters for key are tested.
     *
     * @param namespacedKey The namespaced key to test.
     * @return If the argument is a valid namespaced key.
     */
    public static boolean isNamespacedKey(@NotNull String namespacedKey) {
        int colon = namespacedKey.indexOf(":");

        if (colon == -1) {
            namespacedKey = "minecraft:" + namespacedKey;
            colon = 9;
        }

        String namespace = namespacedKey.substring(0, colon);
        String key = namespacedKey.substring(colon + 1);

        return !namespace.isEmpty() && !key.isEmpty() && (namespace.length() + key.length() + 1) <= 256 && !invalidNamespaceCharacters.matcher(namespace).find() && !invalidKeyCharacters.matcher(key).find();
    }
}
