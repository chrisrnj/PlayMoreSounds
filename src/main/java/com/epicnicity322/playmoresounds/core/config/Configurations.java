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

package com.epicnicity322.playmoresounds.core.config;

import com.epicnicity322.epicpluginlib.core.EpicPluginLib;
import com.epicnicity322.epicpluginlib.core.config.ConfigurationHolder;
import com.epicnicity322.epicpluginlib.core.config.ConfigurationManager;
import com.epicnicity322.playmoresounds.core.PlayMoreSoundsVersion;
import com.epicnicity322.playmoresounds.core.util.PMSHelper;
import org.apache.maven.artifact.versioning.ComparableVersion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class Configurations {
    public static final @NotNull Path DATA_FOLDER = Path.of(EpicPluginLib.Platform.current() == EpicPluginLib.Platform.BUKKIT ? "plugins" : "config", "PlayMoreSounds");
    public static final @NotNull Path LANG_FOLDER = DATA_FOLDER.resolve("Language");
    public static final @NotNull Path SOUNDS_FOLDER = DATA_FOLDER.resolve("Sounds");

    private static final @NotNull ConfigurationManager manager = new ConfigurationManager();

    public static final @NotNull ConfigurationHolder BIOMES = new ConfigurationHolder(SOUNDS_FOLDER.resolve("biomes.yml"), manager, """
            # Assign sounds to play when players enter, leave or stay on a specific biome.
            #
            # To set a sound, create a configuration section with the name of the biome, or just copy the sample below.
            # Biome list: https://hub.spigotmc.org/javadocs/spigot/org/bukkit/block/Biome.html
            #
            # Sample:
            #
            #world: # The world name, replace 'world' with the name of the world you want to play the sound.
            #  PLAINS: # The biome name.
            #    Enter: # When a player enters this biome.
            #      Cancellable: true
            #      Enabled: true
            #      Stop On Exit:
            #        Enabled: true # If enabled, the sound will be stopped when the player leaves the biome.
            #        Delay: 20 # The time to wait before stopping the sound.
            #      Sounds:
            #        '1':
            #          Delay: 0
            #          Options:
            #            Ignores Disabled: false
            #            Permission Required: ''
            #            Permission To Listen: ''
            #            Radius: 0.0
            #          Pitch: 1.0
            #          Sound: BLOCK_NOTE_BLOCK_PLING
            #          Volume: 10.0
            #
            #    Leave: # When a player exits this biome.
            #      Cancellable: true
            #      Enabled: true
            #      Sounds:
            #        '1':
            #          Delay: 0
            #          Options:
            #            Ignores Disabled: false
            #            Permission Required: ''
            #            Permission To Listen: ''
            #            Radius: 0.0
            #          Pitch: 1.0
            #          Sound: BLOCK_NOTE_BLOCK_BASS
            #          Volume: 10.0
            #
            #    Loop: # When a player enters the biome, a loop will be triggered and play.
            #      Cancellable: true
            #      Delay: 0 # Time in ticks to wait before playing the first sounds on the loop.
            #      Enabled: true
            #      Period: 100 # Time in ticks to wait before playing the sounds again.
            #      Stop On Exit:
            #        Enabled: true
            #        Delay: 20
            #      Prevent Enter Sound: true # Makes so the previous 'Enter' sound is not played when Loop is enabled.
            #      Sounds:
            #        '1':
            #          Delay: 0
            #          Options:
            #            Ignores Disabled: false
            #            Permission Required: ''
            #            Permission To Listen: ''
            #            Radius: 0.0
            #          Pitch: 1.0
            #          Sound: BLOCK_NOTE_BLOCK_BASS
            #          Volume: 10.0
            #
            # This is a small sample. You can add more biomes, worlds and more options to the sound options.
            # Learn how to configure sounds in sounds.yml configuration.
            
            Version: '#VERSION#'
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));

    public static final @NotNull ConfigurationHolder CHAT_SOUNDS = new ConfigurationHolder(SOUNDS_FOLDER.resolve("chat sounds.yml"), manager, """
            #
            #  There are seven filters to choose:
            #
            #  -> Contains:
            #  Use this section to play a sound for every message that contains the word, for example:
            #
            #Contains:
            #  hello:
            #    Cancellable: true
            #    Enabled: true
            #    Prevent Other Sounds:
            #      Default Sound: true # This will prevent the default sound set in sounds.yml from playing.
            #      Other Filters: true # If the message also matches other filters, this filter will take priority.
            #
            #  -> Contains SubString:
            #  Use this section to play a sound for every message that contains the string, regardless if it's in the
            #  middle of a word or not.
            #  Example:
            #
            #Contains SubString:
            #  pling:
            #    Cancellable: true
            #    Enabled: true
            #    Prevent Other Sounds:
            #      Default Sound: true # This will prevent the default sound set in sounds.yml from playing.
            #      Other Filters: true # If the message also matches other filters, this filter will take priority.
            #
            #  -> Ends With:
            #  Self explanatory.
            #  Example:
            #
            #Ends With:
            #  fiss:
            #    Cancellable: true
            #    Enabled: true
            #    Prevent Other Sounds:
            #      Default Sound: true
            #      Other Filters: true
            #    Sounds:
            #      '0':
            #        Delay: 0
            #        Options:
            #          Radius: 0.0
            #        Pitch: 1.0
            #        Sound: 'ENTITY_CREEPER_PRIMED'
            #        Volume: 10.0
            #
            #  -> Equals Exactly:
            #  Use this section to play sounds for messages that are exactly equal to the specification (Case sensitive).
            #  Example:
            #
            #Equals Exactly:
            #  play BLOCK_PORTAL_TRAVEL sound:
            #    Cancellable: true
            #    Enabled: true
            #    Prevent Other Sounds:
            #      Default Sound: true
            #      Other Filters: true
            #    Sounds:
            #      '0':
            #        Delay: 1
            #        Options:
            #          Radius: 0.0
            #        Pitch: 2.0
            #        Sound: 'BLOCK_PORTAL_TRAVEL'
            #        Volume: 0.4
            #
            #  -> Equals Ignore Case:
            #  Use this section to play sounds for messages that are equal to the specification (Case insensitive).
            #  Example:
            #
            #Equals Ignore Case:
            #  something:
            #    Cancellable: false
            #    Enabled: true
            #    Prevent Other Sounds:
            #      Default Sound: true
            #      Other Filters: true
            #    Sounds:
            #      '1':
            #        Delay: 0
            #        Options:
            #          Radius: 0.0
            #        Pitch: 2.0
            #        Sound: 'BLOCK_PORTAL_TRAVEL'
            #        Volume: 0.4
            #
            #  -> Starts With:
            #  Use this section to play a sound when a message starts with the specified sentence.
            #  Example:
            #
            #Starts With:
            #  hello:
            #    Cancellable: true
            #    Enabled: true
            #    Prevent Other Sounds:
            #      Default Sound: true
            #      Other Filters: true
            #    Sounds:
            #      '1':
            #        Delay: 0
            #        Options:
            #          Radius: 0.0
            #        Pitch: 2.0
            #        Sound: 'BLOCK_PORTAL_TRAVEL'
            #        Volume: 0.4
            #
            #  -> Matches:
            #  Use this section to play a sound when a message matches the specified regex.
            #  Example:
            #
            #Matches:
            #  '.*\\btest\\b.*':
            #    Cancellable: true
            #    Enabled: true
            #    Prevent Other Sounds:
            #      Default Sound: true
            #      Other Filters: true
            #    Sounds:
            #      '1':
            #        Delay: 0
            #        Options:
            #          Radius: -1
            #        Pitch: 1.3
            #        Sound: 'ENTITY_WITHER_SPAWN'
            #        Volume: 0.9
            #
            # Learn how to configure sounds in sounds.yml configuration.
            
            Version: '#VERSION#'
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));

    public static final @NotNull ConfigurationHolder COMMANDS = new ConfigurationHolder(SOUNDS_FOLDER.resolve("commands.yml"), manager, """
            # Assign sounds to play when a players use a specific command.
            #
            #  There are seven filters to choose:
            #
            #  -> Contains:
            #  Use this section to play a sound for every command that contains the word you specify.
            #  Example:
            #
            #Contains:
            #  play:
            #    Cancellable: true
            #    Enabled: true
            #    Prevent Other Sounds:
            #      Default Sound: true # This will prevent the default sound set in sounds.yml from playing.
            #      Other Filters: true # If the command also matches other filters, this filter will take priority.
            #
            #  -> Contains SubString:
            #  Use this section to play a sound for every command that contains the string, regardless if it's in the
            #  middle of a word or not.
            #  Example:
            #
            #Contains SubString:
            #  set:
            #    Cancellable: true
            #    Enabled: true
            #    Prevent Other Sounds:
            #      Default Sound: true # This will prevent the default sound set in sounds.yml from playing.
            #      Other Filters: true # If the command also matches other filters, this filter will take priority.
            #
            #  -> Ends With:
            #  Self explanatory.
            #  Example:
            #
            #Ends With:
            #  -force:
            #    Cancellable: true
            #    Enabled: true
            #    Prevent Other Sounds:
            #      Default Sound: true
            #      Other Filters: true
            #    Sounds:
            #      '0':
            #        Delay: 0
            #        Options:
            #          Radius: 0.0
            #        Pitch: 1.0
            #        Sound: 'ENTITY_CREEPER_PRIMED'
            #        Volume: 10.0
            #
            #  -> Equals Exactly:
            #  Use this section to play sounds for commands that are exactly equal to the specification (Case sensitive).
            #  Example:
            #
            #Equals Exactly:
            #  /warp MALL:
            #    Cancellable: true
            #    Enabled: true
            #    Prevent Other Sounds:
            #      Default Sound: true
            #      Other Filters: true
            #    Sounds:
            #      '0':
            #        Delay: 1
            #        Options:
            #          Radius: 0.0
            #        Pitch: 2.0
            #        Sound: 'BLOCK_PORTAL_TRAVEL'
            #        Volume: 0.4
            #
            #  -> Equals Ignore Case:
            #  Use this section to play sounds for commands that are equal to the specification (Case insensitive).
            #  Example:
            #
            #Equals Ignore Case:
            #  /spawn:
            #    Cancellable: false
            #    Enabled: true
            #    Prevent Other Sounds:
            #      Default Sound: true
            #      Other Filters: true
            #    Sounds:
            #      '1':
            #        Delay: 0
            #        Options:
            #          Radius: 0.0
            #        Pitch: 2.0
            #        Sound: 'BLOCK_PORTAL_TRAVEL'
            #        Volume: 0.4
            #
            #  -> Starts With:
            #  Use this section to play a sound when a command starts with the specified sentence.
            #  Example:
            #
            #Starts With:
            #  /teleport:
            #    Cancellable: true
            #    Enabled: true
            #    Prevent Other Sounds:
            #      Default Sound: true
            #      Other Filters: true
            #    Sounds:
            #      '1':
            #        Delay: 0
            #        Options:
            #          Radius: 0.0
            #        Pitch: 2.0
            #        Sound: 'BLOCK_PORTAL_TRAVEL'
            #        Volume: 0.4
            #
            #  -> Matches:
            #  Use this section to play a sound when a command matches the specified regex.
            #  Example:
            #
            #Matches:
            #  '.*\\b/test\\b.*':
            #    Cancellable: true
            #    Enabled: true
            #    Prevent Other Sounds:
            #      Default Sound: true
            #      Other Filters: true
            #    Sounds:
            #      '1':
            #        Delay: 0
            #        Options:
            #          Radius: -1
            #        Pitch: 1.3
            #        Sound: 'ENTITY_WITHER_SPAWN'
            #        Volume: 0.9
            #
            # Learn how to configure sounds in sounds.yml configuration.
            # The following sounds are here just to prevent the default sound on sounds.yml from playing.
            
            Version: '#VERSION#'
            
            Starts With:
              /tp:
                Cancellable: false
                Enabled: true
                Prevent Other Sounds:
                  Default Sound: true
                  Other Filters: true
              /warp:
                Cancellable: false
                Enabled: true
                Prevent Other Sounds:
                  Default Sound: true
                  Other Filters: true
              /spawn:
                Cancellable: false
                Enabled: true
                Prevent Other Sounds:
                  Default Sound: true
                  Other Filters: true
              /gamemode:
                Cancellable: false
                Enabled: true
                Prevent Other Sounds:
                  Default Sound: true
                  Other Filters: true
            
            Contains SubString:
              play:
                Cancellable: false
                Enabled: true
                Prevent Other Sounds:
                  Default Sound: true
                  Other Filters: true
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));

    public static final @NotNull ConfigurationHolder CONFIG = new ConfigurationHolder(DATA_FOLDER.resolve("config.yml"), manager, """
            ####################################################################################################
            ##  PlayMoreSounds Configuration v#VERSION#
            ##
            ## Configuration about general stuff like commands and regions.
            ## If you are looking for event sounds, check sounds.yml.
            ## If you are looking for situational sounds, check the folder 'Sounds'.
            ##
            ## If you have any questions about PlayMoreSounds, join the discord: https://discord.gg/eAHPbc3
            ####################################################################################################
            
            # The version of this configuration, each configuration has a setting like this. If the version is too old
            #the configuration will be renamed to "outdated config.yml" and a new one will be generated.
            Version: '#VERSION#'
            
            # Available languages: EN_US, ES_LA, PT_BR, ZH_CN
            Language: EN_US
            
            # A simple Halloween event that happens on Oct 30th, makes some events play 'scary' sounds.
            Halloween Event: false
            
            Resource Packs:
              # Request player to download a resource pack on join.
              # This will also make so Region and Biome sounds wait until the resource pack loads, before playing. So
              #players can hear the custom region enter or biome enter sounds.
              # Even if you use another resource packer, this should be enabled.
              Request: false
              # The URL of the resource pack. Must be a direct link.
              URL: ''
              # The sha1 hash sum of the resource pack. This is optional, but it makes so players download the resource only the first
              #time they join the server, decreasing resource pack load time on sequential logins.
              # To generate a sha1 hash sum, drop your pack at https://emn178.github.io/online-tools/sha1_checksum.html, click hash, then paste the checksum here.
              Hash: ''
              # If a player denies the download, this player will be kicked immediately.
              # Players with the permission 'playmoresounds.resourcepacker.force.bypass' will be able to join even if Force is enabled.
              Force:
                Enabled: true
                # Should the player be kicked even if the download of the resource pack is accepted but fails?
                Even If Download Fail: true
            
            # Sound Regions configuration:
            # DEPRECATED!! WILL BE REMOVED IN A FUTURE RELEASE
            Sound Regions:
              # The border particles of "/pms region info"
              Border:
                # A limit of how many players can see borders at once, for performance.
                Max Showing Borders: 10
                # The time in ticks of how long the border should be shown.
                Showing Time: 140
              # The max area in m³ a region can have.
              # Use permission 'playmoresounds.region.create.unlimited.area' to bypass.
              Max Area: 15625
              # The max characters a region name can have.
              Max Name Characters: 20
              # The max amount of regions a single player can have.
              # Use permission 'playmoresounds.region.create.unlimited.regions' to bypass.
              Max Regions: 5
              # The region selection tool properties.
              Wand:
                Name: '&6&l&nRegion Selection Tool'
                Glowing: true
                Material: FEATHER
            
            # Update scheduler
            Updater:
              Enabled: true
              # If false updater messages will only be logged when an update is available.
              Log: false
              # Updates will be checked every 144000 ticks or 1 hour.
              Period: 144000
            
            # Properties of "/pms list" command.
            List:
              # Properties for chat list.
              Chat:
                Max Per Page: 10
              # Properties for sound list GUI.
              Inventory:
                Items:
                  Next Page:
                    Material: SPECTRAL_ARROW
                    Glowing: false
                  Stop Sound:
                    Material: BARRIER
                    Glowing: true
                  Previous Page:
                    Material: SPECTRAL_ARROW
                    Glowing: false
                  Sound:
                    # The item will be picked sequentially from this list for each sound.
                    Material:
                    - MUSIC_DISC_13
                    - MUSIC_DISC_CAT
                    - MUSIC_DISC_CHIRP
                    - MUSIC_DISC_BLOCKS
                    - MUSIC_DISC_FAR
                    - MUSIC_DISC_MALL
                    - MUSIC_DISC_MELLOHI
                    - MUSIC_DISC_STAL
                    - MUSIC_DISC_STRAD
                    - MUSIC_DISC_WARD
                    - MUSIC_DISC_WAIT
                    Glowing: false
                # How many rows of sounds should the inventory have per page.
                Rows Per Page: 4
            
            Addons:
              # Configuration for addon management and installer inventories.
              Inventory:
                Items:
                  Addon:
                    Material: IRON_BLOCK
                    Glowing: false
                  Done:
                    Material: GREEN_WOOL
                    Glowing: false
                  Info:
                    Material: PAPER
                    Glowing: false
                  Install:
                    Material: EMERALD_BLOCK
                    Glowing: true
                  Next Page:
                    Material: ARROW
                    Glowing: false
                  Previous Page:
                    Material: ARROW
                    Glowing: false
            
            Confirm:
              Inventory:
                Items:
                  Cancel:
                    Material: RED_WOOL
                    Glowing: false
                  Confirm:
                    Material: GREEN_WOOL
                    Glowing: false
            
            Editor Inventory:
              Items:
                Next Page:
                  Material: SPECTRAL_ARROW
                  Glowing: false
                Previous Page:
                  Material: SPECTRAL_ARROW
                  Glowing: false
                Rich Sound:
                  Material: JUKEBOX
                  Glowing: false
            
            Rich Sound Inventory:
              Items:
                Status:
                  Enabled:
                    Material: LIME_CONCRETE
                    Glowing: false
                  Disabled:
                    Material: RED_CONCRETE
                    Glowing: false
                Info:
                  Material: PAPER
                  Glowing: false
                Cancellable:
                  Material: BARRIER
                  Glowing: false
                Previous Page:
                  Material: SPECTRAL_ARROW
                  Glowing: false
                Add Sound:
                  Material: END_CRYSTAL
                  Glowing: false
                Next Page:
                  Material: SPECTRAL_ARROW
                  Glowing: false
                Sound:
                  Materials:
                  - MUSIC_DISC_13
                  - MUSIC_DISC_CAT
                  - MUSIC_DISC_CHIRP
                  - MUSIC_DISC_BLOCKS
                  - MUSIC_DISC_FAR
                  - MUSIC_DISC_MALL
                  - MUSIC_DISC_MELLOHI
                  - MUSIC_DISC_STAL
                  - MUSIC_DISC_STRAD
                  - MUSIC_DISC_WARD
                  - MUSIC_DISC_WAIT
                  Glowing: false
                Save:
                  Material: GREEN_CONCRETE
                  Glowing: false
            
            Sound Inventory:
              Items:
                Sound:
                  Material: NOTE_BLOCK
                  Glowing: false
                Volume:
                  Material: GUNPOWDER
                  Glowing: false
                Pitch:
                  Material: REDSTONE
                  Glowing: false
                Category:
                  Material: MOJANG_BANNER_PATTERN
                  Glowing: false
                Delay:
                  Material: REPEATER
                  Glowing: false
                Radius:
                  Material: COMPASS
                  Glowing: false
                Ignores Toggle:
                  Enabled:
                    Material: BLUE_CONCRETE
                    Glowing: false
                  Disabled:
                    Material: LIGHT_GRAY_CONCRETE
                    Glowing: false
                Permission Required:
                  Material: WRITABLE_BOOK
                  Glowing: false
                Permission To Listen:
                  Material: WRITABLE_BOOK
                  Glowing: false
                Remove:
                  Material: RED_CONCRETE
                  Glowing: false
                Play:
                  Material: MUSIC_DISC_13
                  Glowing: false
                Done:
                  Default:
                    Material: GREEN_CONCRETE
                    Glowing: false
                  Parent:
                    Material: GREEN_CONCRETE
                    Glowing: false
            
            Input Getter Inventory:
              Input Item:
                Material: NETHER_STAR
                Glowing: false
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));

    public static final @NotNull ConfigurationHolder DEATH_TYPES = new ConfigurationHolder(SOUNDS_FOLDER.resolve("death types.yml"), manager, """
            # Assign sounds to play when players die for specific cause of deaths.
            #
            # To set a sound, just create a configuration section with the name of the cause of
            # death or just copy the example below.
            # Causes of death: https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/event/entity/EntityDamageEvent.DamageCause.html
            #
            # Example:
            #
            #MAGIC:
            #  Enabled: true
            #  Prevent Default Sound: true # This will prevent the default sound set in sounds.yml from playing.
            #  Sounds:
            #    # This should play for players who have a specific vip perm.
            #    '0':
            #      Delay: 0
            #      Options:
            #        Permission Required: 'vip.customdeathsound.magic'
            #        Radius: 15.5
            #      Pitch: 1.0
            #      Sound: ENTITY_WITHER_DEATH
            #      Volume: 1.0
            #    # Since this event should stop the regular death sound for whoever dies by magic,
            #    # another sound need to be set so players that aren't vip can hear the regular.
            #    '0':
            #      Delay: 0
            #      Options:
            #        Permission Required: 'player.everyplayerexceptvipshavethispermission'
            #        Radius: 0.0
            #      Pitch: 1.0
            #      Sound: ENTITY_WITHER_SPAWN
            #      Volume: 1.0
            #
            # Learn how to configure sounds in sounds.yml configuration.
            
            Version: '#VERSION#'
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));

    public static final @NotNull ConfigurationHolder GAME_MODES = new ConfigurationHolder(SOUNDS_FOLDER.resolve("game modes.yml"), manager, """
            # Set a sound to play when you change your gamemode.
            #
            # To set a sound, just create a configuration section with the name of the game mode
            # or just copy the sample below.
            # Game mode list: https://hub.spigotmc.org/javadocs/spigot/org/bukkit/GameMode.html
            #
            # Sample:
            #
            #CREATIVE: # The gamemode that you changed to.
            #  Cancellable: true
            #  Enabled: true
            #  Prevent Default Sound: true # This will prevent the default sound set on sounds.yml from playing.
            #  Sounds:
            #    '0':
            #      Delay: 0
            #      Options:
            #        Radius: 0
            #      Pitch: 1
            #      Sound: BLOCK_NOTE_BLOCK_PLING
            #      Volume: 10
            #
            # This is a small sample. You can add more gamemodes and more options
            # to the sound options.
            # Learn how to configure sounds in sounds.yml configuration.
            
            Version: '#VERSION#'
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));

    public static final @NotNull ConfigurationHolder HIT_SOUNDS = new ConfigurationHolder(SOUNDS_FOLDER.resolve("hit sounds.yml"), manager, """
            # Assign sounds to play when an entity hits another entity with a specific item on hand.
            #
            # Bukkit entity names: https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/entity/EntityType.html
            # Bukkit item names: https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Material.html
            #
            # You need to write when the sound will be played. To do that you need to use the following pattern:
            # <damager> hit <victim> holding <item>
            # The sound will be played when the damager hits the victim with the item.
            #
            # After you've chosen the entities and items and put them into the pattern, create a section with your
            #condition like the one below.
            #
            #PLAYER hit ZOMBIE holding IRON_SWORD: # This sound will play when a player hits a zombie holding an iron sword.
            #  Enabled: true
            #  Cancellable: true
            #  Prevent Other Sounds:
            #    Default Sound: true # This will prevent the default sound set on sounds.yml from playing.
            #    Other Conditions: true # If the hit event matches more than one condition, this will make so this is the only condition that will play a sound.
            #  Sounds:
            #    '0':
            #      Delay: 10
            #      Options:
            #        Radius: 16.0
            #      Pitch: 2.0
            #      Sound: 'ENTITY_ZOMBIE_ATTACK_IRON_DOOR'
            #      Volume: 1.0
            #
            # The pattern also supports criteria, like the ones found on commands.yml, chat sounds.yml, item clicked.yml, items held.yml and items swung.yml.
            # You have the following criteria: Any, Contains[], EndsWith[], Equals[], and StartsWith[].
            #
            # Examples:
            #
            #   If I want to play a sound when any kind of zombie hits any entity with any item, I would use the condition:
            #   Contains[ZOMBIE] hit Any holding Any
            #
            #   If I want to play a sound when a player hits any entity with any kind of sword, I would use the condition:
            #   PLAYER hit Any holding EndsWith[SWORD]
            #
            #   If I want to play a sound when a player hits any entity with any diamond item, I would use the condition:
            #   PLAYER hit Any holding StartsWith[DIAMOND]
            #
            # You can also use commas if you want to play the same sound for many criteria.
            #
            # Examples:
            #
            #   If I want to play the same sound when a player OR a zombie hits any entity with any item, I would use the condition:
            #   Equals[PLAYER,ZOMBIE] hit Any holding Any
            #
            #   If I want to play the same sound when any entity hits any kind of cow (Mushroom or not) or any kind of pig (Zombie or not) with any item, I would use the condition:
            #   Any hit Contains[COW,PIG] holding Any
            #
            #   If I want to play the same sound when a player hits any entity with any kind of sword, shovel or pickaxe, I would use the condition:
            #   PLAYER hit Any EndsWith[SWORD,SHOVEL,PICKAXE]
            #
            # Hope everything is clear, if you have any doubts of a condition that you wanna use but can't find how, contact me on discord:
            # https://discord.gg/eAHPbc3
            
            Version: '#VERSION#'
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));

    public static final @NotNull ConfigurationHolder ITEMS_CLICKED = new ConfigurationHolder(SOUNDS_FOLDER.resolve("items clicked.yml"), manager, """
            # Assign sounds to play when a player clicks on a specific item in an inventory.
            #
            # To set a sound, create a section with the name of the item.
            # Bukkit item names: https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Material.html
            #
            #IRON_SWORD: # This sound will play when a player clicks on an iron sword.
            #  Enabled: true
            #  Cancellable: true
            #  Prevent Other Sounds:
            #    Default Sound: true # This will prevent the default Inventory Click sound set on sounds.yml from playing.
            #    Other Criteria: true # If the click event matches more than one criteria, this will prevent the others from playing.
            #  Sounds:
            #    '0':
            #      Delay: 0
            #      Options:
            #        Radius: 0.0
            #      Pitch: 2.0
            #      Sound: 'ENTITY_ZOMBIE_ATTACK_IRON_DOOR'
            #      Volume: 1.0
            #
            # Items support criteria, like the ones found on commands.yml, chat sounds.yml, hit sounds.yml, items held.yml and items swung.yml.
            # You have the following criteria: Contains[], EndsWith[], Equals[], and StartsWith[].
            #
            # Examples:
            #
            #   If I want to play a sound for any kind of coral:
            #   Contains[CORAL]
            #
            #   If I want to play a sound for any kind of sword:
            #   EndsWith[SWORD]
            #
            #   If I want to play a sound for any diamond item:
            #   StartsWith[DIAMOND]
            #
            # You can also use commas if you want to play the same sound for many criteria.
            #
            # Examples:
            #
            #   If I want to play the same sound wools and carpets:
            #   Contains[WOOL,CARPET]
            #
            #   If I want to play the same sound for glass and glass panes:
            #   EndsWith[GLASS,GLASS_PANE]
            #
            #   If I want to play the same sound for furnaces and blast furnaces:
            #   Equals[FURNACE,BLAST_FURNACE]
            #
            #   If I want to play the same sound for iron and diamond items:
            #   StartsWith[IRON,DIAMOND]
            #
            # Hope everything is clear, if you have any doubts of a criteria that you wanna use but can't find how, contact me on discord:
            # https://discord.gg/eAHPbc3
            
            Version: '#VERSION'
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));

    public static final @NotNull ConfigurationHolder ITEMS_HELD = new ConfigurationHolder(SOUNDS_FOLDER.resolve("items held.yml"), manager, """
            # Assign sounds to play when a player holds a specific item in their hand.
            #
            # To set a sound, create a section with the name of the item.
            # Bukkit item names: https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Material.html
            #
            #IRON_SWORD: # This sound will play when a player holds an iron sword.
            #  Enabled: true
            #  Cancellable: true
            #  Prevent Other Sounds:
            #    Default Sound: true # This will prevent the default Change Held Item sound set on sounds.yml from playing.
            #    Other Criteria: true # If the item held event matches more than one criteria, this will prevent the others from playing.
            #  Sounds:
            #    '0':
            #      Delay: 0
            #      Options:
            #        Radius: 0.0
            #      Pitch: 2.0
            #      Sound: 'ENTITY_ZOMBIE_ATTACK_IRON_DOOR'
            #      Volume: 1.0
            #
            # Items support criteria, like the ones found on commands.yml, chat sounds.yml, hit sounds.yml, items clicked.yml and items swung.yml.
            # You have the following criteria: Contains[], EndsWith[], Equals[], and StartsWith[].
            #
            # Examples:
            #
            #   If I want to play a sound for any kind of coral:
            #   Contains[DIAMOND]
            #
            #   If I want to play a sound for any kind of sword:
            #   EndsWith[SWORD]
            #
            #   If I want to play a sound for any diamond item:
            #   StartsWith[DIAMOND]
            #
            # You can also use commas if you want to play the same sound for many criteria.
            #
            # Examples:
            #
            #   If I want to play the same sound wools and carpets:
            #   Contains[WOOL,CARPET]
            #
            #   If I want to play the same sound for glass and glass panes:
            #   EndsWith[GLASS,GLASS_PANE]
            #
            #   If I want to play the same sound for furnaces and blast furnaces:
            #   Equals[FURNACE,BLAST_FURNACE]
            #
            #   If I want to play the same sound for iron and diamond items:
            #   StartsWith[IRON,DIAMOND]
            #
            # Hope everything is clear, if you have any doubts of a criteria that you wanna use but can't find how, contact me on discord:
            # https://discord.gg/eAHPbc3
            
            Version: '#VERSION#'
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));

    public static final @NotNull ConfigurationHolder ITEMS_SWUNG = new ConfigurationHolder(SOUNDS_FOLDER.resolve("items swung.yml"), manager, """
            # Assign sounds to play when a player swings a specific item with their hand.
            #
            # To set a sound, create a section with the name of the item.
            # Bukkit item names: https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Material.html
            #
            #IRON_SWORD: # This sound will play when a player swings an iron sword.
            #  Enabled: true
            #  Cancellable: true
            #  Prevent Other Sounds:
            #    Default Sound: true # This will prevent the default Player Swing sound set on sounds.yml from playing.
            #    Other Criteria: true # If the hand swing event matches more than one criteria, this will prevent the others from playing.
            #  Sounds:
            #    '0':
            #      Delay: 0
            #      Options:
            #        Radius: 0.0
            #      Pitch: 2.0
            #      Sound: 'ENTITY_ZOMBIE_ATTACK_IRON_DOOR'
            #      Volume: 1.0
            #
            # Items support criteria, like the ones found on commands.yml, chat sounds.yml, hit sounds.yml, items clicked.yml and items held.yml.
            # You have the following criteria: Contains[], EndsWith[], Equals[], and StartsWith[].
            #
            # Examples:
            #
            #   If I want to play a sound for any kind of coral:
            #   Contains[DIAMOND]
            #
            #   If I want to play a sound for any kind of sword:
            #   EndsWith[SWORD]
            #
            #   If I want to play a sound for any diamond item:
            #   StartsWith[DIAMOND]
            #
            # You can also use commas if you want to play the same sound for many criteria.
            #
            # Examples:
            #
            #   If I want to play the same sound wools and carpets:
            #   Contains[WOOL,CARPET]
            #
            #   If I want to play the same sound for glass and glass panes:
            #   EndsWith[GLASS,GLASS_PANE]
            #
            #   If I want to play the same sound for furnaces and blast furnaces:
            #   Equals[FURNACE,BLAST_FURNACE]
            #
            #   If I want to play the same sound for iron and diamond items:
            #   StartsWith[IRON,DIAMOND]
            #
            # Hope everything is clear, if you have any doubts of a criteria that you wanna use but can't find how, contact me on discord:
            # https://discord.gg/eAHPbc3
            
            Version: '#VERSION#'
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));

    public static final @NotNull ConfigurationHolder LANGUAGE_EN_US = new ConfigurationHolder(LANG_FOLDER.resolve("Language EN-US.yml"), manager, """
            #Language EN-US
            #By Epicnicity322
            Version: '#VERSION#'
            
            Addons:
              Download:
                Error:
                  Not Found: '&cAddons for PlayMoreSounds v<version> were not found.'
                  Subtitle: '&7Something went wrong'
                  Title: '&4&lError'
                  Unknown: '&cAn unknown error occurred when downloading addons.'
                Downloading:
                  Already Exists: '&7An addons zip was found and deleted from temp folder. Downloading latest one...'
                  Subtitle:
                    Files: '&6Addons files...'
                    Info: '&6Info about addons...'
                  Title: '&cDownloading'
                  Unsupported Version: '&7The latest addons were downloaded, but they don''t support the PlayMoreSounds version you''re running, trying to download addons made for the current PlayMoreSounds version...'
                Success:
                  Subtitle: '&7Latest addons were downloaded'
                  Title: '&2Success'
              Error:
                Blocked: '&cAddons are currently being installed, wait until the installation process finishes to open the addon management inventory.'
                Not Found: '&cAddon with the name &f<addon>&c was not found. Use &7&n/<label> addon list&c to list all addons.'
              Install:
                Error: '&cSomething went wrong while installing the addon &4<addon>&c.'
                Installed: '&7<addon>&7 was installed.'
                Success: '&aAddon <addon>&a was installed successfully, restart your server so it can be loaded.'
              Inventory:
                Title:
                  Default: '&9&lInstalled Addons:'
                  Empty: '&c&lNo addons found'
                  Installer: '&2&lInstall Addons:'
                Items:
                  Addon:
                    Display Name: '&a&l<name>'
                    Lore: >-
                      &7Author(s):&8 <authors>
                      <line>&7Description:&8 <description>
                      <line>&7Version:&8 <version>
                      <line>&cClick to &4&n&luninstall&c.
                    To be uninstalled lore: >-
                      &7Author(s):&8 <authors>
                      <line>&7Description:&8 <description>
                      <line>&7Version:&8 <version>
                      <line>&fClick to &7&n&lcancel uninstallation&f.
                  Done:
                    Display Name: '&2&lDone'
                    Lore: '&7Click to exit.'
                  Info:
                    Display Name: '&d&lInfo'
                    Lore: '&7You have <addons> addons installed.'
                  Install:
                    Display Name: '&2&lInstall Addons'
                    Lore: ' &7Click to download latest addons from<line>&7PlayMoreSounds'' GitHub.'
                  Next Page:
                    Display Name: '&7&lNext Page'
                    Lore: '&7Click to go to page <to>.'
                  Previous Page:
                    Display Name: '&7&lPrevious Page'
                    Lore: '&7Click to go to page <to>.'
              List:
                Header: '&7Addons installed for PlayMoreSounds:'
                Separator: '&f, '
              Start:
                Error:
                  Already Started: '&cAddon <addon> was already started.'
                Success: '&aAddon <addon> was started successfully.'
              Stop:
                Error:
                  Already Stopped: '&cAddon <addon> was already stopped.'
                Success: '&aAddon <addon> was stopped successfully.'
              Uninstall:
                Cancel: '&aAddon <addon> &7&nwill no longer&a be uninstalled.'
                Confirmation:
                  Chat: '&7Type &f/<label> confirm&7 to confirm uninstallation of <addon> addon.'
                  Description: 'Uninstall <addon> addon'
                  Title: '&9&lUninstall &9<addon>&l?'
                Error:
                  Dependants:
                    Plural: '&cAddon <addon> can''t be uninstalled because it''s a dependency of the addons &f<dependants>&c. Uninstall those addons before this one.'
                    Singular: '&cAddon <addon> can''t be uninstalled because it''s a dependency of the addon &f<dependants>&c. Uninstall that addon before this one.'
                Success: '&aAddon <addon> &4&nwill be&a uninstalled when the server stops or restarts.'
            
            Confirm:
              Error:
                Nothing Pending: '&cThere is nothing pending to confirm.'
                Not Found: '&cA confirmation with id &7<id>&c was not found. Use &7&n/<label> list&c to see confirmations available.'
              Inventory:
                Items:
                  Cancel:
                    Display Name: '&4&lCancel'
                    Lore: '&cClick to cancel operation.'
                  Confirm:
                    Display Name: '&2&lConfirm'
                    Lore: '&aClick to confirm operation.'
              List:
                Confirmation: ' &f<id> &7- <description>'
                Header: '&8List of pending confirmations:'
            
            Description:
              Header: '&6&m------------&6[&9PlayMoreSounds v<version>&6]&m------------'
              Help: '&6Type "&7&n/<label> help&6" to see the list of commands.'
              No Permission: '&6You don''t have permission to use any commands.'
            
            Disc:
              Error:
                Not Found: '&cA disc with the ID "&7<id>&c" was not found.'
              Success: '&7Giving the disc &f<id>&7 to &f<target>&7.'
            
            General:
              And: and
              Description: description
              Everyone: Everyone
              Id: id
              Invalid Arguments: '&cIncorrect command syntax! Use "&7/&n<label> <label2> <args>&c".'
              Name: name
              No Permission: '&4You don''t have permission to do this!'
              Nobody Online: '&cThere are no online players on the server.'
              Not A Number: '&cThe value "&7<number>&c" is not a valid number!'
              Not A Player: '&cYou must be a player to do this.'
              Player: player
              Player Not Found: '&cThe player "&7<player>&c" was not found.'
              Prefix: '&6[&9PlayMoreSounds&6] '
              Target: target
              Unknown Command: '&cUnknown command. Use "&7&n/<label> help&c" to see the list of commands available to you.'
              World: world
              You: You
            
            Help:
              Addons: |-
                &e/<label> addons
                &7 > Opens a GUI that helps you install addons.
              Check: |-
                &e/<label> check [target]
                &7 > Checks if sounds are enabled.
              Confirm: |-
                &e/<label> confirm [id|page]
                &7 > Confirms something.
              Disc: |-
                &e/<label> disc <id> [target]
                &7 > Gives a configured custom disc.
              Editor: |-
                &e/<label> editor
                &7 > Opens a GUI that allows you to edit sounds in sounds.yml
              Footer: 'View more commands with &7&n/<label> help <next>'
              Header: 'PlayMoreSounds commands (Page <page> of <totalPages>):'
              Help: |-
                &e/<label> help
                &7 > Shows the description of commands.
              List: |-
                &e/<label> list [page] [--gui]
                &7 > Shows the sounds available on your version.
              Play: |-
                &e/<label> play <sound> [target] [vol] [pitch]
                &7 > Plays a sound.
              Region: |-
                &e/<label> region <create|info|list|remove|rename|set|teleport|wand>
                &7 > Regions command.
              Reload: |-
                &e/<label> reload
                &7 > Reloads configurations and events.
              Stop Sound: |-
                &e/<label> stopsound [target] [sounds]
                &7 > Stops sounds from playing.
              Toggle: |-
                &e/<label> toggle [target] [on|off]
                &7 > Enables or disables sounds from playing.
              Update: |-
                &e/<label> update [download] [--force]
                &7 > Checks and downloads updates.
            
            List:
              None: '&fNone'
              Separator: '&f, '
              And: '&f, and ' # Final separator of an enumeration.
              And Two: '&f and ' # Separator when there's only two elements in enumeration.
              Color: '&e'
              Alternate Color: '&8'
              Chat:
                Error:
                  Not Exists: '&cThe page &7<page>&c doesn''t exist! Max: <totalpages>.'
                Footer: '&f&l - &aView more sounds with "&f/&n<label> list <page>&a"'
                Header: '&aList of available sounds [Page <page> of <totalpages>]:'
                Sound Tooltip: '&5Click to play the sound &d<sound>'
              Inventory:
                Items:
                  Next Page:
                    Display Name: '&7&lNext page'
                    Lore: ' Click to go to page <var0>.'
                  Previous Page:
                    Display Name: '&7&lPrevious page'
                    Lore: ' Click to go to page <var0>.'
                  Sound:
                    Display Name: '&d&n<sound>'
                    Lore: ' Click to play this sound.'
                  Stop Sound:
                    Display Name: '&6&lStop Sounds'
                    Lore: ' Stop all currently playing sounds.'
                Title: '&8List of sounds, page &c<var0>&8 of &c<var1>&8'
              Page: page
            
            Play:
              Error:
                Invalid Sound: '&cThe value "&7<sound>&c" has invalid sound characters.'
                Not A Section: '&cThe section "&7<section>&c" in the file &7<file>&c is not a valid sound!'
                Unauthorized: '&cYou can''t go in that folder!'
                Unavailable: '&cThe sound <sound> is not available in this minecraft version.'
              Pitch: pitch
              Sound: sound
              Success:
                Config: '&7Playing the sound &f<sound>&7 of the file &f<file>&7 to &f<player>&7.'
                Default: '&7Playing the sound &f<sound>&7 with volume &f<volume>&7 and pitch &f<pitch>&7 to &f<player>&7.'
              Volume: volume
            
            Region:
              Create:
                Default Description: A sound playing region.
                Error:
                  Already Exists: '&cThis name was already taken, choose another.'
                  Default: '&cSomething went wrong while creating the region "&7<name>&c".'
                  Different Worlds: '&cYour selections are in different worlds!'
                  Max Area: '&cThe selected area exceeds the maximum of <max> blocks.'
                  Max Regions: '&cYou cannot create more than <max> regions.'
                  Not Selected: '&cYou did not select positions, type &7&n/<label> <label2> wand&c to get the region selection tool.'
                Success: '&aThe region &7<name>&a was created successfully. Use &e&n/<label> <label2> set sounds&a to add sounds to this region.'
              General:
                Error:
                  Illegal Characters: '&cRegion names can only have alpha-numeric characters.'
                  Max Name Characters: '&cRegion names cannot be longer than <max> characters.'
                  Not Found:
                    Name: '&cNo region with that name was found. Type &7/<label> <label2> list&c to see the list of regions.'
                    UUID: '&cNo region with that UUID was found. Type &7/<label> <label2> list&c to see the list of regions.'
                  Save: '&cSomething went wrong while saving <name> region.'
              Info:
                Creation Date: '&7Creation Date:&f <date>'
                Description: '&7Description:&f <description>'
                Error:
                  No Regions: '&7There are no regions on this location.'
                Header: '&8Information of the region &f<name>&8:'
                Id: '&7UUID:&f <uuid>'
                Owner: '&7Owner:&f <owner>'
                World: '&7World:&f <world>'
              List:
                Error:
                  No Regions: '&c<targets> have no regions.'
                  Not Exists: '&cThe page &7<page>&c doesn''t exist! Max: <totalPages>.'
                  Others: '&4You can not list regions made by other players.'
                Footer: '&8Type &7/<label> <label2> <label3> <label4> <next>&8 to see more regions.'
                Header:
                  Default: '&8Your regions [Page <page> of <totalPages>]:'
                  Player: '&8Regions of <targets> [Page <page> of <totalPages>]:'
                Region: '&7- <name>: &f<uuid>'
              Region: region
              Remove:
                Confirm: '&aType &7/<label> confirm&a to confirm the removal of the region &7<region>&a.'
                Description: Delete the region <region>
                Success: '&aThe region &7<region>&a was deleted successfully.'
              Rename:
                Error:
                  Already Exists: '&cThe new name was already taken, chose another.'
                  Same: '&cThe new name is not different than the previous.'
                New Name: new name
                Success: '&aThe region <region> was renamed to &7<newName>&a.'
              Select:
                Error:
                  Overlap: '&cAn already existing region is on that location!'
              Set:
                Description:
                  Error:
                    Max Characters: '&cRegion descriptions cannot be longer than 100 characters.'
                  Success: '&aDescription of <region> region was set to &7<description>&a.'
                Select:
                  Error:
                    Not A World: '&cThe value &7<value>&c is not a valid world.'
                  Position:
                    First: '&6First position selected! World: &e<w>&6, X: &e<x>&6, Y: &e<y>&6, Z: &e<z>&6.'
                    Second: '&6Second position selected! World: &e<w>&6, X: &e<x>&6, Y: &e<y>&6, Z: &e<z>&6.'
                Sounds:
                  Editing:
                    Default: '&7Editing sounds of region: &f<region>&7.'
                    Multiple: '&7Editing sounds of first region found at your location: &f<region>&7.'
                  Error:
                    No Regions: '&cNo regions found at this location. Use &7/<label> <label2> set <label4> <region>&c to edit sounds of a specific region.'
                    No Owning Regions: '&cYou don''t own any regions at this location.'
                  Inventory:
                    Items:
                      Enter Sound:
                        Display Name: '&a&lEnter Sound'
                        Lore: >-
                          &7 The sound that plays when someone
                          <line>&7enters &f<region>&7 region.
                      Loop Sound:
                        Display Name: '&8&lLoop Sound'
                        Lore: >-
                          &7 The sound that plays repeatedly
                          <line>&7when someone is in &f<region>&7
                          <line>&7region.
                      Leave Sound:
                        Display Name: '&c&lLeave Sound'
                        Lore: >-
                          &7 The sound that plays when someone
                          <line>&7leaves &f<region>&7 region.
                      Edit:
                        Display Name: '&9&lEdit'
                        Lore: '&7Edit <sound>&7.'
                      Remove:
                        Display Name: '&9&lEdit'
                        Lore: '&7Edit <sound>&7.'
              Teleport:
                Success: '&aYou were teleported to region <region>.'
              Wand:
                Error:
                  Config: '&cYou are missing settings on your configuration. Wand could not be given.'
                Success: '&6Selection tool: Left-click selects first position and Right-click selects second position.'
            
            Reload:
              Error: '&cSomething went wrong while reloading config. PlayMoreSounds must be shut down immediately.'
              Success: '&7Configuration reloaded.'
            
            Resource Packs:
              Failed Notice: '&cResource Pack download failed. If you want this server''s full experience, please re-join to try the download again. If this error persists, please contact an administrator.'
              Kick Message:
                Declined: "&cYou must accept the resource pack to play on this server."
                Download Fail: "&cSomething went wrong while downloading the resource pack. Please try joining again."
              Request Message: '&ePlease download the resource pack to continue.'
            
            Editor Inventory:
              Config: '<config>' # Invalid args message: /pms editor <config>
              Unknown Config: '&cNo editable configuration named &7"<var0>"&c was found.\\n&cEditable configurations: &f<var1>'
              Items:
                Next Page:
                  Display Name: '&e&lNext page'
                  Lore: '&7Click to go to page <var0>.'
                Previous Page:
                  Display Name: '&e&lPrevious page'
                  Lore: '&7Click to go to page <var0>.'
                Rich Sound:
                  Display Name: '&5&l<var0>'
                  Lore: '&7Click to edit this rich sound.'
              Title:
                Default: '&5Sounds in &d<var0>'
                Empty: '&4No sounds in &c<var0>'
            
            Rich Sound Inventory:
              Items:
                Status:
                  Enabled:
                    Display Name: '&a&lEnabled'
                    Lore: '&7This sound is enabled and will<line>&7play normally.'
                  Disabled:
                    Display Name: '&4&lDisabled'
                    Lore: >-
                      &7 This sound is disabled and will
                      <line>&7not play. Events that play this
                      <line>&7sound will be unregistered on
                      <line>&7plugin reload.
                Info:
                  Display Name: '&8&lInfo'
                  Lore: >-
                    &7Name:&f <name>
                    <line>&7Config:&f <config>
                    <line>&7Child Sounds:&f <child-amount>
                Cancellable:
                  Display Name: '&c&lCancellable'
                  Lore: >-
                    &7Current:&f <value>
                    <line>&7Cancellable helps add compatibility
                    <line>&7with other plugins.
                Previous Page:
                  Display Name: '&e&lPrevious page'
                  Lore: '&7Click to go to page <value>.'
                Add Sound:
                  Display Name: '&2&lChild Sounds'
                  Lore: >-
                    &7Current page: &f<value>
                    <line>&8Click to add a new child sound.
                Next Page:
                  Display Name: '&e&lNext page'
                  Lore: '&7Click to go to page <value>.'
                Sound:
                  Display Name: '&5&lSound <id>'
                  Lore: >-
                    &7Sound:&f <sound>
                    <line>&7Volume:&f <volume>
                    <line>&7Pitch:&f <pitch>
                    <line>&8Click to edit or remove.
                Save:
                  Error: '&cFailed to save the sound <richsound> to <config>.'
                  Display Name: '&2&lSave'
                  Lore: >-
                    &7Click to save this sound to the
                    <line>&7configuration <value>.
              Title: '&1Rich Sound: &9<richsound>'
            
            Sound Inventory:
              Items:
                Sound:
                  Display Name: '&5&lSound'
                  Lore: >-
                    &7Current:&f <value>
                    <line>&7The sound that will play. Can either be a
                    <line>&7sound from &n/pms list&7 or a custom sound.
                  Input:
                    Invalid: '&cThe sound input is not a valid namespaced key!'
                    Title: '&5Input new sound'
                Volume:
                  Display Name: '&8&lVolume'
                  Lore: >-
                    &7Current:&f <value>
                    <line>&7The volume of this sound, it's
                    <line>&7noticeable only when it's a decimal.
                    <line>&7A big volume is recommended if this
                    <line>&7is a region sound.
                  Input:
                    Invalid: '&cThe volume input is not a valid float number!'
                    Title: '&8Input new volume'
                Pitch:
                  Display Name: '&4&lPitch'
                  Lore: >-
                    &7Current:&f <value>
                    <line>&7The pitch of this sound. Values
                    <line>&7greater than 2 have no difference.
                  Input:
                    Invalid: '&cThe pitch input is not a valid float number!'
                    Title: '&4Input new pitch'
                Category:
                  Display Name: '&e&lCategory'
                  Lore: >-
                    &7Current:&f <value>
                    <line>&7The music category this sound is
                    <line>&7gonna play. Available categories:
                    <line>&fAMBIENT&7, &fBLOCK&7, &fHOSTILE&7, &fMASTER&7,
                    <line>&fMUSIC&7, &fNEUTRAL&7, &fPLAYER&7, &fRECORD&7,
                    <line>&fVOICE&7 and &fWEATHER&7.
                  Input:
                    Invalid: '&cThe category input was not found! Check available sounds.txt file to see available categories.'
                    Title: '&eInput new category'
                Delay:
                  Display Name: '&c&lDelay'
                  Lore: >-
                    &7Current:&f <value>
                    <line>&7Time in ticks to wait before playing
                    <line>&7the sound.
                  Input:
                    Invalid: '&cThe delay input is not a valid ''long'' number!'
                    Title: '&cInput new delay'
                Radius:
                  Display Name: '&3&lRadius'
                  Lore: >-
                    &7Current:&f <value>
                    <line>&7Radius in blocks the sound can be heard
                    <line>&f-&7 Use 0 for no radius.
                    <line>&f-&7 Use -1 for everyone online.
                    <line>&f-&7 Use -2 for everyone in the world.
                  Input:
                    Invalid: '&cThe radius input is not a valid ''double'' number!'
                    Title: '&3Input new radius'
                Ignores Toggle:
                  Enabled:
                    Display Name: '&f&lIgnoring Toggle'
                    Lore: >-
                      &7This sound will play even when players
                      <line>&7disabled their sounds with command
                      <line>&7&n/pms toggle&7.
                  Disabled:
                    Display Name: '&f&lNot Ignoring Toggle'
                    Lore: >-
                      &7This sound will respect players that
                      <line>&7disabled their sounds with command
                      <line>&7&n/pms toggle&7.
                Permission Required:
                  Display Name: '&9&lPermission Required'
                  Lore: >-
                    &7Current:&f <value>
                    <line>&7The permission required to play this
                    <line>&7sound.
                    <line>&7Input 'null' for no permission.
                  Input:
                    Title: '&9Permission required'
                Permission To Listen:
                  Display Name: '&9&lPermission To Listen'
                  Lore: >-
                    &7Current:&f <value>
                    <line>&7The permission other players need in
                    <line>&7order to hear the sound.
                    <line>&7Input 'null' for no permission.
                  Input:
                    Title: '&9Permission to listen'
                Remove:
                  Display Name: '&4&lRemove'
                  Lore: '&7Remove this sound from <value>.'
                Play:
                  Display Name: '&6&lPlay'
                  Lore: '&7Click to play &f<value>&7.'
                Done:
                  Default:
                    Display Name: '&2&lDone'
                    Lore: '&7Click to finish editing this sound.'
                  Parent:
                    Display Name: '&2&lDone'
                    Lore: '&7Click to save and go back to &f<value>&7.'
              Title:
                Default: '&1Editing sound &9<id>'
                Parent: '&1Sound &9<id>&1 of <richsound>'
            
            Stop Sound:
              Success:
                All: '&7Stopped all sounds playing to &f<target>&7.'
                Default: '&7Stopped &f<sounds>&7 sounds playing to &f<target>&7.'
            
            Toggle:
              Check:
                Disabled:
                  Default: '&cYour sounds are disabled.'
                  Player: '&cSounds of &f<target>&c are disabled.'
                Enabled:
                  Default: '&aYour sounds are enabled.'
                  Player: '&aSounds of &f<target>&a are enabled.'
              Disabled:
                Default: '&cYour sounds were toggled to off!'
                Player: '&cToggled the sounds of &f<target>&c to off!'
              Enabled:
                Default: '&aYour sounds were toggled to on!'
                Player: '&aToggled the sounds of &f<target>&a to on!'
            
            Update:
              Available: '&2PlayMoreSounds v<var0> is available. Download the latest version using &7&n/pms update download&a.'
              Check: '&eChecking for updates...'
              Download:
                Checking: '&7Checking if an update is available for download...'
                Confirmation:
                  Not Latest:
                    Deleted: '&aOlder downloaded version of PlayMoreSounds was deleted.'
                    Description: 'Delete the downloaded update with older version.'
                  Not Supported:
                    Deleted: '&aUnsupported downloaded version of PlayMoreSounds was deleted.'
                    Description: 'Delete the unsupported update.'
                Deleted Downloaded: '&7A previous download was found. Deleting it and downloading again.'
                Downloading:
                  Default: '&7Release &2<var0>&7 was found and is being downloaded.'
                  Forcefully: '&7Downloading latest version available of PlayMoreSounds...'
                Error:
                  Not Latest: '&cYou've downloaded PlayMoreSounds version &f<var0>&c, which is older than the current installed version: &f<var1>&c. Type &f&n/pms confirm&c to delete the older version.'
                  Not Supported: '&cThe downloaded update was made for <var0> &f<var1>&c and you are currently using <var0> &f<var2>&c. If you proceed to install this version, PlayMoreSounds will stop working on your server. Type &f&n/pms confirm&c to delete the unsupported version.'
                  Jar Not Found: '&cA release was found, but there was no jar file available to download!'
                Success: '&2PlayMoreSounds v<var0>&a was downloaded successfully and will be installed the next time you restart your server.'
              Error:
                Default: '&cSomething went wrong while using updater.'
                Offline: '&cYou are offline or GitHub.com is down.'
                Timeout: '&cTook too long to establish a connection.'
              Not Available: '&eNo updates available.'
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));

    public static final @NotNull ConfigurationHolder LANGUAGE_ES_LA = new ConfigurationHolder(LANG_FOLDER.resolve("Language ES-LA.yml"), manager, """
            #Idioma ES-LA
            #Traductor: Epicnicity322
            Version: '#VERSION#'
            
            Addons:
              Download:
                Error:
                  Not Found: '&cNo se encontraron addons para PlayMoreSounds v<version>.'
                  Subtitle: '&7Algo salió mal'
                  Title: '&4&lError'
                  Unknown: '&cSe produjo un error desconocido al descargar addons.'
                Downloading:
                  Already Exists: '&7Ya se ha descargado un zip de addons antes, eliminando y descargando el más reciente.'
                  Subtitle:
                    Files: '&6Archivos de addons...'
                    Info: '&6Información de addons...'
                  Title: '&cDescargando'
                  Unsupported Version: '&7Se han descargado los últimos addons, pero parece que no son compatibles con la versión actual de PlayMoreSounds, descargando addons hechos para la versión actual...'
                Success:
                  Subtitle: '&7Últimos addons descargados'
                  Title: '&2Éxito'
              Error:
                Blocked: '&cSe están instalando addons, espere hasta que finalice el proceso de instalación antes de abrir el inventario de administración de addons.'
                Not Found: '&cAddon llamado &f<addon>&c no encontrado. Use &7&n/<label> addon list&c para enumerar todos los addons.'
              Install:
                Error: '&cAlgo salió mal al instalar el addon &4<addon>&c.'
                Installed: '&7<addon>&7 fue instalado.'
                Success: '&aAddon <addon>&a se ha instalado correctamente, reinicie su servidor para que se cargue.'
              Inventory:
                Title:
                  Default: '&9&lAddons Instalados:'
                  Empty: '&c&lAddons no encontrados'
                  Installer: '&2&lInstalar Addons:'
                Items:
                  Addon:
                    Display Name: '&a&l<name>'
                    Lore: >-
                      &7Autor(es):&8 <authors>
                      <line>&7Descripción:&8 <description>
                      <line>&7Versión:&8 <version>
                      <line>&cHaga clic para &4&n&ldesinstalar&c.
                    To be uninstalled lore: >-
                      &7Autor(es):&8 <authors>
                      <line>&7Descripción:&8 <description>
                      <line>&7Versión:&8 <version>
                      <line>&fHaga clic para &7&n&lcancelar la desinstalación&f.
                  Done:
                    Display Name: '&2&lHecho'
                    Lore: '&7Haga clic para salir.'
                  Info:
                    Display Name: '&d&lInformación'
                    Lore: '&7Tiene <addons> addons instalados.'
                  Install:
                    Display Name: '&2&lInstalar Addons'
                    Lore: ' &7Haga clic para descargar los últimos addons<line>de GitHub de PlayMoreSounds.'
                  Next Page:
                    Display Name: '&7&lPágina Siguiente'
                    Lore: '&7Haga clic para ir a la página <to>.'
                  Previous Page:
                    Display Name: '&7&lPágina Anterior'
                    Lore: '&7Haga clic para ir a la página <to>.'
              List:
                Header: '&7Addons instalados en PlayMoreSounds:'
                Separator: '&f, '
              Start:
                Error:
                  Already Started: '&cAddon <addon> ya se ha iniciado.'
                Success: '&aAddon <addon> inició con éxito.'
              Stop:
                Error:
                  Already Stopped: '&cAddon <addon> ya ha sido detenido.'
                Success: '&aAddon <addon> se detuvo con éxito.'
              Uninstall:
                Cancel: '&aAddon <addon> &7&nya no&a se desinstalará.'
                Confirmation:
                  Chat: '&Escriba &f/<label> confirm&7 para confirmar la desinstalación del addon <addon>.'
                  Description: 'Desinstalar addon <addon>'
                  Title: '&9&l¿Desinstalar &9<addon>&l?'
                Error:
                  Dependants:
                    Plural: '&cAddon <addon> no se puede desinstalar porque es una dependencia de los addons &f<dependants>&c. Desinstale esos complementos antes de este.'
                    Singular: '&cAddon <addon> no se puede desinstalar porque es una dependencia del addon &f<dependants>&c. Desinstala ese complemento antes de este.'
                Success: '&aAddon <addon> &4&nserá&a desinstalado cuando el servidor se apaga o se reinicia.'
            
            Confirm:
              Error:
                Nothing Pending: '&cNo hay nada pendiente de confirmar.'
                Not Found: '&cNo se encontró una confirmación con id &7<id>&c. Use &7&n/<label> list&c para ver las confirmaciones pendientes.'
              Inventory:
                Items:
                  Cancel:
                    Display Name: '&4&lCancelar'
                    Lore: '&cHaga clic para cancelar la operación.'
                  Confirm:
                    Display Name: '&2&lConfirmar'
                    Lore: '&aHaga clic para confirmar la operación.'
              List:
                Confirmation: ' &f<id> &7- <description>'
                Header: '&8Lista de confirmaciones pendientes:'
            
            Description:
              Header: '&6&m------------&6[&9PlayMoreSounds v<version>&6]&m------------'
              Help: '&6Use "&7&n/<label> help&6" para ver la lista de comandos.'
              No Permission: '&6No tiene permiso para usar ningún comando.'
            
            Disc:
              Error:
                Not Found: '&cNo se encontró un disco con el ID "&7<id>&c".'
              Success: '&7Dando el disco &f<id>&7 a &f<target>&7.'
            
            General:
              And: y
              Description: descripción
              Everyone: Todos
              Id: id
              Invalid Arguments: '&c¡Sintaxis de comando incorrecta! Use "&7/&n<label> <label2> <args>&c".'
              Name: nombre
              No Permission: '&4¡No tienes permiso para hacer esto!'
              Nobody Online: '&cNo hay jugadores en línea en el servidor.'
              Not A Number: '&c¡El valor "&7<number>&c" no es un número válido!'
              Not A Player: '&cDebes ser un jugador para hacer esto.'
              Player: jugador
              Player Not Found: '&cEl jugador "&7<player>&c" no fue encontrado.'
              Prefix: '&6[&9PlayMoreSounds&6] '
              Target: objetivo
              Unknown Command: '&cComando desconocido. Use "&7&n/<label> help&c" para ver la lista de comandos disponibles para usted.'
              World: mundo
              You: Tú
            
            Help:
              Addons: |-
                &e/<label> addons
                &7 > Abre una GUI que le ayuda a instalar addons.
              Check: |-
                &e/<label> check [objetivo]
                &7 > Comprueba se sonidos están activados.
              Confirm: |-
                &e/<label> confirm [id|page]
                &7 > Confirma algo.
              Disc: |-
                &e/<label> disc <id> [objetivo]
                &7 > Da un disco personalizado configurado.
              Footer: 'Ver más comandos con &7&n/<label> help <next>'
              Header: 'Comandos de PlayMoreSounds (Página <page> de <totalPages>):'
              Help: |-
                &e/<label> help [comando]
                &7 > Muestra la descripción de los comandos.
              List: |-
                &e/<label> list [página] [--gui]
                &7 > Muestra los sonidos disponibles en su versión.
              Play: |-
                &e/<label> play <sonido> [objetivo] [vol] [tom]
                &7 > Reproduce un sonido.
              Region: |-
                &e/<label> region <create|info|list|remove|rename|set|teleport|wand>
                &7 > Comando de regiones.
              Reload: |-
                &e/<label> reload
                &7 > Recargar configuraciones y eventos.
              Stop Sound: |-
                &e/<label> stopsound [objetivo] [sonidos]
                &7 > Detiene los sonidos que están reproduciendo.
              Toggle: |-
                &e/<label> toggle [objetivo] [on|off]
                &7 > Habilita o deshabilita la reproducción de sonidos.
              Update: |-
                &e/<label> update [download] [--force]
                &7 > Comprueba y descarga actualizaciones.
            
            List:
              Chat:
                Alternate Color: '&8'
                Color: '&e'
                Error:
                  Not Exists: '&c¡La página &7<page>&c no existe! Max: <totalpages>.'
                Footer: '&f&l - &aVer más sonidos con "&f/&n<label> list <page>&a"'
                Header: '&aLista de sonidos disponibles [Página <page> de <totalpages>]:'
                Separator: '&f, '
                Sound Tooltip: '&5Haz clic para reproducir<line> el sonido &d<sound>'
              Inventory:
                Items:
                  Next Page:
                    Display Name: '&7&lPágina siguiente'
                    Lore: ' Haga clic para ir a la página <var0>.'
                  Previous Page:
                    Display Name: '&7&lPágina anterior'
                    Lore: ' Haga clic para volver a la página <var0>.'
                  Sound:
                    Display Name: '&d&n<var0>'
                    Lore: ' Haga clic para reproducir ese sonido.'
                  Stop Sound:
                    Display Name: '&6&lDetener Sonidos'
                    Lore: ' Detiene todos los sonidos que se<line> están reproduciendo actualmente.'
                Title: '&8Lista de sonidos, página &c<var0>&8 de &c<var1>&8'
              Page: página
            
            Play:
              Error:
                Invalid Sound: '&cEl valor "&7<sound>&c" tiene caracteres de sonido no válidos.'
                Not A Section: '&c¡La sección "&7<section>&c" en el archivo &7<file>&c no es un sonido valido!'
                Unauthorized: '&c¡No puedes ingresar a esa carpeta!'
                Unavailable: '&cEl sonido <sound> no está disponible en esta versión de Minecraft.'
              Pitch: tono
              Sound: sonido
              Success:
                Config: '&7Tocando el sonido &f<sound>&7 del archivo &f<file>&7 a &f<player>&7.'
                Default: '&7Tocando el sonido &f<sound>&7 con volumen &f<volume>&7 y tono &f<pitch>&7 a &f<player>&7.'
              Volume: volumen
            
            Region:
              Create:
                Default Description: Una región de reproducción de sonido.
                Error:
                  Already Exists: '&cEste nombre ya se ha utilizado, elija otro.'
                  Default: '&cAlgo salió mal al crear la región "&7<name>&c".'
                  Different Worlds: '&c¡Tus selecciones están en mundos diferentes!'
                  Max Area: '&cEl área seleccionada excede el máximo de <max> bloques.'
                  Max Regions: '&cNo puede crear más de <max> regiones.'
                  Not Selected: '&cNo ha seleccionado ninguna posición, use &7&n/<label> <label2> wand&c para obtener la herramienta de selección.'
                Success: '&aLa región &7<name>&a se creó con éxito.'
              General:
                Error:
                  Illegal Characters: '&cLos nombres de región solo pueden tener caracteres alfanuméricos.'
                  Max Name Characters: '&cLos nombres de región no pueden tener más de <max> caracteres.'
                  Not Found:
                    Name: '&cNo se encontró ninguna región con ese nombre. Use &7/<label> <label2> list&c para ver la lista de regiones.'
                    UUID: '&cNo se encontró ninguna región con este UUID. Use &7/<label> <label2> list&c para ver la lista de regiones.'
                  Save: '&cAlgo salió mal al guardar la región <name>.'
              Info:
                Creation Date: '&7Fecha de creación:&f <date>'
                Description: '&7Descripción:&f <description>'
                Error:
                  No Regions: '&7No hay regiones en esa ubicación.'
                Header: '&8Información de la región &f<name>&8:'
                Id: '&7UUID:&f <uuid>'
                Owner: '&7Propietario:&f <owner>'
                World: '&7Mundo:&f <world>'
              List:
                Error:
                  No Regions: '&c<targets> no tiene regiones.'
                  Not Exists: '&c¡La página &7<page>&c no existe! Max: <totalPages>.'
                Footer: '&8Use &7/<label> <label2> <label3> <label4> <next>&8 para ver más regiones.'
                Header:
                  Default: '&8Sus regiones [Página <page> de <totalPages>]:'
                  Player: '&8Regiones de <targets> [Página <page> de <totalPages>]:'
                Region: '&7- <name>: &f<uuid>'
              Region: región
              Remove:
                Confirm: '&aUse &7/<label> confirm&a para confirmar la eliminación de la región &7<region>&a.'
                Description: Eliminar la región <region>
                Success: '&aLa región &7<region>&a ha sido eliminado exitosamente.'
              Rename:
                Error:
                  Already Exists: '&cEl nuevo nombre ya se ha utilizado, elija otro.'
                  Same: '&cEl nuevo nombre no es diferente del anterior.'
                New Name: nuevo nombre
                Success: '&aLa región <region> ha sido renombrado a &7<newName>&a.'
              Select:
                Error:
                  Overlap: '&c¡Una región ya existente está en esa ubicación!'
              Set:
                Description:
                  Error:
                    Max Characters: '&cLas descripciones de región no pueden tener más de 100 caracteres.'
                  Success: '&aDescripción de la región <region> se estableció en &7<description>&a.'
                Select:
                  Error:
                    Not A World: '&cEl valor &7<value>&c no es un mundo válido.'
                  Position:
                    First: '&6¡Primera posición seleccionada! Mundo: &e<w>&6, X: &e<x>&6, Y: &e<y>&6, Z: &e<z>&6.'
                    Second: '&6¡Segunda posición seleccionada! Mundo: &e<w>&6, X: &e<x>&6, Y: &e<y>&6, Z: &e<z>&6.'
              Teleport:
                Success: '&aHas sido teletransportado a la región <region>.'
              Wand:
                Error:
                  Config: '&cLe faltan configuraciones en su configuración. No se pudo crear la herramienta de selección.'
                Success: '&6Herramienta de selección: Clic-izquierdo selecciona la primera posición y clic-derecho selecciona la segunda posición.'
            
            Reload:
              Error: '&cAlgo salió mal al recargar la configuración. PlayMoreSounds debe desactivarse de inmediato.'
              Success: '&7Configuración recargada.'
            
            Resource Packs:
              Error: '&cAlgo salió mal al preguntarle al jugador <player> que descargue el paquete de texturas. Por favor, intente con otra URL.'
              Download Failed:
                Failed: '&cLa descarga de la textura falló. Si desea la experiencia completa de este servidor, vuelva a iniciar sesión para intentar la descarga nuevamente. Si el error persiste, póngase en contacto con un administrador.'
                Administrator: '&cEl jugador <player> intentó unirse pero no pudo descargar la textura. Escriba &7&n/pms confirm&c para permitir que este jugador se una sin una textura.'
                Confirmation: 'Permitir que <player> se una'
              Kick Message:
                Declined: '&cDebes estar usando una textura para jugar en ese servidor.'
                Download Fail: '&cAlgo salió mal al descargar la textura. Intente descargar iniciando sesión nuevamente.'
              Request Message: '&eDescargue la textura para continuar.'
            
            Stop Sound:
              Success:
                All: '&7Se han detenido todos los sonidos de &f<target>&7.'
                Default: '&7Se detuvieron los sonidos de &f<sounds>&7 para &f<target>&7.'
            
            Toggle:
              Check:
                Disabled:
                  Default: '&cTus sonidos están desactivados.'
                  Player: '&cLos sonidos de &f<target>&c están desactivados.'
                Enabled:
                  Default: '&aTus sonidos están activados.'
                  Player: '&aLos sonidos de &f<target>&c están activados.'
              Disabled:
                Default: '&c¡Tus sonidos han sido desactivados!'
                Player: '&c¡Los sonidos de &f<target>&c han sido desactivados!'
              Enabled:
                Default: '&a¡Tus sonidos han sido activados!'
                Player: '&a¡Los sonidos de &f<target>&a han sido desactivados!'
            
            Update:
              Available: '&2PlayMoreSounds v<var0> está disponible. Descargue la última versión en spigotmc.org.'
              Check: '&eBuscando actualizaciones...'
              Download:
                Checking: '&7Verificando si existe alguna actualización disponible para descargar...'
                Confirmation:
                  Not Latest:
                    Deleted: '&aLa versión inferior que fue descargada ha sido eliminada.'
                    Description: 'Eliminar la actualización que tiene una versión inferior.'
                  Not Supported:
                    Deleted: '&aLa actualización no compatible de PlayMoreSounds fue eliminada.'
                    Description: 'Eliminar la actualización no compatible.'
                Deleted Downloaded: '&7Ya se encontró una descarga de una actualización. Borrándolo y volviendo a descargar.'
                Downloading:
                  Default: '&7Se ha encontrado una actualización y se está descargando.'
                  Forcefully: '&7Descargando la última versión de PlayMoreSounds...'
                Error:
                  Not Latest: '&cHa descargado PlayMoreSounds de versión &f<downloaded>&c, que es anterior a la versión instalada actualmente: &f<current>&c. Use &f&n/pms confirm&c para eliminar la versión anterior.'
                  Not Supported: '&cLa actualización descargada fue desarrollada para Spigot &f<apiversion>&c y estás usando &f<current>&c. Si continúa con la instalación de esta versión, PlayMoreSounds dejará de funcionar en su servidor. Use &f&n/pms confirm&c para eliminar la versión no compatible.'
                Success: '&aPlayMoreSounds v<version> se ha descargado con éxito y se instalará la próxima vez que reinicie su servidor.'
              Error:
                Default: '&cAlgo salió mal al usar el actualizador.'
                Offline: '&cEstá desconectado o GitHub.com está caído.'
                Timeout: '&cTomó demasiado tiempo para establecer una conexión.'
              Not Available: '&eNo hay actualizaciones disponibles.'
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));

    public static final @NotNull ConfigurationHolder LANGUAGE_PT_BR = new ConfigurationHolder(LANG_FOLDER.resolve("Language PT-BR.yml"), manager, """
            #Linguagem PT-BR
            #Tradutor: Epicnicity322
            Version: '#VERSION#'
            
            Addons:
              Download:
                Error:
                  Not Found: '&cAddons para PlayMoreSounds v<version> não foram encontrados.'
                  Subtitle: '&7Aconteceu algo de errado'
                  Title: '&4&lErro'
                  Unknown: '&cUm erro desconhecido ocorreu ao baixar os addons.'
                Downloading:
                  Already Exists: '&7Um zip de addons já foi baixado anteriormente, deletando e baixando o mais recente.'
                  Subtitle:
                    Files: '&6Arquivos de addons...'
                    Info: '&6Informação de addons...'
                  Title: '&cBaixando'
                  Unsupported Version: '&7Os addons mais recentes foram baixados, mas parece que eles não suportam a versão atual do PlayMoreSounds, baixando addons feitos para a versão atual...'
                Success:
                  Subtitle: '&7Addons mais recentes baixados'
                  Title: '&2Sucesso'
              Error:
                Blocked: '&cAddons estão sendo instalados, espere até que o processo de instalação termine antes de abrir o inventário de gerenciamento de addons.'
                Not Found: '&cAddon de nome &f<addon>&c não foi encontrado. Use &7&n/<label> addon list&c para listar todos os addons.'
              Install:
                Error: '&cAlgo de errado ocorreu ao instalar o addon &4<addon>&c.'
                Installed: '&7<addon>&7 foi instalado.'
                Success: '&aAddon <addon>&a foi instalado com sucesso, reinicie seu servidor para que seja carregado.'
              Inventory:
                Title:
                  Default: '&9&lAddons Instalados:'
                  Empty: '&c&lAddons não encontrados'
                  Installer: '&2&lInstalar Addons:'
                Items:
                  Addon:
                    Display Name: '&a&l<name>'
                    Lore: >-
                      &7Autor(es):&8 <authors>
                      <line>&7Descrição:&8 <description>
                      <line>&7Versão:&8 <version>
                      <line>&cClique para &4&n&ldesinstalar&c.
                    To be uninstalled lore: >-
                      &7Autor(es):&8 <authors>
                      <line>&7Descrição:&8 <description>
                      <line>&7Versão:&8 <version>
                      <line>&fClique para &7&n&lcancelar desinstalação&f.
                  Done:
                    Display Name: '&2&lPronto'
                    Lore: '&7Clique para sair.'
                  Info:
                    Display Name: '&d&lInformação'
                    Lore: '&7Você tem <addons> addons instalados.'
                  Install:
                    Display Name: '&2&lInstalar Addons'
                    Lore: ' &7Clique para baixar os addons mais recentes do<line>&7GitHub do PlayMoreSounds.'
                  Next Page:
                    Display Name: '&7&lPróxima Página'
                    Lore: '&7Clique para ir à página <to>.'
                  Previous Page:
                    Display Name: '&7&lPágina Anterior'
                    Lore: '&7Clique para ir à página <to>.'
              List:
                Header: '&7Addons instalados no PlayMoreSounds:'
                Separator: '&f, '
              Start:
                Error:
                  Already Started: '&cAddon <addon> já foi iniciado.'
                Success: '&aAddon <addon> foi iniciado com sucesso.'
              Stop:
                Error:
                  Already Stopped: '&cAddon <addon> já foi parado.'
                Success: '&aAddon <addon> foi parado com sucesso.'
              Uninstall:
                Cancel: '&aAddon <addon> &7&nnão vai mais&a ser desinstalado.'
                Confirmation:
                  Chat: '&7Digite &f/<label> confirm&7 para confirmar desinstalação do addon <addon>.'
                  Description: 'Desinstalar addon <addon>'
                  Title: '&9&lDesinstalar &9<addon>&l?'
                Error:
                  Dependants:
                    Plural: '&cAddon <addon> não pode ser desinstalado porque é uma dependência dos addons &f<dependants>&c. Desinstale esses addons antes deste.'
                    Singular: '&cAddon <addon> não pode ser desinstalado porque é uma dependência do addon &f<dependants>&c. Desinstale esse addon antes deste.'
                Success: '&aAddon <addon> &4&nvai ser&a desinstalado quando o servidor desligar ou reiniciar.'
            
            Confirm:
              Error:
                Nothing Pending: '&cNão há nada pendente para confirmar.'
                Not Found: '&cUma confirmação de id &7<id>&c não foi encontrada. Use &7&n/<label> list&c para ver confirmações pendentes.'
              Inventory:
                Items:
                  Cancel:
                    Display Name: '&4&lCancelar'
                    Lore: '&cClique para cancelar a operação.'
                  Confirm:
                    Display Name: '&2&lConfirmar'
                    Lore: '&aClique para confirmar a operação.'
              List:
                Confirmation: ' &f<id> &7- <description>'
                Header: '&8Lista de confirmações pendentes:'
            
            Description:
              Header: '&6&m------------&6[&9PlayMoreSounds v<version>&6]&m------------'
              Help: '&6Digite "&7&n/<label> help&6" para ver a lista de comandos.'
              No Permission: '&6Você não tem permissão para usar nenhum comando.'
            
            Disc:
              Error:
                Not Found: '&cNão foi encontrado um disco com o ID "&7<id>&c".'
              Success: '&7Dando o disco &f<id>&7 a &f<target>&7.'
            
            General:
              And: e
              Description: descrição
              Everyone: Todos
              Id: id
              Invalid Arguments: '&cSintaxe de comando incorreta! Use "&7/&n<label> <label2> <args>&c".'
              Name: nome
              No Permission: '&4Você não tem permissão para fazer isso!'
              Nobody Online: '&cNão há jogadores online no servidor.'
              Not A Number: '&cO valor "&7<number>&c" não é um número válido!'
              Not A Player: '&cVocê deve ser um jogador para fazer isso.'
              Player: jogador
              Player Not Found: '&cO jogador "&7<player>&c" não foi encontrado.'
              Prefix: '&6[&9PlayMoreSounds&6] '
              Target: alvo
              Unknown Command: '&cComando desconhecido. Use "&7&n/<label> help&c" para ver a lista de comandos disponíveis para você.'
              World: mundo
              You: Você
            
            Help:
              Addons: |-
                &e/<label> addons
                &7 > Abre uma GUI que ajuda a instalar addons.
              Check: |-
                &e/<label> check [alvo]
                &7 > Checa se sons estão ativados.
              Confirm: |-
                &e/<label> confirm [id|page]
                &7 > Confirma algo
              Disc: |-
                &e/<label> disc <id> [objetivo]
                &7 > Da um disco personalizado configurado.
              Footer: 'Veja mais comandos com &7&n/<label> help <next>'
              Header: 'Comandos do PlayMoreSounds (Página <page> de <totalPages>):'
              Help: |-
                &e/<label> help [comando]
                &7 > Mostra a descrição de comandos
              List: |-
                &e/<label> list [página] [--gui]
                &7 > Mostra os sons disponíveis em sua versão.
              Play: |-
                &e/<label> play <som> [alvo] [vol] [tom]
                &7 > Toca um som.
              Region: |-
                &e/<label> region <create|info|list|remove|rename|set|teleport|wand>
                &7 > Comando de região.
              Reload: |-
                &e/<label> reload
                &7 > Recarrega configurações e eventos.
              Stop Sound: |-
                &e/<label> stopsound [alvo] [sons]
                &7 > Para os sons que estão tocando.
              Toggle: |-
                &e/<label> toggle [alvo] [on|off]
                &7 > Ativa ou desativa a reprodução de sons.
              Update: |-
                &e/<label> update [download] [--force]
                &7 > Verifica e baixa atualizações.
            
            List:
              Chat:
                Alternate Color: '&8'
                Color: '&e'
                Error:
                  Not Exists: '&cA página &7<page>&c não existe! Max: <totalpages>.'
                Footer: '&f&l - &aVeja mais sons com "&f/&n<label> list <page>&a"'
                Header: '&aLista de sons disponíveis [Página <page> de <totalpages>]:'
                Separator: '&f, '
                Sound Tooltip: '&5Clique para tocar o som &d<sound>'
              Inventory:
                Items:
                  Next Page:
                    Display Name: '&7&lPróxima página'
                    Lore: ' Clique para ir à página <var0>.'
                  Previous Page:
                    Display Name: '&7&lPágina anterior'
                    Lore: ' Clique para voltar à página <var0>.'
                  Sound:
                    Display Name: '&d&n<var0>'
                    Lore: ' Clique para tocar esse som.'
                  Stop Sound:
                    Display Name: '&6&lParar Sons'
                    Lore: ' Parar todos sons tocando no momento.'
                Title: '&8Lista de sons, página &c<var0>&8 de &c<var1>&8'
              Page: página
            
            Play:
              Error:
                Invalid Sound: '&cO valor "&7<sound>&c" tem caracteres de som inválidos.'
                Not A Section: '&cA seção "&7<section>&c" no arquivo &7<file>&c não é um som válido!'
                Unauthorized: '&cVocê não pode entrar nessa pasta!'
                Unavailable: '&cO som <sound> não está disponível nessa versão do Minecraft.'
              Pitch: tom
              Sound: som
              Success:
                Config: '&7Tocando o som &f<sound>&7 do arquivo &f<file>&7 para &f<player>&7.'
                Default: '&7Tocando o som &f<sound>&7 com volume &f<volume>&7 e tom &f<pitch>&7 para &f<player>&7.'
              Volume: volume
            
            Region:
              Create:
                Default Description: Uma região de reprodução de som.
                Error:
                  Already Exists: '&cEste nome já foi usado, escolha outro.'
                  Default: '&cAlgo de errado ocorreu ao criar a região "&7<name>&c".'
                  Different Worlds: '&cSuas seleções estão em mundos diferentes!'
                  Max Area: '&cA área selecionada excede o máximo de <max> blocos.'
                  Max Regions: '&cVocê não pode criar mais de <max> regiões.'
                  Not Selected: '&cVocê não selecionou nenhuma posição, digite &7&n/<label> <label2> wand&c para pegar a ferramenta de seleção.'
                Success: '&aA região &7<name>&a foi criada com sucesso.'
              General:
                Error:
                  Illegal Characters: '&cNomes de regiões só podem ter caracteres alfa-numéricos.'
                  Max Name Characters: '&cNomes de regiões não podem ser maior que <max> caracteres.'
                  Not Found:
                    Name: '&cNenhuma região com esse nome foi encontrada. Digite &7/<label> <label2> list&c para ver a lista de regiões.'
                    UUID: '&cNenhuma região com essa uuid foi encontrada. Digite &7/<label> <label2> list&c para ver a lista de regiões.'
                  Save: '&cAlgo de errado ocorreu ao salvar a região <name>.'
              Info:
                Creation Date: '&7Data de Criação:&f <date>'
                Description: '&7Descrição:&f <description>'
                Error:
                  No Regions: '&7Não há regiões nessa localização.'
                Header: '&8Informações da região &f<name>&8:'
                Id: '&7UUID:&f <uuid>'
                Owner: '&7Dono:&f <owner>'
                World: '&7Mundo:&f <world>'
              List:
                Error:
                  No Regions: '&c<targets> não possui regiões.'
                  Not Exists: '&cA página &7<page>&c não existe! Max: <totalPages>.'
                Footer: '&8Digite &7/<label> <label2> <label3> <label4> <next>&8 para ver mais regiões.'
                Header:
                  Default: '&8Suas regiões [Página <page> de <totalPages>]:'
                  Player: '&8Regiões de <targets> [Página <page> de <totalPages>]:'
                Region: '&7- <name>: &f<uuid>'
              Region: região
              Remove:
                Confirm: '&aDigite &7/<label> confirm&a para confirmar a remoção da região &7<region>&a.'
                Description: Deletar a região <region>
                Success: '&aA região &7<region>&a foi deletada com sucesso.'
              Rename:
                Error:
                  Already Exists: '&cO novo nome já foi usado, escolha outro.'
                  Same: '&cO novo nome não é diferente do anterior.'
                New Name: novo nome
                Success: '&aA região <region> foi renomeada para &7<newName>&a.'
              Select:
                Error:
                  Overlap: '&cUma região já existente está nesse local!'
              Set:
                Description:
                  Error:
                    Max Characters: '&cDescrições de regiões não podem ser maior que 100 caracteres.'
                  Success: '&aDescrição da região <region> foi definida para &7<description>&a.'
                Select:
                  Error:
                    Not A World: '&cO valor &7<value>&c não é um mundo válido.'
                  Position:
                    First: '&6Primeira posição selecionada! Mundo: &e<w>&6, X: &e<x>&6, Y: &e<y>&6, Z: &e<z>&6.'
                    Second: '&6Segunda posição selecionada! Mundo: &e<w>&6, X: &e<x>&6, Y: &e<y>&6, Z: &e<z>&6.'
              Teleport:
                Success: '&aVocê foi teleportado para a região <region>.'
              Wand:
                Error:
                  Config: '&cFaltam configurações na sua configuração. Ferramenta de seleção não pode ser dada.'
                Success: '&6Ferramenta de seleção: Clique-esquerdo seleciona primeira posição e Clique-direito seleciona segunda posição.'
            
            Reload:
              Error: '&cAlgo de errado ocorreu ao recarregar as configurações. PlayMoreSounds deve ser desativado imediatamente.'
              Success: '&7Configuração recarregada.'
            
            Resource Packs:
              Error: '&cAlgo de errado ocorreu ao pedir o jogador <player> para baixar o pacote de texturas. Por favor tente outra URL.'
              Download Failed:
                Failed: '&cDownload de textura falhou. Se você deseja a experiência completa deste servidor, entre novamente para tentar o download novamente. Se o erro persistir, entre em contato com um administrador.'
                Administrator: '&cO jogador <player> tentou entrar mas falhou ao baixar a textura. Digite &7&n/pms confirm&c para permitir esse jogador entrar sem uma textura.'
                Confirmation: 'Permitir jogador <player> entrar'
              Kick Message:
                Declined: '&cVocê deve aceitar a textura para jogar nesse servidor.'
                Download Fail: '&cAlgo de errado ocorreu ao baixar a textura. Por favor tente baixar entrando novamente.'
              Request Message: '&ePor favor baixe a textura para continuar.'
            
            Stop Sound:
              Success:
                All: '&7Todos sons tocando para &f<target>&7 foram parados.'
                Default: '&7Sons de &f<sounds>&7 tocando para &f<target>&7 foram parados.'
            
            Toggle:
              Check:
                Disabled:
                  Default: '&cSeus sons estão desativados.'
                  Player: '&cOs sons de &f<target>&c estão desativados.'
                Enabled:
                  Default: '&aSeus sons estão ativados.'
                  Player: '&aOs sons de &f<target>&c estão ativados.'
              Disabled:
                Default: '&cSeus sons foram desativados!'
                Player: '&cOs sons de &f<target>&c foram desativados!'
              Enabled:
                Default: '&aSeus sons foram ativados!'
                Player: '&aOs sons de &f<target>&a foram ativados!'
            
            Update:
              Available: '&2PlayMoreSounds v<var0> está disponível. Baixe a última versão usando &7&n/pms update download&2.'
              Check: '&eProcurando por atualizações...'
              Download:
                Checking: '&7Vendo se uma atualização está disponível para download...'
                Confirmation:
                  Not Latest:
                    Deleted: '&aA versão antiga que foi baixada foi deletada.'
                    Description: 'Deletar a atualização baixada que tem versão inferior.'
                  Not Supported:
                    Deleted: '&aA versão não suportada baixada do PlayMoreSounds foi deletada.'
                    Description: 'Deletar a atualização não suportada.'
                Deleted Downloaded: '&7Um download anterior foi encontrado. Apagando-o e baixando de novo.'
                Downloading:
                  Default: '&7A versão &2<var0>&7 foi encontrada e está sendo baixada.'
                  Forcefully: '&7Baixando a versão mais recente disponível do PlayMoreSounds...'
                Error:
                  Not Latest: '&cVocê baixou o PlayMoreSounds versão &f<var0>&c que é mais antigo que a versão atualmente instalada: &f<var1>&c. Use &f&n/pms confirm&c para apagar a versão antiga.'
                  Not Supported: '&cA atualização baixada foi feita para <var0> &f<var1>&c e você está usando atualmente <var0> &f<var2>&c. Se você prosseguir com a instalação dessa versão, o PlayMoreSounds vai parar de funcionar no seu servidor. Use &f&n/pms confirm&c para apagar a versão não suportada.'
                  Jar Not Found: '&cUma versão foi encontrada, mas não existe nenhum arquivo jar disponível para download!'
                Success: '&aPlayMoreSounds v<var0> foi baixado com sucesso e será instalado na próxima vez que você reiniciar seu servidor.'
              Error:
                Default: '&cAlgo de errado ocorreu ao usar o atualizador.'
                Offline: '&cVocê está offline ou GitHub.com caiu.'
                Timeout: '&cLevou tempo demais para estabelecer uma conexão.'
              Not Available: '&eNenhuma atualização disponível.'
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));

    public static final @NotNull ConfigurationHolder LANGUAGE_ZH_CN = new ConfigurationHolder(LANG_FOLDER.resolve("Language ZH-CN.yml"), manager, """
            #语言ZH-CN
            #译者：秋风残叶
            Version: '#VERSION#'
            
            Addons:
              Download:
                Error:
                  Not Found: '&cPlayMoreSounds v<version> 的附属未找到'
                  Subtitle: '&7出现错误'
                  Title: '&4&l警告！'
                  Unknown: '&c下载附属包时出现未知错误！'
                Downloading:
                  Already Exists: '&7已找到一个附属包，将其从临时文件夹中删除并下载最新版本...'
                  Subtitle:
                    Files: '&6附属文件...'
                    Info: '&6附属信息...'
                  Title: '&c下载中'
                  Unsupported Version: '&7最新版本附属已经下载，但貌似并不支持你当前版本的 PlayMoreSounds ，尝试下载适用你当前版本的附属...'
                Success:
                  Subtitle: '&7最新版附属已下载'
                  Title: '&2成功'
              Error:
                Blocked: '&c附属正在安装, 请等待安装结束以打开附属管理菜单'
                Not Found: '&c附属 &f<addon>&c 未找到，请使用 &7&n/<label> addon list&c 列出所有可用附属'
              Install:
                Error: '&c安装附属 &4<addon>&c 时出现未知错误.'
                Installed: '&7<addon>&7 已安装'
                Success: '&a附属 <addon>&a 已成功安装，请重启服务器'
              Inventory:
                Title:
                  Default: '&9&l已安装附属:'
                  Empty: '&c&l未找到附属'
                  Installer: '&2&l安装附属:'
                Items:
                  Addon:
                    Display Name: '&a&l<name>'
                    Lore: >-
                      &7作者:&8 <authors>
                      <line>&7描述:&8 <description>
                      <line>&7版本:&8 <version>
                      <line>&c点击将其&4&n&l卸载&c.
                    To be uninstalled lore: >-
                      &7作者:&8 <authors>
                      <line>&7描述:&8 <description>
                      <line>&7版本:&8 <version>
                      <line>&f点击&7&n&l取消卸载&f.
                  Done:
                    Display Name: '&2&l完成'
                    Lore: '&7点击退出'
                  Info:
                    Display Name: '&d&l信息'
                    Lore: '&7已安装 <addons> 附属'
                  Install:
                    Display Name: '&2&l安装附属'
                    Lore: ' &7点击此处从<line>&7PlayMoreSounds'' 的GitHub上下载最新附属'
                  Next Page:
                    Display Name: '&7&l下一页'
                    Lore: '&7点击传送至页 <to>.'
                  Previous Page:
                    Display Name: '&7&l上一页'
                    Lore: '&7点击传送至页 <to>.'
              List:
                Header: '&7PlayMoreSounds 已安装附属:'
                Separator: '&f, '
              Start:
                Error:
                  Already Started: '&c附属 <addon> 已启用'
                Success: '&a附属 <addon> 已成功启用'
              Stop:
                Error:
                  Already Stopped: '&c附属 <addon> 已停用'
                Success: '&a附属 <addon> 已成功停用'
              Uninstall:
                Cancel: '&a附属 <addon> 的卸载已被取消'
                Confirmation:
                  Chat: '&7请输入 &f/<label> confirm&7 确认卸载 <addon> 附属'
                  Description: '卸载 <addon> 附属'
                  Title: '&9&l卸载 &9<addon>&l?'
                Error:
                  Dependants:
                    Plural: '&c附属 <addon> 无法被卸载，因为其为附属 &f<dependants>&c 的前置，你需要首先把这些附属卸载掉'
                    Singular: '&c附属 <addon> 无法被卸载，因为其为附属 &f<dependants>&c 的前置，你需要首先把这个附属卸载掉'
                Success: '&a附属 <addon> 在下次关服重启时将被卸载'
            
            Confirm:
              Error:
                Nothing Pending: '&c无待确认项目'
                Not Found: '&cID为 &7<id>&c 的确认信息未找到，请输入 &7&n/<label> list&c 查看所有可用确认信息'
              Inventory:
                Items:
                  Cancel:
                    Display Name: '&4&l取消'
                    Lore: '&c点击取消'
                  Confirm:
                    Display Name: '&2&l确认'
                    Lore: '&a点击确认'
              List:
                Confirmation: ' &f<id> &7- <description>'
                Header: '&8待确认列表:'
            
            Description:
              Header: '&6&m------------&6[&9PlayMoreSounds v<version>&6]&m------------'
              Help: '&6请输入 "&7&n/<label> help&6" 查看指令列表'
              No Permission: '&6你没有权限'
            
            Disc:
              Error:
                Not Found: '&c找不到ID为 "&7<id>&c" 的光盘'
              Success: '&7将光盘 &f<id>&7 赋予 &f<target>'
            
            General:
              And: 和
              Description: 描述
              Everyone: 所有人
              Id: id
              Invalid Arguments: '&c错误的指令参数! 请输入 "&7/&n<label> <label2> <args>&c".'
              Name: 名称
              No Permission: '&4你没有权限'
              Nobody Online: '&c没有在线玩家'
              Not A Number: '&c输入值 "&7<number>&c" 不是一个合法数字'
              Not A Player: '&c只有玩家可以这么做'
              Player: 玩家
              Player Not Found: '&c玩家 "&7<player>&c" 未找到'
              Prefix: '&6[&9PlayMoreSounds&6] '
              Target: 目标
              Unknown Command: '&c未知指令，请使用 "&7&n/<label> help&c" 获得帮助'
              World: 世界
              You: 你
            
            Help:
              Addons: |-
                &e/<label> addons
                &7 > 打开GUI并显示附属安装相关信息
              Check: |-
                &e/<label> check [目标]
                &7 > 检查声音的开启/关闭状态
              Confirm: |-
                &e/<label> confirm [数|页]
                &7 > 确认
              Disc: |-
                &e/<label> disc <ID> [目标]
                &7 > 提供配置的自定义光盘
              Footer: '查看更多帮助请输入 &7&n/<label> help <next>'
              Header: 'PlayMoreSounds 指令列表 (页 <page> / <totalPages>):'
              Help: |-
                &e/<label> help [指令]
                &7 > 指令描述
              List: |-
                &e/<label> list [页] [--gui]
                &7 > 此版本允许的音效列表
              Play: |-
                &e/<label> play <音效> [目标] [音量] [音调]
                &7 > 播放音效
              Region: |-
                &e/<label> region <create|info|list|remove|rename|set|teleport|wand>
                &7 > 区域相关指令
              Reload: |-
                &e/<label> reload
                &7 > 重载插件
              Stop Sound: |-
                &e/<label> stopsound [目标] [音效]
                &7 > 停止当前播放的声音
              Toggle: |-
                &e/<label> toggle [目标] [on|off]
                &7 > 启用/禁用音效
              Update: |-
                &e/<label> update [download] [--force]
                &7 > 点击下载更新
            
            List:
              Chat:
                Alternate Color: '&8'
                Color: '&e'
                Error:
                  Not Exists: '&c页码 &7<page>&c 不存在，最大页码: <totalpages>.'
                Footer: '&f&l - &a查看更多音效请使用 "&f/&n<label> list <page>&a"'
                Header: '&a所有可用音效列表 [页 <page> / <totalpages>]:'
                Separator: '&f, '
                Sound Tooltip: '&5点击播放 &d<sound>'
              Inventory:
                Items:
                  Next Page:
                    Display Name: '&7&l下一页'
                    Lore: ' 点击翻页'
                  Previous Page:
                    Display Name: '&7&l上一页'
                    Lore: ' 点击翻页'
                  Sound:
                    Display Name: '&d&n<var0>'
                    Lore: ' 点击播放'
                  Stop Sound:
                    Display Name: '&6&l停止音效'
                    Lore: ' 停止当前播放'
                Title: '&8音效列表 页 &c<var0>&8 / &c<var1>&8'
              Page: 页
            
            Play:
              Error:
                Invalid Sound: '&c声音名 "&7<sound>&c" 名称不合法'
                Not A Section: '&c文件 &7<file>&c &c里的设置项 "&7<section>&c" 不是一个合法音效名称'
                Unauthorized: '&c无法打开此文件夹'
                Unavailable: '&c声音名 <sound> 不适用于当前Minecraft版本'
              Pitch: 音调
              Sound: 音效
              Success:
                Config: '&7播放音效： &f<sound>&7 来自文件： &f<file>&7 对应玩家： &f<player>&7.'
                Default: '&7播放音效： &f<sound>&7 音量： &f<volume>&7 音调： &f<pitch>&7 对应玩家： &f<player>&7.'
              Volume: 音量
            
            Region:
              Create:
                Default Description: 声音播放区域
                Error:
                  Already Exists: '&c此名称已被占用'
                  Default: '&c创建区域 "&7<name>&c" 时失败.'
                  Different Worlds: '&c选区不在同一个世界内'
                  Max Area: '&c选区过大，边长不得超过 <max> 方块'
                  Max Regions: '&c无法创建超过 <max> 个区域'
                  Not Selected: '&c您尚未选择坐标！请输入 &7&n/<label> <label2> wand&c 来获得区域选择工具！'
                Success: '&a区域 &7<name>&a 已创建'
              General:
                Error:
                  Illegal Characters: '&c区域名称只支持英文+数字组合.'
                  Max Name Characters: '&c区域名称不得超过 <max> 个字符'
                  Not Found:
                    Name: '&c区域未找到，请使用 &7/<label> <label2> list&c 查询区域列表'
                    UUID: '&c区域UUID未找到，请使用 &7/<label> <label2> list&c 查询区域列表'
                  Save: '&c保存区域 <name> 时出现错误，请联系管理员'
              Info:
                Creation Date: '&7创建日期:&f <date>'
                Description: '&7描述:&f <description>'
                Error:
                  No Regions: '&7这里没有音效区域'
                Header: '&8区域信息 &f<name>&8:'
                Id: '&7UUID:&f <uuid>'
                Owner: '&7创建者:&f <owner>'
                World: '&7世界:&f <world>'
              List:
                Error:
                  No Regions: '&c<targets> 没有区域'
                  Not Exists: '&c页码 &7<page>&c 不存在，最大页码: <totalPages>.'
                Footer: '&8请输入 &7/<label> <label2> <label3> <label4> <next>&8 查看其它区域'
                Header:
                  Default: '&8你的区域 [页 <page> / <totalPages>]:'
                  Player: '&8<targets>的区域 [页 <page> / <totalPages>]:'
                Region: '&7- <name>: &f<uuid>'
              Region: 区域
              Remove:
                Confirm: '&a请输入 &7/<label> confirm&a 确认删除区域 &7<region>&a.'
                Description: 删除区域 <region>
                Success: '&a区域 &7<region>&a 已删除'
              Rename:
                Error:
                  Already Exists: '&c该名字已被占用'
                  Same: '&c新名字需要与原名字不同'
                New Name: 新名字
                Success: '&a区域 <region> 已更名为 &7<newName>&a.'
              Select:
                Error:
                  Overlap: '&c选区内已经有区域了！请检查选区！'
              Set:
                Description:
                  Error:
                    Max Characters: '&c区域描述不可以超过 100 字符'
                  Success: '&a区域 <region> 的描述已设置为 &7<description>&a.'
                Select:
                  Error:
                    Not A World: '&c输入参数 &7<value>&c 不是一个合法世界名'
                  Position:
                    First: '&6第一个点已选择! 世界: &e<w>&6, X: &e<x>&6, Y: &e<y>&6, Z: &e<z>&6.'
                    Second: '&6第二个点已选择! 世界: &e<w>&6, X: &e<x>&6, Y: &e<y>&6, Z: &e<z>&6.'
              Teleport:
                Success: '&a已传送至区域 <region>.'
              Wand:
                Error:
                  Config: '&c配置文件没有设定完成，无法获得区域选择工具，请检查配置文件'
                Success: '&6区域选择工具: 左键点击选择第一个点，右键选择第二个点'
            
            Reload:
              Error: '&c加载配置时出现错误，更多音效插件已强制关闭，请检查配置'
              Success: '&a插件已重载 汉化 by 秋风残叶'
            
            Resource Packs:
              Error: '&c请求 <player> 下载材质包时出现错误'
              Download Failed:
                Failed: '&c材质包下载失败，想体验本服务器全部玩法请尝试重新登录并重新下载该材质包，若还是无法下载，请联系服务器管理员。'
                Administrator: '&c玩家 <player> 尝试进入服务器但下载材质包失败，可输入 &7&n/pms confirm&c 来让玩家跳过材质包下载环节进入服务器'
                Confirmation: '允许 <player> 进服'
              Kick Message:
                Declined: '&c你必须下载材质包才能进服游戏'
                Download Fail: '&c材质包下载失败，请尝试重新登录'
              Request Message: '&e请下载材质包后继续'
            
            Stop Sound:
              Success:
                All: '&7停止所有正在播放到 &f<target>&7 的声音'
                Default: '&7停止从 &f<sounds>&7 到 &f<target>&7 播放声音'
            
            Toggle:
              Check:
                Disabled:
                  Default: '&c该音效已禁用'
                  Player: '&c玩家 &f<player>&c 已禁用'
                Enabled:
                  Default: '&a该音效已启用'
                  Player: '&a玩家 &f<player>&a 的音效已启用'
              Disabled:
                Default: '&c音效已关闭'
                Player: '&c已将 &f<target>&c 的音效关闭!'
              Enabled:
                Default: '&a音效已打开!'
                Player: '&a已将 &f<target>&a 的音效打开!'
            
            Update:
              Available: '&2PlayMoreSounds v<var0> 新版本已可用，建议输入 &7/<label> update download&2 来下载新版本'
              Check: '&e检查更新...'
              Download:
                Checking: '&7检查插件更新...'
                Confirmation:
                  Not Latest:
                    Deleted: '&a旧下载版本的 PlayMoreSounds 已删除'
                    Description: '删除旧版本的插件更新下载文件'
                  Not Supported:
                    Deleted: '&a不支持版本的 PlayMoreSounds 已删除'
                    Description: '删除不支持版本的插件更新下载文件'
                Deleted Downloaded: '&7已找到一个已下载的更新，正在删除它并重新下载'
                Downloading:
                  Default: '&7插件更新可用，正在下载...'
                  Forcefully: '&7正在下载最新版本的 PlayMoreSounds...'
                Error:
                  Not Latest: '&c你已下载的 PlayMoreSounds 插件版本 &f<downloaded>&c 比当前安装的版本: &f<current>&c 还要旧，请输入 &f&n/pms confirm&c 将此旧版本删除'
                  Not Supported: '&c你已下载的插件版本是为 Spigot &f<apiversion>&c 准备的，而你运行的是 Spigot &f<current>&c. 如果你坚持安装, PlayMoreSounds 将停止运行，请输入 &f&n/pms confirm&c 来将不支持版本的插件删除'
                Success: '&aPlayMoreSounds v<version> 已成功下载，将在下次关服重启时自动安装'
              Error:
                Default: '&c更新失败，请检查网络'
                Offline: '&c您当前未连接网络，或者您的防火墙拦截了联网请求，更新失败'
                Timeout: '&c连接超时，请检查网络'
              Not Available: '&e没有可用更新'
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));

    public static final @NotNull ConfigurationHolder SOUNDS = new ConfigurationHolder(DATA_FOLDER.resolve("sounds.yml"), manager, """
            ###########################################################################################################
            # Set a sound to play when an event is triggered.                                                         #
            #                                                                                                         #
            # Create a section with the name of the event you want to play a sound, for example:                      #
            #                                                                                                         #
            Teleport: # The event that when triggered, a sound will be played.                                        #
              # Cancellable prevents the sound from playing if another plugin cancelled the event. This boolean helps #
              #sounds be compatible with other plugins.                                                               #
              Cancellable: true                                                                                       #
              # Enables or disables a sound. In sounds.yml when this boolean is set to false, the event is            #
              #unregistered as well, so you can use this plugin if you want to play sounds just for one event and     #
              #don't worry about performance being spent on things you don't use.                                     #
              Enabled: true                                                                                           #
              # This is a list of sounds that will be played. You can copy and paste the options below to play        #
              #multiple sounds. Each section must have a different name, here I numbered them just for organization.  #
              Sounds:                                                                                                 #
                '1':                                                                                                  #
                  # The category this sound will be played. You can find available categories in file                 #
                  #'available sounds.txt'.                                                                            #
                  Category: MASTER                                                                                    #
                  # This is a delay in ticks the sound will wait before playing. Set to 0 for no delay.               #
                  Delay: 0                                                                                            #
                  # Sounds can have multiple options, all of them are optional.                                       #
                  Options:                                                                                            #
                    # Even if a player has toggled their sounds off using "/pms toggle", the sound will be played.    #
                    Ignores Disabled: false                                                                           #
                    # The sound will be only played if the player has this permission.                                #
                    # In case the event is not triggered by a player, this option is ignored.                         #
                    Permission Required: 'playmoresounds.reproduce.teleport'                                          #
                    # The sound will be only listened by who have this permission.                                    #
                    # In case this is a Radius sound and the player has the Permission Required and not               #
                    #Permission To Listen, the sound will be played anyway, but only those in the Radius with the     #
                    #Permission To Listen will hear.                                                                  #
                    Permission To Listen: 'playmoresounds.listen.teleport'                                            #
                    # A range of blocks the sound will be hearable.                                                   #
                    # A distance in blocks is calculated to every player in the world if the value is greater than 0. #
                    # If you want the sound to play only to the player who triggered the event, set this to 0.        #
                    # If you want the sound to play to everyone online in the server, set this to -1.                 #
                    # If you want the sound to play to everyone in the event's world, set this to -2.                 #
                    Radius: 15.2                                                                                      #
                  # What the sound pitch is, values greater than 2 have no difference.                                #
                  Pitch: 1.0                                                                                          #
                  # You can set this to either a Sound Type or a Custom Sound.                                        #
                  # Custom sounds do not need to be listed anywhere in the plugin, just set this value to the name of #
                  #custom sound you set in your resource pack's sounds.json.                                          #
                  # PlayMoreSounds' sound types are different than bukkit's sound types, PlayMoreSounds' sound types  #
                  #are always the same no matter which version of the server you are running, so sounds have the same #
                  #names in all versions.                                                                             #
                  # You can find a list of available sounds for the version #MINECRAFT_VERSION#
                  Sound: ENTITY_ENDERMAN_TELEPORT                                                                     #
                  # The volume of the sound. The way minecraft does it is by distance, volume 1 = ~15 blocks.         #
                  # If you are playing region sounds, you might want to set this to a big number so it plays with the #
                  #same volume the whole region.                                                                      #
                  # You will notice the volume go lower if you set it to a decimal lower than 1.                      #
                  Volume: 0.9                                                                                         #
            #                                                                                                         #
            # Any of the above settings are optional. Here's an example of a sound that doesn't need to use all of    #
            #them:                                                                                                    #
            Player Death:                                                                                             #
              Enabled: true                                                                                           #
              Sounds:                                                                                                 #
                '1':                                                                                                  #
                  Sound: ENTITY_WITHER_SPAWN                                                                          #
            #                                                                                                         #
            # If you don't want to use a sound, you can either completely remove it from this configuration or set    #
            #'Enabled' to false, like this:                                                                           #
            Bed Leave:                                                                                                #
              Enabled: false # Disabled sounds will be unregistered and not affect server performance.                #
            #                                                                                                         #
            # If you have any other doubts on how to set this configuration up, feel free to ask in PlayMoreSounds'   #
            #Discord: https://discord.gg/eAHPbc3                                                                      #
            ###########################################################################################################
            
            Version: '#VERSION#' # Configuration version, don't change if you don't want your configuration reset.
            
            # When a player lies in bed.
            # This sound is cancellable.
            Bed Enter:
              Enabled: true
              Cancellable: true
              Sounds:
                '1':
                  Options:
                    Radius: 15.0
                  Pitch: 0.65
                  Sound: ENTITY_VILLAGER_AMBIENT
                  Volume: 0.5
            
            # When a player changes the item slot of the hotbar.
            # This sound is cancellable.
            Change Held Item:
              Enabled: true
              Cancellable: false
              Sounds:
                '1':
                  Pitch: 2.0
                  Sound: BLOCK_NOTE_BLOCK_HAT
            
            # When a player changes their level of experience.
            # This sound is disabled by default. To enable it, copy the options from the sound above and set
            #'Enabled' to true.
            # This sound is not cancellable.
            Change Level:
              Enabled: false
            
            # When a player crafts an item.
            # This sound is disabled by default. To enable it, copy the options from another sound and set
            #'Enabled' to true.
            # This sound is cancellable.
            Craft Item:
              Enabled: false
              Cancellable: true
            
            # When a player drops an item.
            # This sound is cancellable.
            Drop Item:
              Enabled: true
              Cancellable: false
              Sounds:
                '1':
                  Options:
                    Radius: 15.0
                  Sound: ENTITY_EGG_THROW
                  Volume: 0.5
            
            # When a player edits or creates a book using a book and quill.
            # This sound is cancellable.
            Edit Book:
              Enabled: true
              Cancellable: false
              Sounds:
                '1':
                  Options:
                    Radius: 10.0
                  Pitch: 2.0
                  Sound: ITEM_ARMOR_EQUIP_LEATHER
                  Volume: 0.4
            
            # When an entity is hit by another entity.
            # This sound is cancellable.
            Entity Hit:
              Enabled: true
              Cancellable: true
              Sounds:
                '1':
                  Options:
                    Radius: 16.0
                  Pitch: 2.0
                  Sound: ENTITY_GENERIC_HURT
                  Volume: 0.9
            
            # When any entity jumps.
            # This sound only plays if you are running PaperMC.
            # This sound is disabled by default. To enable it, copy the options from the sound
            #above and set 'Enabled' to true.
            # This sound is cancellable.
            Entity Jump:
              Enabled: false
              Cancellable: true
            
            # When a player joins the server for the first time.
            # This sound is not cancellable.
            First Join:
              Enabled: true
              Sounds:
                '1':
                  Options:
                    Radius: -1.0
                  Pitch: 2.0
                  Sound: BLOCK_NOTE_BLOCK_PLING
            
            # When a player extracts something from a furnace.
            # This sound is not cancellable.
            Furnace Extract:
              Enabled: true
              Sounds:
                '1':
                  Options:
                    Radius: 15.0
                  Pitch: 1.3
                  Sound: ENTITY_GENERIC_EXTINGUISH_FIRE
                  Volume: 0.5
            
            # When a player changes their game mode.
            # This sound is cancellable.
            Game Mode Change:
              Enabled: true
              Cancellable: true
              Sounds:
                '1':
                  Sound: BLOCK_ANVIL_LAND
                  Volume: 0.4
            
            # When a player clicks on an inventory.
            # This sound is cancellable.
            Inventory Click:
              Enabled: true
              Cancellable: true
              Sounds:
                '1':
                  Pitch: 1.5
                  Sound: BLOCK_COMPARATOR_CLICK
                  Volume: 0.4
            
            # When a player closes an inventory.
            # This sound is not cancellable.
            Inventory Close:
              Enabled: true
              Sounds:
                '1':
                  Pitch: 2.0
                  Sound: UI_TOAST_OUT
            
            # When a player joins the server.
            # This sound is not cancellable.
            Join Server:
              Enabled: true
              Sounds:
                '1':
                  Options:
                    Radius: -1.0
                  Sound: BLOCK_NOTE_BLOCK_PLING
            
            # When a player leaves the server.
            # This sound is not cancellable.
            Leave Server:
              Enabled: true
              Sounds:
                '1':
                  Options:
                    Radius: -1.0
                  Sound: BLOCK_NOTE_BLOCK_BASS
            
            # When a player bans another player from the server.
            # This sound is not cancellable.
            Player Ban:
              Enabled: true
              Sounds:
                '1':
                  Options:
                    Radius: -1.0
                  Pitch: 1.3
                  Sound: ENTITY_ENDER_DRAGON_DEATH
            
            # When a player sends a message on chat.
            # This sound is cancellable.
            Player Chat:
              Enabled: true
              Cancellable: true
              Sounds:
                '1':
                  Options:
                    Radius: -1.0
                  Sound: ENTITY_ITEM_PICKUP
            
            # When a player is kicked from the server.
            # This sound is cancellable.
            Player Kicked:
              Enabled: true
              Cancellable: true
              Sounds:
                '1':
                  Options:
                    Radius: -1.0
                  Pitch: 1.3
                  Sound: ENTITY_ENDER_DRAGON_HURT
            
            # When a player kills another player. (Damager)
            # This sound is disabled by default. To enable it, copy the options from the sound above and set
            #'Enabled' to true.
            # This sound is not cancellable.
            Player Kill:
              Enabled: false
            
            # When a player is killed by another player. (Victim)
            # This sound is disabled by default. To enable it, copy the options from another sound and set
            #'Enabled' to true.
            # This sound is not cancellable.
            Player Killed:
              Enabled: false
              # Prevents the default 'Player Death' and sounds from 'death types.yml' from playing.
              Prevent Death Sounds: true
            
            # When a player jumps.
            # This sound only plays if you are running PaperMC.
            # This sound is disabled by default. To enable it, copy the options from another sound and set
            #'Enabled' to true.
            # This sound is cancellable.
            Player Jump:
              Enabled: false
              Cancellable: true
            
            # When a player swings their hand.
            # This sound is disabled by default. To enable it, copy the options from another sound and set
            #'Enabled' to true.
            # This sound is cancellable.
            Player Swing:
              Enabled: false
              Cancellable: true
            
            # When a nether portal is opened.
            # This sound is cancellable.
            Portal Create:
              Enabled: true
              Cancellable: true
              Sounds:
                '1':
                  Options:
                    Radius: 15.0
                  Pitch: 0.8
                  Sound: BLOCK_END_PORTAL_SPAWN
                  Volume: 0.8
            
            # When a player enters a PlayMoreSounds region.
            # This sound can also be played when entering another plugin's region. To do that you need to
            #install addons.
            # This sound is disabled by default. To enable it, copy the options from the sound above and set
            #'Enabled' to true.
            # This sound is cancellable.
            Region Enter:
              Enabled: false
              Cancellable: true
              # This sound can be stopped when the player leaves the region.
              Stop On Exit:
                Enabled: true
                Delay: 20 # The time in ticks to wait before stopping the sound
            
            # When a player leaves a PlayMoreSounds region.
            # This sound can also be played when leaving another plugin's region. To do that you need to
            #install addons.
            # This sound is disabled by default. To enable it, copy the options from another sound and set
            #'Enabled' to true.
            # This sound is cancellable.
            Region Leave:
              Enabled: false
              Cancellable: true
            
            # When a player respawns.
            # This sound is disabled by default. To enable it, copy the options from another sound and set
            #'Enabled' to true.
            # This sound is not cancellable.
            Respawn:
              Enabled: false
            
            # When a player sends a command.
            # This sound is cancellable.
            Send Command:
              Enabled: true
              Cancellable: true
              Sounds:
                '1':
                  Pitch: 2.0
                  Sound: ENTITY_ITEM_PICKUP
            
            # When a player starts flying.
            # This sound is cancellable.
            Start Flying:
              Enabled: true
              Cancellable: true
              Sounds:
                '1':
                  Options:
                    Radius: 12.0
                  Sound: BLOCK_PISTON_EXTEND
                  Volume: 0.5
            
            # When a player stops flying.
            # This sound is cancellable.
            Stop Flying:
              Enabled: true
              Cancellable: true
              Sounds:
                '1':
                  Options:
                    Radius: 12.0
                  Sound: BLOCK_PISTON_CONTRACT
                  Volume: 0.5
            
            # When the player moves their current item to their off hand.
            # This sound is cancellable.
            Swap Hands:
              Enabled: true
              Cancellable: true
              Sounds:
                '1':
                  Pitch: 1.3
                  Sound: ITEM_ARMOR_EQUIP_GENERIC
            
            # When a player crouches.
            # This sound is disabled by default. To enable it, copy the options from the sound above and set
            #'Enabled' to true.
            # This sound is cancellable.
            Toggle Sneak:
              Enabled: false
              Cancellable: true
            
            # When a player gets out of bed and is morning.
            # This sound is not cancellable.
            Wake Up:
              Enabled: true
              Sounds:
                '1':
                  Sound: ENTITY_CHICKEN_HURT
                  Volume: 0.4
            
            # When it starts raining on the world.
            # This sound is cancellable.
            Weather Rain:
              Enabled: true
              Cancellable: true
              Sounds:
                '1':
                  Options:
                    Radius: -2.0 # This sound is played in the world's spawn if the radius is greater than 0.
                  Sound: ITEM_ELYTRA_FLYING
                  Volume: 0.3
            
            # When it stops raining on the world.
            # This sound is disabled by default. To enable it, copy the options from the sound above and set
            #'Enabled' to true.
            # This sound is cancellable.
            Weather Rain End:
              Enabled: false
              Cancellable: true
            
            # When a player teleports to a different world.
            # This sound is cancellable.
            World Change:
              Enabled: true
              Cancellable: true
              # Makes so when the player teleports to a different world, the default sound of 'Teleport' does
              #not play.
              Prevent Teleport Sound: true
              Sounds:
                '1':
                  Options:
                    Radius: 15.2
                  Pitch: 2.0
                  Sound: BLOCK_PORTAL_TRAVEL
                  Volume: 0.6
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING).replace("#MINECRAFT_VERSION#", EpicPluginLib.Platform.version() + " in the file 'available sounds.txt'." + PMSHelper.repeatChar(' ', 6 - EpicPluginLib.Platform.version().toString().length()) + "#"));

    public static final @NotNull ConfigurationHolder WORLD_TIME_TRIGGERS = new ConfigurationHolder(SOUNDS_FOLDER.resolve("world time triggers.yml"), manager, """
            # Set a sound to play when a world reaches a specific time of the day.
            #
            #world: # The name of the world that you want to track time.
            #  '13000': # The time that you want to play a sound.
            #    Enabled: true
            #    Sounds:
            #      '0':
            #        Delay: 0
            #        Options:
            #          Radius: -2.0 # The radius is counted by the world's spawn location. Set to -2 so everyone in the world can hear it.
            #        Pitch: 1.0
            #        Sound: 'AMBIENT_CAVE'
            #        Volume: 10.0
            #
            # Learn how to configure sounds in sounds.yml configuration.
            
            Version: '#VERSION#'
            """.replace("#VERSION#", PlayMoreSoundsVersion.VERSION_STRING));
    private static final @NotNull Map<String, ConfigurationHolder> editableConfigs = HashMap.newHashMap(10);

    static {
        var max = PlayMoreSoundsVersion.VERSION;
        var v3_0 = new ComparableVersion("3.0");
        var v3_2 = new ComparableVersion("3.2");
        var v3_3 = new ComparableVersion("3.3");
        var v4_0 = new ComparableVersion("4.0");
        var v5_0 = new ComparableVersion("5.0");

        addConfiguration(BIOMES, v3_2, max, true);
        addConfiguration(CHAT_SOUNDS, v3_2, max, true);
        addConfiguration(CONFIG, v5_0, max, false);
        addConfiguration(DEATH_TYPES, v3_2, max, true);
        addConfiguration(GAME_MODES, v3_2, max, true);
        addConfiguration(HIT_SOUNDS, v3_3, max, true);
        addConfiguration(ITEMS_CLICKED, v3_3, max, true);
        addConfiguration(ITEMS_HELD, v3_3, max, true);
        addConfiguration(ITEMS_SWUNG, v3_3, max, true);
        addConfiguration(LANGUAGE_EN_US, v5_0, max, false);
        addConfiguration(LANGUAGE_ES_LA, v5_0, max, false);
        addConfiguration(LANGUAGE_PT_BR, v5_0, max, false);
        addConfiguration(LANGUAGE_ZH_CN, v5_0, max, false);
        addConfiguration(SOUNDS, v4_0, max, true);
        addConfiguration(WORLD_TIME_TRIGGERS, v3_0, max, true);
    }

    private Configurations() {
    }

    public static @NotNull ConfigurationManager manager() {
        return manager;
    }

    /**
     * Adds a configuration to be loaded by PlayMoreSounds' config manager, and defines if it should be accepted by
     * "/pms editor" command.
     * <p>
     * In order to be added to editable configurations, the file name of the configuration must be unique, that is to
     * use it as an argument in /pms edit {@literal <config name>}.
     *
     * @param config         The configuration to register.
     * @param editableInGame If /pms editor will accept this config as editable.
     * @return true if the configuration was added to editable configurations.
     */
    public static boolean addConfiguration(@NotNull ConfigurationHolder config, boolean editableInGame) {
        return addConfiguration(config, null, null, editableInGame);
    }

    /**
     * Adds a configuration to be loaded by PlayMoreSounds' config manager, and defines if it should be accepted by
     * "/pms editor" command.
     * <p>
     * In order to be added to editable configurations, the file name of the configuration must be unique, that is to
     * use it as an argument in /pms edit {@literal <config name>}.
     *
     * @param config         The configuration to register.
     * @param minVersion     The minimum version the configuration can be.
     * @param maxVersion     The maximum version the configuration can be.
     * @param editableInGame If /pms editor will accept this config as editable.
     * @return true if the configuration was added to editable configurations.
     */
    public static boolean addConfiguration(@NotNull ConfigurationHolder config, @Nullable ComparableVersion minVersion, @Nullable ComparableVersion maxVersion, boolean editableInGame) {
        manager.registerConfiguration(config, minVersion, maxVersion);
        return editableConfigs.putIfAbsent(config.path().getFileName().toString(), config) == null;
    }

    public static @NotNull Map<String, ConfigurationHolder> editableConfigurations() {
        return Collections.unmodifiableMap(editableConfigs);
    }
}
