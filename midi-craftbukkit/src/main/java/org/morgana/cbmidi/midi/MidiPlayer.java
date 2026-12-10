package org.morgana.cbmidi.midi;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.morgana.cbmidi.MidiPlugin;

import javax.sound.midi.ShortMessage;
import java.util.List;
import java.util.Vector;
import java.util.logging.Level;

public class MidiPlayer {
    public MidiReader midiReader;

    public Location origin = null;

    public boolean dispose = false;

    public boolean started = false;

    public boolean disposeOnStopped = true;

    public List<Player> playersWhitelist = new Vector<Player>();

    public boolean isPlaying() { return midiReader.isPlaying();}

    public boolean justPaused() { return midiReader.paused;}

    public void Start() { started = true; midiReader.Start();}

    public void Play() {
        if (!started)
            Start();
        else
            midiReader.Play();
    }

    public void Pause() { midiReader.Pause();}

    public void Stop() { midiReader.Stop();}

    public boolean isLooped() { return midiReader.isLooped();}

    public void setLooped(boolean looped) { midiReader.setLooped(looped); }

    public void SetOrigin(Location l)
    {
        origin = l;
    }

    public void Tick()
    {
        midiReader.Tick();
    }

    public MidiPlayer(MidiReader r, Location origin)
    {
        midiReader = r;
        this.origin = origin;

        r.registerMidiMessageEvent(new MidiMessageListener() {
            @Override
            public void played(BukkitMidiMsg m) {
                if ( m.message instanceof ShortMessage)
                {
                    ShortMessage sm = (ShortMessage)m.message;

                    if (sm.getCommand() == ShortMessage.NOTE_ON) {
                        playNote(m.instrument, sm.getData1(), sm.getData2());
                    }
                }
            }
        });

        MidiPlugin.Instance.logger(Level.ALL, "Initialised player");
    }

    private void playNote(Player p, Instrument instrument, int note, int velocity)
    {
        if (origin.distance(p.getLocation()) < 50)
            p.playNote(origin, instrument.getType(), (byte)note);
    }

    private void playNote(Instrument instrument, int note, int velocity)
    {
        List<Player> players = playersWhitelist.isEmpty() ? origin.getWorld().getPlayers() : playersWhitelist;

        int n = (note - 60 + 12);

        while (n > 24)
            n -= 12;

        while (n < 0)
            n += 12;

        for (Player p: players) {
            playNote(p, instrument, n, velocity);
        }
    }
}
