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

package com.epicnicity322.playmoresounds.bukkit.util;

import com.epicnicity322.epicpluginlib.core.EpicPluginLib;
import com.epicnicity322.epicpluginlib.core.networking.DownloadResult;
import com.epicnicity322.epicpluginlib.core.networking.Downloader;
import com.epicnicity322.epicpluginlib.core.scheduler.Scheduled;
import com.epicnicity322.epicpluginlib.core.updater.GitHubUpdateChecker;
import com.epicnicity322.epicpluginlib.core.util.PathLocker;
import com.epicnicity322.epicpluginlib.core.util.PathUtils;
import com.epicnicity322.playmoresounds.bukkit.PlayMoreSoundsPlugin;
import com.epicnicity322.playmoresounds.bukkit.command.subcommands.ConfirmSubCommand;
import com.epicnicity322.playmoresounds.core.PlayMoreSoundsVersion;
import com.epicnicity322.playmoresounds.core.config.Configurations;
import com.epicnicity322.yamlhandler.loaders.YamlConfigurationLoader;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.maven.artifact.versioning.ComparableVersion;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.jar.JarFile;

import static com.epicnicity322.playmoresounds.bukkit.PlayMoreSoundsPlugin.lang;
import static com.epicnicity322.playmoresounds.core.PlayMoreSounds.*;

public final class UpdateManager {
    private static final @NotNull AtomicReference<Scheduled> UPDATE_CHECKER = new AtomicReference<>();
    private static final @NotNull AtomicBoolean DID_FIRST_CHECK = new AtomicBoolean();
    private static final @NotNull UUID DELETE_CONFIRMATION_UNIQUE_ID = UUID.randomUUID();
    private static final @NotNull YamlConfigurationLoader YAML_LOADER = new YamlConfigurationLoader();
    private static final @NotNull ComparableVersion UNIVERSALLY_COMPATIBLE_API_VERSION = new ComparableVersion("1.13");
    private static final @NotNull String PLATFORM = EpicPluginLib.Platform.current().name().toLowerCase(Locale.ROOT);
    private static final @NotNull URL LATEST_RELEASE;
    private static volatile @Nullable ComparableVersion updateAvailable;
    private static volatile boolean downloaded = false;

    static {
        try {
            LATEST_RELEASE = URI.create("https://api.github.com/repos/chrisrnj/PlayMoreSounds/releases/latest").toURL();
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }
    }

    private UpdateManager() {
    }

    public static void loadUpdater() {
        var config = Configurations.CONFIG.config();
        var period = config.getNumber("Updater.Period").orElse(144000L).longValue();
        Scheduled previous;

        if (period >= 1200 && config.getBoolean("Updater.Enabled").orElse(true)) {
            Consumer<Scheduled> updateCheckerTask = task -> {
                if (downloaded) {
                    task.cancel();
                    return;
                }
                check(null);
            };
            previous = UPDATE_CHECKER.getAndSet(taskFactory().global().repeating(0, period, updateCheckerTask));
        } else {
            previous = UPDATE_CHECKER.getAndSet(null);
        }

        if (previous != null) previous.cancel();
    }

    public static @NotNull CompletableFuture<ComparableVersion> check(@Nullable CommandSender receiver) {
        if (updateAvailable != null) {
            log(receiver, "Update.Available", Objects.toString(updateAvailable));
            return CompletableFuture.completedFuture(updateAvailable);
        }

        boolean log = !DID_FIRST_CHECK.getAndSet(true) || receiver != null || Configurations.CONFIG.config().getBoolean("Updater.Log").orElse(false);

        if (log) log(receiver, "Update.Check");

        GitHubUpdateChecker updater = new GitHubUpdateChecker("chrisrnj/PlayMoreSounds", PlayMoreSoundsVersion.VERSION, taskFactory().async());
        CompletableFuture<ComparableVersion> future = new CompletableFuture<>();

        updater.check((available, version) -> {
            if (available) {
                updateAvailable = version;
                log(receiver, "Update.Available", version.toString());
                future.complete(version);
            } else {
                if (log) log(receiver, "Update.Not Available");
                future.complete(null);
            }
        }, error -> {
            if (error.status() == Downloader.HttpStatus.OFFLINE) {
                if (log) log(receiver, "Update.Error.Offline");
            } else if (error.status() == Downloader.HttpStatus.TIMEOUT) {
                if (log) log(receiver, "Update.Error.Timeout");
            } else {
                if (log) {
                    log(receiver, "Update.Error.Default");

                    Throwable exception = error.exception();
                    if (exception != null) errorHandler().handle(exception, "Update Check Exception:");
                }
            }

            future.complete(null);
        });

        return future;
    }

    private static void log(@Nullable CommandSender receiver, @NotNull String key, @Nullable Object @Nullable ... vars) {
        if (receiver != null) lang().sendKey(receiver, key, vars);
        if (receiver != Bukkit.getConsoleSender()) logger().log(lang().getWithVars(key, vars));
    }

    public static @Nullable ComparableVersion updateAvailable() {
        return updateAvailable;
    }

