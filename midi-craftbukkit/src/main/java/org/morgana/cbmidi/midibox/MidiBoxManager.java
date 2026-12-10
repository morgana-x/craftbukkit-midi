package org.morgana.cbmidi.midibox;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.NoteBlock;
import org.bukkit.block.Sign;
import org.morgana.cbmidi.MidiPlugin;

import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;

public class MidiBoxManager {
    public static HashMap<Location, MidiBox> MidiPlayerCache = new HashMap<Location, MidiBox>();
    public static HashMap<Location, MidiBox> MidiPlayerSignCache = new HashMap<Location, MidiBox>();

    long nextTick = 0;

    public void tick()
    {
        if (System.nanoTime() < nextTick)
            return;

        nextTick = System.nanoTime() + 1000000000;

        Vector<MidiBox> expired = new  Vector<MidiBox>();
        for (MidiBox p: MidiPlayerCache.values()) {
            if (p.hasExpired())
                expired.add(p);
            else
                p.updateScreen();
        }

        for(MidiBox p: expired)
            removeBox(p);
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

        System.out.println("Removed cached midiplayer");
    }

    public MidiBox getCachedMidiBoxatLocation(Location l)
    {
        Block b = l.getWorld().getBlockAt(l);
        if (b.getType() == Material.WALL_SIGN && MidiPlayerSignCache.containsKey(l))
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

        box.updateScreen();

        return box;
    }

    public MidiBox createMidiBox(Block b, BlockFace signFace)
    {
        if (signFace.ordinal() > 3)
            return null;

        if (b.getType() != Material.NOTE_BLOCK)
            return null;

        NoteBlock noteState = (NoteBlock)b.getState();

        noteState.setRawNote((byte)16);

        Block signBlock = b.getRelative(signFace);
        signBlock.setType(Material.WALL_SIGN);

        Sign state = (Sign)(signBlock.getState());

        org.bukkit.material.Sign data = (org.bukkit.material.Sign)state.getData();
        data.setFacingDirection(signFace);

        state.setData(data);


        state.setLine(0, MidiBox.MidiBoxIdentifier);
        state.setLine(2, ChatColor.GREEN + "Click 2 Start!");

        state.update();

        return getOrCreateExistingMidiBox(b.getLocation());
    }
}
