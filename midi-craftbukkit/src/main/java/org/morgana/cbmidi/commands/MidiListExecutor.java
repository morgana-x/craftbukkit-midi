package org.morgana.cbmidi.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.morgana.cbmidi.MidiPlugin;

import java.util.List;

public class MidiListExecutor implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {

        List<String> songs;

        if (commandSender instanceof Player) {
            songs = MidiPlugin.getSongs(MidiPlugin.Instance.getMidiUploadFolder((Player) commandSender), false);
            commandSender.sendMessage("Your uploaded songs:");
        }
        else
            songs = MidiPlugin.getSongs();

        for (int i = 0; i < songs.size(); i++)
            commandSender.sendMessage(i + ". " + songs.get(i));

        return true;
    }
}
