package org.morgana.cbmidi;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.util.config.Configuration;

import java.io.File;

public class MidiPluginConfig extends Configuration {

    public MidiPluginConfig(File file) {
        super(file);
        reload();
    }

    public void reload() {
        this.load();
        this.write();
        this.save();
    }

    private void write() {

        generateConfigOption("settings.midibox.enabled.value", true);
        generateConfigOption("settings.midibox.enabled.info", "Whether the creation of midiboxes should be enabled");

        generateConfigOption("settings.midibox.create_item.value", Material.DIAMOND.getId());
        generateConfigOption("settings.midibox.create_item.info", "Item that you right click a note block with to make a midi mbox");

        generateConfigOption("settings.midibox.drop_item.value", true);
        generateConfigOption("settings.midibox.drop_item.info", "Drop the item used to make the box on destruction");

        generateConfigOption("settings.midibox.inactive_time.value", 300000);
        generateConfigOption("settings.midibox.inactive_time.info", "Amount of milliseconds of inactivity (no input or song currently playing) before the player is unloaded from cache");

        generateConfigOption("settings.midibox.translation.click_start.value", ChatColor.GREEN + "Click to play");
        generateConfigOption("settings.midibox.translation.click_start.info", "Message that shows on an inactive MidiBox");

        generateConfigOption("settings.midibox.translation.now_playing.value", "Now Playing:");
        generateConfigOption("settings.midibox.translation.now_playing.info", "Message that shows for the current song");

        generateConfigOption("settings.midibox.translation.empty_folder.value", "EMPTY FOLDER");
        generateConfigOption("settings.midibox.translation.empty_folder.info", "Message for when the root folder is empty");

        generateConfigOption("settings.midibox.theme.song_menu.colour_selected.value", ChatColor.LIGHT_PURPLE.toString());
        generateConfigOption("settings.midibox.theme.song_menu.colour_selected.info", "Colour of a selected song in the song menu");

        generateConfigOption("settings.midibox.theme.song_menu.colour_unselected.value", ChatColor.DARK_GREEN.toString());
        generateConfigOption("settings.midibox.theme.song_menu.colour_unselected.info", "Colour of an unselected song in the song menu");

        generateConfigOption("settings.midibox.theme.song_menu.colour_empty.value", ChatColor.GRAY.toString());
        generateConfigOption("settings.midibox.theme.song_menu.colour_empty.info", "Colour of the empty message");

        generateConfigOption("settings.midibox.theme.song_menu.colour_index.value", ChatColor.GREEN.toString());
        generateConfigOption("settings.midibox.theme.song_menu.colour_index.info", "Colour of the index / cursor position number");

        generateConfigOption("settings.midibox.theme.song_menu.colour_divider.value", ChatColor.RED.toString());
        generateConfigOption("settings.midibox.theme.song_menu.colour_divider.info", "Colour of the divider between current pos / num entries");

        generateConfigOption("settings.midibox.theme.playing_menu.colour_playing.value", ChatColor.LIGHT_PURPLE.toString());
        generateConfigOption("settings.midibox.theme.playing_menu.colour_playing.info", "Colour of the currently playing song title");

        generateConfigOption("settings.midibox.theme.playing_menu.colour_selected.value", ChatColor.GREEN.toString());
        generateConfigOption("settings.midibox.theme.playing_menu.colour_selected.info", "Colour of the selected button");

        generateConfigOption("settings.midibox.theme.playing_menu.colour_unselected.value", ChatColor.DARK_GREEN.toString());
        generateConfigOption("settings.midibox.theme.playing_menu.colour_unselected.info", "Colour an unselected button");

        generateConfigOption("settings.midibox.theme.playing_menu.colour_status.value", ChatColor.GREEN.toString());
        generateConfigOption("settings.midibox.theme.playing_menu.colour_status.info", "Colour of the playing status like Now Playing:");

        generateConfigOption("settings.midibox.upload.max_file_size.value", 1000000);
        generateConfigOption("settings.midibox.upload.max_file_size.info", "Max number of bytes for uploaded midi files");

        generateConfigOption("settings.midibox.upload.max_files.value", 10);
        generateConfigOption("settings.midibox.upload.max_files.info", "Max number of uploaded midi files per user");

        generateConfigOption("settings.midibox.upload.whitelisted_domains.value", "");
        generateConfigOption("settings.midibox.upload.whitelisted_domains.info", "put whitelisted domains separated by a space like google.com bitmidi.com microsoft.com)");

    }

    public void generateConfigOption(String key, Object defaultValue) {
        if (this.getProperty(key) == null) {
            this.setProperty(key, defaultValue);
        }
        final Object value = this.getProperty(key);
        this.removeProperty(key);
        this.setProperty(key, value);
    }

    public Object getConfigOption(String key) {
        return this.getProperty(key);
    }

    public String getConfigString(String key) {
        return String.valueOf(getConfigOption(key));
    }

    public Integer getInt(String key) {
        return Integer.valueOf(getConfigString(key));
    }

    public Long getLong(String key) {
        return Long.valueOf(getConfigString(key));
    }

    public Boolean getBool(String key) {
        return Boolean.valueOf(getConfigString(key));
    }
}
