package org.morgana.cbmidi.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.morgana.cbmidi.MidiPlugin;

public class MidiReloadExecutor  implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] args) {
        MidiPlugin.Instance.config.reload();

        commandSender.sendMessage("Reloaded Midi Config");
        return true;
    }
}
