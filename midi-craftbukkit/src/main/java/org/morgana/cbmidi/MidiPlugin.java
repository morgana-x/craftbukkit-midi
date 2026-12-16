package org.morgana.cbmidi;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.morgana.cbmidi.commands.*;
import org.morgana.cbmidi.listeners.BlockBreakListener;
import org.morgana.cbmidi.listeners.BlockPhysicsListener;
import org.morgana.cbmidi.listeners.PlayerInteractListener;
import org.morgana.cbmidi.listeners.SignChangeListener;
import org.morgana.cbmidi.midi.MidiManager;
import org.morgana.cbmidi.midibox.MidiBoxManager;
import org.morgana.cbmidi.midibox.MidiBoxUploadManager;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Vector;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public class MidiPlugin extends JavaPlugin {

    public static MidiPlugin Instance;

    ScheduledExecutorService boxScheduler = Executors.newSingleThreadScheduledExecutor();
    ScheduledExecutorService playScheduler = Executors.newSingleThreadScheduledExecutor();
    ScheduledExecutorService downloadScheduler = Executors.newSingleThreadScheduledExecutor();

    public MidiManager midiManager;
    public MidiBoxManager midiBoxManager;
    public MidiBoxUploadManager midiBoxUploadManager;

    public MidiPluginConfig config;

    public Path getMidiFolder() { return getDataFolder().toPath().resolve("midi/"); }

    public Path getMidiUploadFolder()
    {
        return getMidiFolder().resolve("uploads/");
    }

    public Path getMidiUploadFolder(Player p) { return getMidiUploadFolder().resolve(p.getName().replace("/", "").replace("\\", "") +"/");}

    @Override
    public void onEnable() {

        Instance = this;


        if (!Files.isDirectory(getDataFolder().toPath())) {
            try {
                Files.createDirectory(getDataFolder().toPath());
            } catch (IOException e) {
                logger(Level.WARNING, "Failed to create data folder at " + getMidiFolder());
                logger(Level.WARNING, e.toString());
            }
        }

        config = new MidiPluginConfig(new File(getDataFolder(), "config.yml"));

        if (!Files.isDirectory(getMidiFolder())) {
            try {
                Files.createDirectory(getMidiFolder());
            } catch (IOException e) {
                logger(Level.WARNING, "Failed to create midi folder at " + getMidiFolder());
                logger(Level.WARNING, e.toString());
            }
        }

        if (!Files.isDirectory(getMidiUploadFolder())) {
            try {
                Files.createDirectory(getMidiUploadFolder());
            } catch (IOException e) {
                logger(Level.WARNING, "Failed to create upload folder at " + getMidiUploadFolder());
                logger(Level.WARNING, e.toString());
            }
        }

        midiManager = new MidiManager();
        midiBoxManager = new MidiBoxManager();
        midiBoxUploadManager = new MidiBoxUploadManager();

        PluginManager m = getServer().getPluginManager();

        m.registerEvent(Event.Type.PLAYER_INTERACT, new PlayerInteractListener(this), Event.Priority.Normal, this);
        m.registerEvent(Event.Type.BLOCK_BREAK, new BlockBreakListener(), Event.Priority.Lowest, this);
        m.registerEvent(Event.Type.BLOCK_PHYSICS, new BlockPhysicsListener(), Event.Priority.Highest, this);
        m.registerEvent(Event.Type.SIGN_CHANGE, new SignChangeListener(), Event.Priority.Highest, this);

        boxScheduler.scheduleAtFixedRate(midiBoxManager::tick, 0, 1000, TimeUnit.MILLISECONDS);
        playScheduler.scheduleAtFixedRate(midiManager::tick, 0, 1, TimeUnit.MILLISECONDS);
        downloadScheduler.scheduleAtFixedRate(midiBoxUploadManager::tick, 0, 50, TimeUnit.MILLISECONDS);

        getCommand("midilist").setExecutor(new MidiListExecutor());
        getCommand("midiplay").setExecutor(new MidiPlayExecutor());
        getCommand("midireload").setExecutor(new MidiReloadExecutor());
        getCommand("midiupload").setExecutor(new MidiUploadExecutor());
        getCommand("mididelete").setExecutor(new MidiDeleteExecutor());
        getCommand("midirename").setExecutor(new MidiRenameExecutor());
    }

    @Override
    public void onDisable() {
        boxScheduler.close();
        playScheduler.close();
        downloadScheduler.close();
    }

    public static List<String> getSongs(Path path, boolean showFolders)
    {
        Object[] files = new Object[]{};

        try {
            files = Files.list(path).toArray();
        } catch (IOException e) {
            Instance.logger(Level.SEVERE, "Failed to read midi folder");
        }

        Vector<String> songs = new Vector<String>();
        Vector<String> directories = new Vector<>();

        if (showFolders && !path.equals(Instance.getMidiFolder()))
            directories.add("../");

        for( Object f: files) {
            Path p = (Path)f;

            if (Files.isDirectory(p) && showFolders && !p.toString().endsWith("/..")) {
                String folderName = p.getFileName().toString() + "/";
                if (folderName.equals("uploads/") && path.equals(Instance.getMidiFolder()))
                    directories.add(0, folderName);
                else
                    directories.add(folderName);
                continue;
            }

            String songName = p.getFileName().toString();

            if ( songName.length() < 5 || !songName.toLowerCase().contains(".mid"))
                continue;

            songs.add(songName.substring(0,songName.length()-4));
        }

        if (showFolders)
        {
            directories.addAll(songs);
            return directories;
        }

        return songs;
    }

    public static List<String> getSongs()
    {
        return getSongs(Instance.getMidiFolder(), false);
    }

    public static void log(Level level, String message)
    {
        Instance.logger(level, message);
    }

    public void logger(Level level, String message) {
        Bukkit.getServer().getLogger().log(level, "[" + this.getDescription().getName() + "] " + message);
    }

    public static MidiPluginConfig getConfig()
    {
        return Instance.config;
    }
}
