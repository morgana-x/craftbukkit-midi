package org.morgana.cbmidi.listeners;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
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

        Block block = event.getBlock();
        if (block == null)
            return;

        Location loc = block.getLocation();

        MidiPlayer player = MidiPlugin.Instance.midiManager.getMidiPlayerAtLocation(loc);
        if (player != null) {
            player.Stop();
            player.dispose = true;
        }

        MidiBox box = MidiPlugin.Instance.midiBoxManager.getCachedMidiBoxatLocation(loc);
        if (box != null) {
            if (MidiBox.isSign(block))
            {
                event.setCancelled(true);
                return;
            }

            box.expired = true;

            Block sign = box.getSign();
            if (sign != null)
                sign.setType(Material.AIR); // destroy sign before it drops

            if (MidiPlugin.Instance.config.getConfigBoolean("settings.midibox.drop_item.value"))
                block.getWorld().dropItem(loc,
                        new ItemStack(MidiPlugin.getConfig().getConfigInteger("settings.midibox.create_item.value"), 1));
        }
    }
}
