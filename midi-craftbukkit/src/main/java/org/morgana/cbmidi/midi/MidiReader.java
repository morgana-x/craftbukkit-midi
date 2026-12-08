package org.morgana.cbmidi.midi;

import org.morgana.cbmidi.MidiPlugin;

import javax.sound.midi.*;
import javax.swing.event.EventListenerList;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.HashMap;
import java.util.logging.Level;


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
        loadSequence(MidiSystem.getSequence(f));
    }

    public MidiReader(InputStream s) throws InvalidMidiDataException, IOException {
        loadSequence(MidiSystem.getSequence(s));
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
        for (Track track : sequence.getTracks()) {
            events.put(track, 0);
        }
        tick = 0;
        nextTick = System.nanoTime();
        lastClock = null;
    }


    Instant lastClock = null;


    private void processEvent(MidiEvent e)
    {
        if (e.getMessage() instanceof ShortMessage) {
            ShortMessage sm = (ShortMessage) e.getMessage();

            int cmd = sm.getCommand();
            if (cmd == ShortMessage.TIMING_CLOCK) {
                if (lastClock == null) {
                    lastClock = Instant.now();
                } else {
                    long time = Instant.now().toEpochMilli() - lastClock.toEpochMilli();

                    if (time > 0)
                        bpm = 60000.0 / (time * 24);

                    MidiPlugin.Instance.logger(Level.INFO, "Updated BPM to " + bpm + " from " + bpm);
                    lastClock = Instant.now();
                }
            }
        }


        // ChatGPT
        if (e.getMessage() instanceof MetaMessage)
        {
            MetaMessage mm = (MetaMessage)e.getMessage();

            if (mm.getType() == 0x51)
            {
                byte[] data = mm.getData();

                int microsPerQuarter =
                        ((data[0] & 0xFF) << 16) |
                                ((data[1] & 0xFF) << 8) |
                                (data[2] & 0xFF);

                bpm = 60_000_000.0 / microsPerQuarter;
            }
        }

        MidiMessageListener[] ls = listeners.getListeners(MidiMessageListener.class);
        for (MidiMessageListener l : ls) {
            l.played( new BukkitMidiMsg(e.getMessage()));
        }
    }



    private void step()
    {
        if (!playing)
            return;


        for (Track t : sequence.getTracks()) {
            int cEvent = events.get(t);

            while (cEvent < t.size()) {
                MidiEvent e = t.get(cEvent);

                if (tick < e.getTick())
                    break;

                processEvent(e);
                cEvent++;
            }

            events.put(t, cEvent);
        }

        tick = tick + 1;

        if (tick >= sequence.getTickLength()) {
            if (loop)
                Start();
            else
                Stop();
        }
    }


    long nextTick = System.nanoTime();

    public void Tick()
    {
       if (System.nanoTime() < nextTick)
            return;

        float t = sequence.getDivisionType();

        int r = sequence.getResolution();

        double duration = t == Sequence.PPQ ? (60.0 / (bpm * r)) : 1.0 / (r * t);

      //  MidiPlugin.Instance.logger(Level.INFO, "Duration: " + duration);

        nextTick = nextTick + ((long)(1000000000 * duration));

        step();
    }
}
