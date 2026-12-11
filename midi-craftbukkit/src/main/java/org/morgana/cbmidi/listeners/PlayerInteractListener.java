package org.morgana.cbmidi.listeners;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.NoteBlock;
import org.bukkit.block.Sign;
import org.bukkit.event.Event;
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

    void interactBox(PlayerInteractEvent event, MidiBox midiBox, boolean initialised)
    {
        if (midiBox == null)
            return;

        event.setUseItemInHand(Event.Result.DENY);
        event.setUseInteractedBlock(Event.Result.DENY);
        event.setCancelled(true);

        if (!initialised) // dont want to accidentally start playing a song when waking up player
            return;

        if (event.getAction() == Action.LEFT_CLICK_BLOCK)
            midiBox.LeftClick(event.getPlayer());
        else
            midiBox.RightClick(event.getPlayer());
    }

    void createBox(PlayerInteractEvent event)
    {
        Block clickedBlock = event.getClickedBlock();

        ItemStack stack = event.getPlayer().getItemInHand();
        if (stack == null || clickedBlock == null)
            return;

        if (clickedBlock.getType() != Material.NOTE_BLOCK ||
                event.getAction() != Action.RIGHT_CLICK_BLOCK)
            return;


        if (stack.getType().getId() != MidiPlugin.Instance.config.getConfigInteger("settings.midibox.createitem.value")
                || stack.getAmount() <= 0)
            return;

        if (MidiPlugin.Instance.midiBoxManager.createNewMidiBox(clickedBlock, event.getBlockFace()) == null)
            return;

        stack.setAmount(stack.getAmount() - 1);
        if (stack.getAmount() < 1)
            event.getPlayer().setItemInHand(new ItemStack(Material.AIR));

        event.setCancelled(true);
    }

    public void onPlayerInteract(PlayerInteractEvent event)
    {
        if (event.isCancelled())
            return;

        if (!MidiPlugin.Instance.config.getConfigBoolean("settings.midibox.enabled.value"))
            return;

        Block clickedBlock = event.getClickedBlock();

        if (clickedBlock == null || clickedBlock.isEmpty())
            return;


        MidiBoxManager manager = MidiPlugin.Instance.midiBoxManager;

        boolean initialised = manager.getCachedMidiBoxatLocation(clickedBlock.getLocation()) != null;

        MidiBox midiBox = manager.getOrCreateExistingMidiBox(clickedBlock.getLocation());

        if (midiBox != null) {
            if (clickedBlock.getState() instanceof Sign)
                interactBox(event, midiBox, initialised);
            else if (clickedBlock.getState() instanceof NoteBlock) {
                event.setUseInteractedBlock(Event.Result.DENY); // stop default interactions
                if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                    event.setUseItemInHand(Event.Result.ALLOW);
                }
            }
        }
        else
            createBox(event);
    }
}
