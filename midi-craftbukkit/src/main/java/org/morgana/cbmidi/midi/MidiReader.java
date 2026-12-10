package org.morgana.cbmidi.midi;

import org.bukkit.Instrument;
import org.morgana.cbmidi.MidiPlugin;

import javax.sound.midi.*;
import javax.swing.event.EventListenerList;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.logging.Level;


public class MidiReader {

    private Sequence sequence;

    private HashMap<Track, MidiTrackData> events;

    private double tick;

    private double bpm = 120;

    private boolean loop = false;

    private EventListenerList listeners = new EventListenerList();

    public void registerMidiMessageEvent(MidiMessageListener l)
    {
        listeners.add(MidiMessageListener.class, l);
    }
    public void unregisterMidiMessageEvent(MidiMessageListener l)
    {
        listeners.remove(MidiMessageListener.class, l);
    }

    public void registerStoppedEvent(MidiStopListener l)
    {
        listeners.add(MidiStopListener.class, l);
    }
    public void unregisterStopppedEvent(MidiStopListener l)
    {
        listeners.remove(MidiStopListener.class, l);
    }

    public void registerPlayedEvent(MidiPlayListener l)
    {
        listeners.add(MidiPlayListener.class, l);
    }
    public void unregisterPlayedEvent(MidiPlayListener l)
    {
        listeners.remove(MidiPlayListener.class, l);
    }

    public boolean isPlaying() {
        return playing;
    }

    public boolean isLooped() {
        return loop;
    }

    static HashMap<Integer, Instrument> percussionInstrumentMap = new HashMap<Integer, Instrument>();


    HashMap<Integer, Instrument> instrumentMap;

    void initDefaultInstruments()
    {
        instrumentMap = new HashMap<Integer, Instrument>();


        for (int i = 0; i < 8; i++)
            instrumentMap.put(i, Instrument.PIANO);

        for (int i = 0x18; i < 0x1f; i++)
            instrumentMap.put(i, Instrument.BASS_GUITAR);

        for (int i = 0x20; i < 0x28; i++)
            instrumentMap.put(i, Instrument.BASS_DRUM);

        instrumentMap.put(0x70, Instrument.SNARE_DRUM);
        instrumentMap.put(0x71, Instrument.BASS_DRUM);
        instrumentMap.put(0x72, Instrument.BASS_DRUM);
        instrumentMap.put(0x73, Instrument.BASS_DRUM);
        instrumentMap.put(0x74, Instrument.BASS_DRUM);
        instrumentMap.put(0x75, Instrument.BASS_DRUM);
        instrumentMap.put(0x76, Instrument.BASS_DRUM);
        instrumentMap.put(0x77, Instrument.SNARE_DRUM);


    }

