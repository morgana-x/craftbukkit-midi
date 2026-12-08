package org.morgana.cbmidi.listeners;

import org.bukkit.Material;
import org.bukkit.block.Sign;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.morgana.cbmidi.MidiPlugin;

public class InteractListener implements Listener {

    MidiPlugin plugin;

    public InteractListener(MidiPlugin p)
    {
        plugin = p;

    }
    void onBlockBreak(PlayerInteractEvent event)
    {
        if (event.isCancelled())
            return;

        if (! (event.getClickedBlock() instanceof Sign))
            return;

        Sign s = (Sign)event.getClickedBlock();

        s.getLine(0).trim().toLowerCase().equals("[midi]");

        // todo aerufheaifvfkaWSegfvu
    }
}
