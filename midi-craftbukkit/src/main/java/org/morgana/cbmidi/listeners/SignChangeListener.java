package org.morgana.cbmidi.listeners;

import org.bukkit.ChatColor;
import org.bukkit.event.block.BlockListener;
import org.bukkit.event.block.SignChangeEvent;
import org.morgana.cbmidi.midibox.MidiBox;

public class SignChangeListener extends BlockListener {

    public void onSignChange(SignChangeEvent e)
    {
        if (e.isCancelled())
            return;

        // prevent cheating midi boxes in
        if (e.getLine(0).trim().equals(MidiBox.MidiBoxIdentifier) &&
            !e.getPlayer().hasPermission("MidiAdmin"))
        {
            e.getPlayer().sendMessage(ChatColor.RED + "Need MidiAdmin permission to place " + MidiBox.MidiBoxIdentifier + ChatColor.RED + " at top of sign!");
            e.setCancelled(true);
            return;
        }

    }
}
