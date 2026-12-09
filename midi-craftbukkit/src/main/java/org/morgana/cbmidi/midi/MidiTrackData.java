package org.morgana.cbmidi.midi;

import org.bukkit.Instrument;

import java.util.HashMap;

public class MidiTrackData {

    public Instrument Instrument;

    public int EventIndex = 0;

    public byte Volume = 127;

    public MidiTrackData()
    {
        this.Instrument = org.bukkit.Instrument.PIANO;
    }
}
