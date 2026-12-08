package org.morgana.cbmidi;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.morgana.cbmidi.commands.MidiListExecutor;
import org.morgana.cbmidi.commands.MidiPlayExecutor;
import org.morgana.cbmidi.listeners.InteractListener;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;

public class MidiPlugin extends JavaPlugin {

    public static MidiPlugin Instance;

    int scheduleTaskId = -1;


    public MidiManager midiManager;

    public Path getMidiFolder()
    {
        return getDataFolder().toPath().resolve("midi/");
    }

    @Override
    public void onEnable() {

        Instance = this;

        if (!Files.isDirectory(getMidiFolder())) {
            try {
                Files.createDirectory(getMidiFolder());
            } catch (IOException e) {
                logger(Level.WARNING, "Failed to create midi folder at " + getMidiFolder());
            }
        }

        midiManager = new MidiManager(this);

        PluginManager m = getServer().getPluginManager();

        m.registerEvent(Event.Type.PLAYER_INTERACT, new InteractListener(this), Event.Priority.Normal, this);

        scheduleTaskId = getServer().getScheduler().scheduleSyncRepeatingTask(this, this::Tick, 0, 1 );

        getCommand("listmidi").setExecutor(new MidiListExecutor());
        getCommand("playmidi").setExecutor(new MidiPlayExecutor());
    }

    @Override
    public void onDisable() {

        if (scheduleTaskId != -1)
            getServer().getScheduler().cancelTask(scheduleTaskId);
    }

    public void Tick()
    {
        try {
            midiManager.tick();
        }
        catch (Exception e)
        {
            logger(Level.SEVERE, e.toString());
        }
    }

    public void logger(Level level, String message) {
        Bukkit.getServer().getLogger().log(level, "[" + this.getDescription().getName() + "] " + message);
    }
}
