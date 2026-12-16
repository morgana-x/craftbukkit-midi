package org.morgana.cbmidi.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.morgana.cbmidi.midibox.MidiBoxUploadManager;

import java.util.Arrays;

public class MidiRenameExecutor implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] args) {

        if (!(commandSender instanceof Player)) {
            commandSender.sendMessage("Use in-game");
            return false;
        }

        if (args.length < 1)
        {
            commandSender.sendMessage(ChatColor.RED + "Missing Index / Original filename");
            return false;
        }

        if (args.length < 2)
        {
            commandSender.sendMessage(ChatColor.RED + "Missing new file name!");
            return false;
        }

        Object[] combined = Arrays.stream(args).skip(1).toArray();

        String newName = "";

        for (Object o: combined)
            newName += " " + (String)o;

        try {
            int index = Integer.parseInt(args[0]);
            MidiBoxUploadManager.RenameFile(index, newName, (Player)commandSender);
        } catch (NumberFormatException e)
        {
            MidiBoxUploadManager.RenameFile(args[0], newName, (Player)commandSender);
        }
        return true;
    }
}
