package org.morgana.cbmidi.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.morgana.cbmidi.MidiPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class MidiListExecutor implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {
        try {
            for (Object f: Files.list(MidiPlugin.Instance.getMidiFolder()).toArray()) {
                commandSender.sendMessage(f.toString());
            }
        } catch (IOException e) {
            commandSender.sendMessage("Midi folder doesn't exist");
            return false;
        }
        return true;
    }
}
