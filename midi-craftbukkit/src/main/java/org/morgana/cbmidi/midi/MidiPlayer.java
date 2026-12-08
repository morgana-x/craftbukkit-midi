package org.morgana.cbmidi.midi;

import org.bukkit.*;
import org.bukkit.entity.Player;

import javax.sound.midi.ShortMessage;
import java.util.List;
import java.util.Vector;

public class MidiPlayer {
    public MidiReader midiReader;

    public Location origin = null;

    public World worldOutput = null;

    public boolean emitEffects = false;

    public boolean dispose = false;

    public boolean started = false;

    public boolean disposeOnStopped = true;

    public List<Player> playersOutput = new Vector<Player>();

    public boolean Playing() { return midiReader.isPlaying();}


    public void Start() { started = true; midiReader.Start();}

    public void Play() { started = true;  midiReader.Play();}

    public void Pause() { midiReader.Play();}

    public void Stop() { midiReader.Stop();}

    public boolean isLooped() { return midiReader.isLooped();}

    public void setLooped(boolean looped) { midiReader.setLooped(looped); }

    public void SetOrigin(World world, Location l)
    {
        worldOutput = world;
        origin = l;
    }

    public void SetPlayerOnly(List<Player> players)
    {
        worldOutput = null;
        playersOutput = players;
    }

    public void Tick()
    {
        midiReader.Tick();
    }

    public MidiPlayer(MidiReader r)
    {
        midiReader = r;
        r.addMidiEventListener(new MidiMessageListener() {
            @Override
            public void played(BukkitMidiMsg m) {
                if ( m.message instanceof ShortMessage)
                {
                    ShortMessage sm = (ShortMessage)m.message;

                    switch(sm.getCommand())
                    {
                        case ShortMessage.NOTE_ON:
                        {
                            playNote(m.instrument, sm.getData1(), sm.getData2());
                        }

                        case ShortMessage.NOTE_OFF:
                        {

                        }
                    }
                }
            }
        });
    }

    private void playNote(Player p, Instrument instrument, int note, int velocity)
    {
        if (origin != null && (origin.distance(p.getLocation()) > 1000))
            return;


        p.playNote(origin != null ? origin : p.getLocation(), instrument, new Note(((byte)note)));

        if (origin != null && emitEffects)
            p.playEffect(origin, Effect.CLICK1, 1);
    }

    private void playNote(Instrument instrument, int note, int velocity)
    {
        List<Player> players = worldOutput != null ? worldOutput.getPlayers() :  playersOutput;

        for (Player p: players) {
            playNote(p, instrument, note, velocity);
        }
    }
}
