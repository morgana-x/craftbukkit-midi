package org.morgana.cbmidi.midi;

import com.sun.media.sound.StandardMidiFileReader;

import javax.sound.midi.*;
import javax.sound.midi.spi.MidiFileReader;
import javax.swing.event.EventListenerList;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.time.Instant;
import java.util.HashMap;


public class MidiReader {

    private Sequence sequence;

    private HashMap<Track, Integer> events;

    private long tick;

    private double bpm = 120;

    private boolean loop = false;

    private EventListenerList listeners = new EventListenerList();

    public void addMidiEventListener(MidiMessageListener l)
    {
        listeners.add(MidiMessageListener.class, l);
    }

    public void removeMidiEventListener(MidiMessageListener l)
    {
        listeners.remove(MidiMessageListener.class, l);
    }

    public boolean isPlaying() {
        return playing;
    }

    public boolean isLooped() {
        return loop;
    }

    public boolean setLooped(boolean looped)
    {
        loop = looped;
        return looped;
    }

    private boolean playing = false;

    public void loadSequence(Sequence s)
    {
        sequence = s;
        bpm = 120;

        events = new HashMap<Track, Integer>();

        for (Track track : sequence.getTracks()) {
            events.put(track, 0);
        }
    }

    public MidiReader(Sequence s)
    {
        loadSequence(s);
    }


    public MidiReader(File f) throws InvalidMidiDataException, IOException {
        MidiFileReader mr = new StandardMidiFileReader();
        loadSequence(mr.getSequence(f));
    }

    public MidiReader(InputStream s) throws InvalidMidiDataException, IOException {
        MidiFileReader mr = new StandardMidiFileReader();
        loadSequence(mr.getSequence(s));
    }

    public MidiReader(URL u) throws InvalidMidiDataException, IOException {
        MidiFileReader mr = new StandardMidiFileReader();
        loadSequence(mr.getSequence(u));
    }

    public void Start()
    {
        Stop();
        Play();
    }

    public void Play()
    {
        playing = true;
    }

    public void Pause()
    {
        playing = false;
    }

    public void Stop()
    {
        Pause();
        tick = 0;

    }


    Instant lastClock = null;

    private void step()
    {
        if (!playing)
            return;

        for (Track t : sequence.getTracks()) {
            int cEvent = events.get(t);
            if (cEvent == t.size())
                continue;

            MidiEvent e = t.get(cEvent);

            long eTick = e.getTick();

            if (tick < eTick)
                continue;

            if (e.getMessage() instanceof ShortMessage)
            {
                ShortMessage sm = (ShortMessage)e.getMessage();

                int cmd = sm.getCommand();
                if (cmd == ShortMessage.TIMING_CLOCK)
                {
                   if (lastClock == null)
                   {
                       lastClock = Instant.now();
                   }
                   else
                   {
                       long milliseconds = Instant.now().toEpochMilli() - lastClock.toEpochMilli();
                       bpm = (milliseconds / 24) * 60;
                       lastClock = null;
                   }
                }
            }


            MidiMessageListener[] ls = listeners.getListeners(MidiMessageListener.class);
            for (MidiMessageListener l : ls) {
                l.played( new BukkitMidiMsg(e.getMessage()));
            }

            events.put(t, cEvent + 1);
        }

        tick = tick + 1;

        if (tick >= sequence.getTickLength()) {
            if (loop)
                Start();
            else
                Stop();
        }
    }


    Instant nextTick = Instant.now();

    public void Tick()
    {
        if (Instant.now().toEpochMilli() < nextTick.toEpochMilli())
            return;

        float t = sequence.getDivisionType();

        int r = sequence.getResolution();

        double duration = t == Sequence.PPQ ? (60.0 / (bpm * r)) : 1.0 / (r * t);

        nextTick = Instant.now().plusMillis((long)(1000 * duration));

        step();
    }
}
