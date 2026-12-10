package org.morgana.cbmidi;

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

        generateConfigOption("settings.midibox.createitem.value", Material.DIAMOND.getId());
        generateConfigOption("settings.midibox.createitem.info", "Item that you right click a note block with to make a midi mbox");

        generateConfigOption("settings.midibox.dropitem.value", true);
        generateConfigOption("settings.midibox.dropitem.info", "Drop the item used to make the box on destruction");

        generateConfigOption("settings.midibox.inactivetime.value", 300000);
        generateConfigOption("settings.midibox.inactivetime.info", "Amount of milliseconds of inactivity (no input or song currently playing) before the player is unloaded from cache");

    }

    public void generateConfigOption(String key, Object defaultValue) {
        if (this.getProperty(key) == null) {
            this.setProperty(key, defaultValue);
        }
        final Object value = this.getProperty(key);
        this.removeProperty(key);
        this.setProperty(key, value);
    }

    //Getters Start
    public Object getConfigOption(String key) {
        return this.getProperty(key);
    }

    public String getConfigString(String key) {
        return String.valueOf(getConfigOption(key));
    }

    public Integer getConfigInteger(String key) {
        return Integer.valueOf(getConfigString(key));
    }

    public Long getConfigLong(String key) {
        return Long.valueOf(getConfigString(key));
    }

    public Double getConfigDouble(String key) {
        return Double.valueOf(getConfigString(key));
    }

    public Boolean getConfigBoolean(String key) {
        return Boolean.valueOf(getConfigString(key));
    }
}
