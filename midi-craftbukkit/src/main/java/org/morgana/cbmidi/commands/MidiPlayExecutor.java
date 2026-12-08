package org.morgana.cbmidi.commands;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.NoteBlock;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.morgana.cbmidi.MidiPlugin;
import org.morgana.cbmidi.midi.MidiPlayer;

import javax.sound.midi.InvalidMidiDataException;
import java.io.IOException;

public class MidiPlayExecutor implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] args) {

        if (!(commandSender instanceof Player)) {
            commandSender.sendMessage("Use in-game");
            return false;
        }

        Player sender = (Player)commandSender;

        if (args.length < 1)
        {
            sender.sendMessage("Missing name of midi file");
            return false;
        }

        MidiPlayer p = null;

        try {
            p = MidiPlugin.Instance.midiManager.createPlayer(args[0]);
        }
        catch (IOException ioe)
        {
            sender.sendMessage("File \""  + args[0] + "\" doesn't exist!");
            return false;
        }
        catch (InvalidMidiDataException me)
        {
            sender.sendMessage("Invalid / corrupt MIDI file");
            return false;
        }


        sender.getWorld().getBlockAt(sender.getLocation()).setType(Material.NOTE_BLOCK);

        p.origin = sender.getLocation();
        p.disposeOnStopped = false;
        p.Start();

        sender.sendMessage(p.midiReader.isPlaying() ? "Playing" : "Not playing");
        sender.sendMessage("Playing " + args[0] + "...");
        return true;
    }
}