    public static void downloadLatest(@NotNull CommandSender receiver, boolean force) {
        taskFactory().async().delayed(0, _ -> {
            log(receiver, force ? "Update.Download.Downloading.Forcefully" : "Update.Download.Checking");

            Release latest;
            try {
                latest = findLatestRelease();
            } catch (SocketTimeoutException e) {
                log(receiver, "Update.Error.Timeout");
                return;
            } catch (UnknownHostException e) {
                log(receiver, "Update.Error.Offline");
                return;
            } catch (Throwable t) {
                log(receiver, "Update.Error.Default");
                errorHandler().handle(t, "Unexpected Error on Update Downloader Find Latest Release:");
                return;
            }

            int tagCompared = latest.tag.compareTo(PlayMoreSoundsVersion.VERSION);

            if (!force && tagCompared < 0) {
                log(receiver, "Update.Not Available");
                return;
            }

            if (latest.downloadURL == null) {
                log(receiver, "Update.Download.Error.Jar Not Found");
                return;
            }

            ComparableVersion serverVersion = EpicPluginLib.Platform.version();
            ComparableVersion updateApiVersion;
            Path destination = Bukkit.getUpdateFolderFile().toPath().resolve(PlayMoreSoundsPlugin.jarFile().getFileName());

            try (PathLocker.LockToken _ = PathLocker.lock(destination)) {
                if (Files.exists(destination)) {
                    log(receiver, "Update.Download.Deleted Downloaded");
                    try {
                        if (!Files.isRegularFile(destination)) PathUtils.deleteAll(destination);
                    } catch (IOException e) {
                        log(receiver, "Update.Error.Default");
                        errorHandler().handle(e, "Previous Download Was Actually A Folder Tried To Delete Exception:");
                        return;
                    }
                }

                log(receiver, "Update.Download.Downloading.Default", latest.tag);

                try (OutputStream out = Files.newOutputStream(destination)) {
                    DownloadResult result = new Downloader(latest.downloadURL, out).call();

                    if (result.exception() != null) throw result.exception();
                } catch (Throwable t) {
                    log(receiver, "Update.Error.Default");
                    errorHandler().handle(t, "Download Update Exception:");
                    return;
                }

                updateApiVersion = readApiVersion(destination, serverVersion);
            }

            if (tagCompared < 0) {
                log(receiver, "Update.Download.Error.Not Latest", latest.tag, PlayMoreSoundsVersion.VERSION_STRING);
                addDeleteConfirmation(receiver, "Not Latest", destination);
                return;
            }

            if (updateApiVersion.compareTo(serverVersion) > 0) {
                log(receiver, "Update.Download.Error.Not Supported", Bukkit.getName(), updateApiVersion, serverVersion);
                addDeleteConfirmation(receiver, "Not Supported", destination);
            } else log(receiver, "Update.Download.Success", latest.tag);

            if (tagCompared > 0) {
                downloaded = true;
                Scheduled updateCheckerTask = UPDATE_CHECKER.get();
                if (updateCheckerTask != null) updateCheckerTask.cancel();
            }
        });
    }

    private static @NotNull ComparableVersion readApiVersion(@NotNull Path destination, @NotNull ComparableVersion serverVersion) {
        try (var jarFile = new JarFile(destination.toFile())) {
            var entry = jarFile.getJarEntry("plugin.yml");
            if (entry == null) return serverVersion;

            try (var pluginYml = new InputStreamReader(jarFile.getInputStream(entry), StandardCharsets.UTF_8)) {
                ComparableVersion apiVersion = YAML_LOADER.load(pluginYml).getString("api-version").map(ComparableVersion::new).orElse(serverVersion);

                return apiVersion.equals(UNIVERSALLY_COMPATIBLE_API_VERSION) ? serverVersion : apiVersion;
            }
        } catch (Exception ignored) {
            return serverVersion;
        }
    }

    private static void addDeleteConfirmation(@NonNull CommandSender receiver, String key, Path destination) {
        var receiverReference = new WeakReference<>(receiver);

        ConfirmSubCommand.addPendingConfirmation(receiver, new UniqueRunnable(DELETE_CONFIRMATION_UNIQUE_ID) {
            @Override
            public void run() {
                log(receiverReference.get(), "Update.Download.Confirmation." + key + ".Deleted");
                try (PathLocker.LockToken _ = PathLocker.lock(destination)) {
                    Files.deleteIfExists(destination);
                } catch (IOException e) {
                    log(receiverReference.get(), "Update.Error.Default");
                }
            }
        }, lang().get("Update.Download.Confirmation." + key + ".Description"));
    }

    private static @NotNull Release findLatestRelease() throws Throwable {
        try (var baos = new ByteArrayOutputStream()) {
            DownloadResult result = new Downloader(LATEST_RELEASE, baos).call();

            if (result.exception() != null) throw result.exception();

            JsonObject release = JsonParser.parseString(baos.toString(StandardCharsets.UTF_8)).getAsJsonObject();
            ComparableVersion tag = new ComparableVersion(release.get("tag_name").getAsString());
            JsonArray assets = release.getAsJsonArray("assets");
            URL latestDownloadURL = null;

            for (JsonElement element : assets) {
                JsonObject asset = element.getAsJsonObject();
                String file = asset.get("name").getAsString().toLowerCase(Locale.ROOT);

                if (file.endsWith(".jar")) {
                    latestDownloadURL = URI.create(asset.get("browser_download_url").getAsString()).toURL();
                    if (file.endsWith(PLATFORM + ".jar")) break;
                }
            }

            return new Release(tag, latestDownloadURL);
        }
    }

    private record Release(@NotNull ComparableVersion tag, @Nullable URL downloadURL) {
    }
}
