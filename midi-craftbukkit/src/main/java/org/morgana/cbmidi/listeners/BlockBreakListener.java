package org.morgana.cbmidi.listeners;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockListener;
import org.bukkit.inventory.ItemStack;
import org.morgana.cbmidi.MidiPlugin;
import org.morgana.cbmidi.midi.MidiPlayer;
import org.morgana.cbmidi.midibox.MidiBox;

public class BlockBreakListener extends BlockListener {
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled())
            return;

        MidiPlayer player = MidiPlugin.Instance.midiManager.getMidiPlayerAtLocation(event.getBlock().getLocation());
        if (player != null) {
            player.Stop();
            player.dispose = true;
        }

        MidiBox box = MidiPlugin.Instance.midiBoxManager.getCachedMidiBoxatLocation(event.getBlock().getLocation());
        if (box != null) {
            box.expired = true;

            Block sign = box.getSign();
            if (sign != null)
                sign.setType(Material.AIR); // destroy sign before it drops

            if (MidiPlugin.Instance.config.getConfigBoolean("settings.midibox.dropitem.value"))
                event.getBlock().getWorld().dropItem(event.getBlock().getLocation(),
                        new ItemStack(MidiPlugin.Instance.config.getConfigInteger("settings.midibox.createitem.value"), 1));
        }
    }
}