    static void initPercussion()
    {
        if (!percussionInstrumentMap.isEmpty())
            return;

        percussionInstrumentMap.put(0x23, Instrument.BASS_DRUM);
        percussionInstrumentMap.put(0x24, Instrument.BASS_DRUM);
        percussionInstrumentMap.put(0x25, Instrument.STICKS);
        percussionInstrumentMap.put(0x26, Instrument.SNARE_DRUM);
        percussionInstrumentMap.put(0x27, Instrument.STICKS); // CLAP
        percussionInstrumentMap.put(0x28, Instrument.SNARE_DRUM);
        percussionInstrumentMap.put(0x29, Instrument.BASS_DRUM); // TOM
        percussionInstrumentMap.put(0x2A, Instrument.SNARE_DRUM); // hihat
        percussionInstrumentMap.put(0x2B, Instrument.BASS_DRUM); // Tom
        percussionInstrumentMap.put(0x2C, Instrument.SNARE_DRUM); // Hihat
        percussionInstrumentMap.put(0x2D, Instrument.BASS_DRUM); // Tom
        percussionInstrumentMap.put(0x2E, Instrument.SNARE_DRUM); // Hihat
        percussionInstrumentMap.put(0x2F, Instrument.BASS_DRUM); // Tom
        percussionInstrumentMap.put(0x30, Instrument.BASS_DRUM); // Tom
        percussionInstrumentMap.put(0x31, Instrument.SNARE_DRUM); // Crash
        percussionInstrumentMap.put(0x32, Instrument.SNARE_DRUM); // High tom
        percussionInstrumentMap.put(0x33, Instrument.SNARE_DRUM); // Ride Cymbal
        percussionInstrumentMap.put(0x34, Instrument.SNARE_DRUM); // Chinese Cymbal
        percussionInstrumentMap.put(0x35, Instrument.SNARE_DRUM); // Ride bell
        percussionInstrumentMap.put(0x36, Instrument.SNARE_DRUM); // Tambourine
        percussionInstrumentMap.put(0x37, Instrument.SNARE_DRUM); // Splash cymbal
        percussionInstrumentMap.put(0x38, Instrument.STICKS); // Cowbell
        percussionInstrumentMap.put(0x39, Instrument.SNARE_DRUM); // Crash
        percussionInstrumentMap.put(0x3A, Instrument.STICKS); // Vibraslap
        percussionInstrumentMap.put(0x3B, Instrument.SNARE_DRUM); // Ride
        percussionInstrumentMap.put(0x3C, Instrument.SNARE_DRUM); // High bongo
        percussionInstrumentMap.put(0x3D, Instrument.BASS_DRUM); // Low bongo
        percussionInstrumentMap.put(0x3E, Instrument.BASS_GUITAR); // Mute high contra
        percussionInstrumentMap.put(0x3F, Instrument.SNARE_DRUM); // Open high contra
        percussionInstrumentMap.put(0x40, Instrument.BASS_DRUM); // Low conga
        percussionInstrumentMap.put(0x41, Instrument.SNARE_DRUM); // High timbale
        // dear god
        percussionInstrumentMap.put(0x42, Instrument.BASS_DRUM); // Low timbale
        percussionInstrumentMap.put(0x43, Instrument.SNARE_DRUM); // High agogo
        percussionInstrumentMap.put(0x44, Instrument.BASS_DRUM); // Low agogo
        percussionInstrumentMap.put(0x45, Instrument.BASS_GUITAR); // Cabascas
        percussionInstrumentMap.put(0x46, Instrument.BASS_DRUM); // Marscas
        percussionInstrumentMap.put(0x47, Instrument.PIANO); // short whistle
        percussionInstrumentMap.put(0x48, Instrument.PIANO); // long whistle
        percussionInstrumentMap.put(0x49, Instrument.SNARE_DRUM); // Short guiro
        percussionInstrumentMap.put(0x4A, Instrument.BASS_DRUM); // long guiro
        percussionInstrumentMap.put(0x4B, Instrument.STICKS); // claves
        percussionInstrumentMap.put(0x4C, Instrument.BASS_DRUM); // High wood block
        percussionInstrumentMap.put(0x4D, Instrument.BASS_DRUM); // low wood block
        percussionInstrumentMap.put(0x4E, Instrument.BASS_DRUM); // mute cuica
        percussionInstrumentMap.put(0x4F, Instrument.SNARE_DRUM); // open cuica
        percussionInstrumentMap.put(0x50, Instrument.BASS_GUITAR); // mute triangle
        percussionInstrumentMap.put(0x51, Instrument.PIANO); // open triangle
    }

    Instrument getInstrument(int pc, int channel)
    {
        if (channel == 9 && percussionInstrumentMap.containsKey(pc))
            return percussionInstrumentMap.get(pc);

        if (instrumentMap.containsKey(pc))
            return instrumentMap.get(pc);

        return Instrument.PIANO;
    }

    public boolean setLooped(boolean looped)
    {
        loop = looped;
        return looped;
    }

    private boolean playing = false;

