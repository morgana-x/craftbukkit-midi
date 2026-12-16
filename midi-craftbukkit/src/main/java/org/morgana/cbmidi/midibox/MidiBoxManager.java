package org.morgana.cbmidi.midibox;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Sign;
import org.morgana.cbmidi.MidiPlugin;

import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;

public class MidiBoxManager {
    public static HashMap<Location, MidiBox> MidiPlayerCache = new HashMap<Location, MidiBox>();
    public static HashMap<Location, MidiBox> MidiPlayerSignCache = new HashMap<Location, MidiBox>();

    public void tick()
    {
        Vector<MidiBox> expired = new Vector<MidiBox>();
        for (MidiBox p : MidiPlayerCache.values()) {
            if (p.hasExpired()) {
                expired.add(p);
                continue;
            }

            try {
                p.updateScreen();
            }
            catch (Exception e) {
                MidiPlugin.log(Level.SEVERE, "Error ticking midi boxes " + e.toString());
            }
        }

        for (MidiBox p : expired) {
            try {
                p.setInactiveText();
            }
            catch (Exception e)
            {
                MidiPlugin.log(Level.SEVERE, "Error setting inactive text " + e.toString());
            }

            try {
                removeBox(p);
            }
            catch (Exception e)
            {
                MidiPlugin.log(Level.SEVERE, "Error removing cached box " + e.toString());
            }
        }

    }

    public void addBox(MidiBox b)
    {
        MidiPlayerCache.put(b.block.getLocation(), b);
        MidiPlayerSignCache.put(b.cachedSignLocation, b);
    }

    public void removeBox(MidiBox b)
    {
        MidiPlayerCache.remove(b.block.getLocation());
        MidiPlayerSignCache.remove(b.cachedSignLocation);

        b.Dispose();
    }

    public MidiBox getCachedMidiBoxatLocation(Location l)
    {
        Block b = l.getWorld().getBlockAt(l);
        if ( (b.getState() instanceof Sign) && MidiPlayerSignCache.containsKey(l))
            return MidiPlayerSignCache.get(l);

        if (b.getType() == Material.NOTE_BLOCK && MidiPlayerCache.containsKey(l))
            return MidiPlayerCache.get(l);

        return null;
    }

    public MidiBox getOrCreateExistingMidiBox(Location l)
    {
        MidiBox box = getCachedMidiBoxatLocation(l);
        if (box != null)
            return box;

        Block block = l.getWorld().getBlockAt(l);
        if (!MidiBox.isMidiBox(block))
            return null;

        Block noteBlock = ((block.getType() == Material.NOTE_BLOCK ) ? block : MidiBox.getNoteBlockFromSign(block));

        if (noteBlock == null)
            return null;

        box = new MidiBox(noteBlock);

        addBox(box);

        return box;
    }

    public MidiBox createNewMidiBox(Block b, BlockFace signFace)
    {
        MidiBox box;

        box = getOrCreateExistingMidiBox(b.getLocation());
        if (box != null)
            return box;

        box = MidiBox.SetupMidiBox(b, signFace);
        if (box != null) {
            addBox(box);
        }
        return box;
    }
}
