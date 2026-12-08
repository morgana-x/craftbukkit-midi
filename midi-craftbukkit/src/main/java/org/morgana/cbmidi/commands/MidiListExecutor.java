package org.morgana.cbmidi.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.morgana.cbmidi.MidiPlugin;

public class MidiListExecutor implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {

        for (String song: MidiPlugin.getSongs()) {
            commandSender.sendMessage(song);
        }

        return true;
    }
}
