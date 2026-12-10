package org.morgana.cbmidi.listeners;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerListener;
import org.bukkit.inventory.ItemStack;
import org.morgana.cbmidi.MidiPlugin;
import org.morgana.cbmidi.midibox.MidiBox;
import org.morgana.cbmidi.midibox.MidiBoxManager;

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

        Block clickedBlock = event.getClickedBlock();

        if (clickedBlock == null || clickedBlock.isEmpty())
            return;


        MidiBox midiBox;

        MidiBoxManager manager = MidiPlugin.Instance.midiBoxManager;

        boolean initialised = MidiPlugin.Instance.midiBoxManager.getCachedMidiBoxatLocation(clickedBlock.getLocation()) != null;

        midiBox = manager.getOrCreateExistingMidiBox(clickedBlock.getLocation());

        if (midiBox != null)
        {
            if (!initialised) // dont want to accidentally start playing a song when waking up player
                return;

            if (event.getAction() == Action.LEFT_CLICK_BLOCK)
                midiBox.LeftClick(event.getPlayer());
            else
                midiBox.RightClick(event.getPlayer());
            return;
        }

        ItemStack stack = event.getItem();
        if (stack == null)
            return;

        if (clickedBlock.getType() == Material.NOTE_BLOCK && event.getAction() == Action.RIGHT_CLICK_BLOCK)
        {
            if (stack.getType() == Material.DIAMOND && stack.getAmount() > 0) {

                MidiPlugin.Instance.midiBoxManager.createMidiBox(clickedBlock, event.getBlockFace());

                stack.setAmount(stack.getAmount() - 1);
            }
        }

        // todo aerufheaifvfkaWSegfvu
    }
}
