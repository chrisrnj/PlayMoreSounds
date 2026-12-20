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

package com.epicnicity322.playmoresounds.core;

import com.epicnicity322.epicpluginlib.core.lang.LanguageHolder;
import com.epicnicity322.epicpluginlib.core.logger.ConsoleLogger;
import com.epicnicity322.epicpluginlib.core.logger.ErrorHandler;
import com.epicnicity322.epicpluginlib.core.logger.ErrorReport;
import com.epicnicity322.epicpluginlib.core.scheduler.ExecutorTaskFactory;
import com.epicnicity322.epicpluginlib.core.scheduler.TaskFactoryProvider;
import com.epicnicity322.playmoresounds.core.config.Configurations;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public final class PlayMoreSounds {
    private static final @NotNull ScheduledExecutorService taskFactoryExecutor = Executors.newSingleThreadScheduledExecutor();
    private static @NotNull ConsoleLogger<?> logger = ConsoleLogger.simpleLogger("&6[&9PlayMoreSounds&6]&e ");
    private static @NotNull LanguageHolder<?, ?> lang = LanguageHolder.simpleLanguage(() -> "", Configurations.LANGUAGE_EN_US.defaultConfig());
    private static @NotNull TaskFactoryProvider<?, ?> taskFactoryProvider = new ExecutorTaskFactory(taskFactoryExecutor);
    private static @NotNull ErrorHandler errorHandler = new ErrorHandler(Configurations.DATA_FOLDER, "PlayMoreSounds", PlayMoreSoundsVersion.VERSION_STRING, List.of("Epicnicity322"), "https://github.com/chrisrnj/PlayMoreSounds");

    private PlayMoreSounds() {
    }

    public static @NotNull LanguageHolder<?, ?> lang() {
        return lang;
    }

    @ApiStatus.Internal
    public static void setLang(@NotNull LanguageHolder<?, ?> lang) {
        PlayMoreSounds.lang = lang;
    }

    public static @NotNull ConsoleLogger<?> logger() {
        return logger;
    }

    @ApiStatus.Internal
    public static void setLogger(@NotNull ConsoleLogger<?> logger) {
        PlayMoreSounds.logger = logger;
        errorHandler.setLogger(logger);
    }

    /**
     * PlayMoreSounds task scheduler, independent of Folia, Paper or Sponge platform.
     *
     * @param <W> Platform's World class
     * @param <E> Platform's Entity class
     * @return A task factory that allows you to schedule tasks.
     */
    @SuppressWarnings("unchecked")
    public static <W, E> @NotNull TaskFactoryProvider<W, E> taskFactory() {
        return (TaskFactoryProvider<W, E>) taskFactoryProvider;
    }

    @ApiStatus.Internal
    public static synchronized void setTaskFactory(@NotNull TaskFactoryProvider<?, ?> taskFactoryProvider) {
        if (taskFactoryExecutor.isShutdown())
            throw new IllegalStateException("TaskFactoryProvider was already initialized.");
        taskFactoryExecutor.shutdown();
        PlayMoreSounds.taskFactoryProvider = taskFactoryProvider;
    }

    /**
     * @return PlayMoreSounds' error handling class.
     */
    public static @NotNull ErrorHandler errorHandler() {
        return errorHandler;
    }

    @ApiStatus.Internal
    public static void disableErrorHandler() {
        //noinspection DataFlowIssue
        errorHandler = new ErrorHandler(null, null, null, null) {
            @Override
            public @NotNull ErrorReport handle(@NotNull Throwable throwable, @NotNull String title) {
                // Do nothing.
                return this;
            }
        };
    }
}
