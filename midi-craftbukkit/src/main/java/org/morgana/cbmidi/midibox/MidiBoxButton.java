package org.morgana.cbmidi.midibox;

import org.bukkit.entity.Player;

public class MidiBoxButton {

    public String Icon;

    public void Callback(Player p)
    {

    }

    public String GetIcon()
    {
        return Icon;
    }

    public MidiBoxButton(String name){
        Icon = name;
    }
    public MidiBoxButton(){
        Icon = "N";
    }

}
