package org.morgana.cbmidi.midi;

import org.bukkit.Instrument;
import javax.sound.midi.MidiMessage;

public class BukkitMidiMsg {

    public MidiMessage message;
    public Instrument instrument;

    public BukkitMidiMsg(MidiMessage m, Instrument i)
    {
        message = m;
        instrument = i;
    }

    public BukkitMidiMsg(MidiMessage m)
    {
        message = m;
        instrument = Instrument.PIANO;
    }
}
