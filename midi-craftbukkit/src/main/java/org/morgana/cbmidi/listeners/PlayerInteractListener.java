package org.morgana.cbmidi.listeners;

import org.bukkit.Material;
import org.bukkit.block.NoteBlock;
import org.bukkit.block.Sign;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerListener;
import org.morgana.cbmidi.MidiPlugin;
import org.morgana.cbmidi.midi.MidiPlayer;

public class PlayerInteractListener extends PlayerListener {

    MidiPlugin plugin;

    public PlayerInteractListener(MidiPlugin p)
    {
        plugin = p;

    }

    public void onPlayerInteract(PlayerInteractEvent event)
    {
        if (event.isCancelled())
            return;

        if (event.getClickedBlock() instanceof NoteBlock && event.getItem().getType() == Material.SIGN) {
            MidiPlayer p = MidiPlugin.Instance.midiManager.getMidiPlayerAtLocation(event.getClickedBlock().getLocation());
            if (p == null)
            {

            }
            return;
        }

        if (!(event.getClickedBlock() instanceof Sign))
            return;

        Sign s = (Sign)event.getClickedBlock();

        s.getLine(0).trim().toLowerCase().equals("[midi]");

        // todo aerufheaifvfkaWSegfvu
    }
}
