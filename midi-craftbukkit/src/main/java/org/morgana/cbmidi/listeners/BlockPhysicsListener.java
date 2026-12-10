package org.morgana.cbmidi.listeners;


import org.bukkit.block.Block;
import org.bukkit.event.block.BlockListener;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.morgana.cbmidi.MidiPlugin;

public class BlockPhysicsListener extends BlockListener {
    @Override
    public void onBlockPhysics(BlockPhysicsEvent event) {
        if (event.isCancelled())
            return;

        Block b = event.getBlock();

        if (b == null || b.isEmpty())
            return;

        if (MidiPlugin.Instance.midiBoxManager.getCachedMidiBoxatLocation(b.getLocation()) != null)
            event.setCancelled(true);
    }
}
