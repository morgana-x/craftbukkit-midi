package org.morgana.cbmidi.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.morgana.cbmidi.midibox.MidiBoxUploadManager;

public class MidiUploadExecutor implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] args) {

        if (!(commandSender instanceof Player)) {
            commandSender.sendMessage("Use in-game");
            return false;
        }

        if (args.length == 0)
        {
            commandSender.sendMessage("Missing url");
            return false;
        }

        MidiBoxUploadManager.DownloadFile(String.join(" ", args), (Player)commandSender);
        return true;
    }
}
