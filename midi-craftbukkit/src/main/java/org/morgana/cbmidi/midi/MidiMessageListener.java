package org.morgana.cbmidi.midi;

interface MidiMessageListener extends java.util.EventListener {
    void played(BukkitMidiMsg e);
}
