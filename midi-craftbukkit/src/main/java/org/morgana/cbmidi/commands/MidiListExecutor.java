package org.morgana.cbmidi.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.morgana.cbmidi.MidiPlugin;

import java.util.List;

public class MidiListExecutor implements CommandExecutor {

    final int pageSize = 5;

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] args) {

        List<String> songs;

        int page = 0;

        if (args.length > 0) {
            try {
                page = Integer.parseInt(args[0]) - 1;
                if (page < 0)
                    page = 0;
            }
            catch (Exception ignored)
            {

            }
        }

        if (commandSender instanceof Player) {
            songs = MidiPlugin.getSongs(MidiPlugin.Instance.getMidiUploadFolder((Player) commandSender), false);
            commandSender.sendMessage("Your uploaded songs:");
        }
        else
            songs = MidiPlugin.getSongs();

        int maxPages = songs.size() / pageSize;

        if (page > maxPages)
            page = maxPages;

        int start = page * pageSize;

        for (int i = start; i < start + pageSize && i < songs.size(); i++)
            commandSender.sendMessage(ChatColor.GREEN.toString() + i + ". " + ChatColor.LIGHT_PURPLE + songs.get(i));

        commandSender.sendMessage(ChatColor.GREEN.toString() + (page + 1) + ChatColor.RED  + " / " + ChatColor.GREEN  + (maxPages + 1));

        return true;
    }
}