    public void loadSequence(Sequence s)
    {
        initDefaultInstruments();
        initPercussion();

        sequence = s;
        bpm = 120;

        events = new HashMap<Track, MidiTrackData>();

        for (Track track : sequence.getTracks()) {
            events.put(track, new MidiTrackData());
        }
    }

    public boolean paused = false;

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
        paused = false;

        lastTick = System.nanoTime();

        for (MidiPlayListener l : listeners.getListeners(MidiPlayListener.class)) {
            l.played();
        }
    }

    public void Pause()
    {
        playing = false;
        paused = true;
    }

    public void Stop()
    {
        Pause();
        paused = false;
        for (Track track : sequence.getTracks()) {
            events.put(track, new MidiTrackData());
        }
        tick = 0;
        nextTick = System.nanoTime();
        lastClock = 0;

        for (MidiStopListener l : listeners.getListeners(MidiStopListener.class)) {
            l.stopped();
        }
    }


    long lastClock = 0;


    private void processEvent(MidiEvent e, Track track, MidiTrackData trackData)
    {
        if (e.getMessage() instanceof ShortMessage) {
            ShortMessage sm = (ShortMessage) e.getMessage();

            int ch = sm.getChannel();

            int d1 = sm.getData1();
            int d2 = sm.getData2();

            switch ( sm.getCommand()) {
                case ShortMessage.TIMING_CLOCK:

                    long now = System.nanoTime();
                    if (lastClock == 0) {
                        lastClock = now;
                        break;
                    }

                    long time = now - lastClock;

                    if (time > 0)
                        bpm = 6000000000.0 / (time * 24);

                    lastClock = now;
                    break;
                case ShortMessage.PROGRAM_CHANGE:
                    trackData.Instrument = getInstrument(d1, ch);
                    break;
                case ShortMessage.CONTROL_CHANGE:
                    if (d1 == 0x07)
                        trackData.Volume = (byte)d2;
                    break;
                case ShortMessage.NOTE_ON:
                    if (trackData.Volume == 0) // skip muted
                        return;
                    break;
            }
        }


        if (e.getMessage() instanceof MetaMessage)
        {
            MetaMessage mm = (MetaMessage)e.getMessage();

            byte[] data = mm.getData();


            switch(mm.getType())
            {
                case 0x51:
                    bpm = 60_000_000.0 / (((data[0] & 0xFF) << 16) |
                            ((data[1] & 0xFF) << 8) |
                            (data[2] & 0xFF));
                    break;
                case 0x04:
                    String instrumentName = new String(Arrays.copyOfRange(data, 1, data.length), StandardCharsets.US_ASCII);
                    MidiPlugin.Instance.logger(Level.INFO, "Instrument: " + instrumentName);
                    break;

            }
        }

        MidiMessageListener[] ls = listeners.getListeners(MidiMessageListener.class);
        for (MidiMessageListener l : ls) {
            l.played( new BukkitMidiMsg(e.getMessage(), trackData.Instrument));
        }
    }



    private void step()
    {
        for (Track t : sequence.getTracks()) {
            MidiTrackData trackMeta = events.get(t);

            while (trackMeta.EventIndex < t.size()) {
                MidiEvent e = t.get(trackMeta.EventIndex);

                if (tick < e.getTick())
                    break;

                processEvent(e, t, trackMeta);

                trackMeta.EventIndex++;
            }
        }

        if (tick >= sequence.getTickLength()) {
            if (loop)
                Start();
            else
                Stop();
        }
    }


    long nextTick = System.nanoTime();

    private long lastTick;

    public void Tick()
    {
        long now = System.nanoTime();

        double elapsed = (now - lastTick) / 1000000000.0;
        lastTick = now;

        if (!playing)
            return;

        float t = sequence.getDivisionType();

        int r = sequence.getResolution();

        double duration = t == Sequence.PPQ ? ((bpm * r) / 60) : (r * t);

        tick += elapsed * duration;

        step();
    }
}
