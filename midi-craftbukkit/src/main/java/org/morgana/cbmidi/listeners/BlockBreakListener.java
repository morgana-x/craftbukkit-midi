package org.morgana.cbmidi.listeners;

import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockListener;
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
        if (box != null)
            box.expired = true;
    }
}
