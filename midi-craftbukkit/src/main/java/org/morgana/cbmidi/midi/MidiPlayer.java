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

    public void Start() { started = true; midiReader.Start();}

    public void Play() { started = true;  midiReader.Play();}

    public void Pause() { midiReader.Play();}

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

        MidiPlugin.Instance.logger(Level.ALL, "Initialised player");
    }

    private void playNote(Player p, Instrument instrument, int note, int velocity)
    {
        if (origin.distance(p.getLocation()) > 50)
            return;

     //   p.sendMessage("Playing note " + note + " instrument " + instrument.name());

        p.playNote(origin, instrument.getType(), (byte)(note - 60 + 12));
    }

    private void playNote(Instrument instrument, int note, int velocity)
    {
        List<Player> players = playersWhitelist.isEmpty() ? origin.getWorld().getPlayers() : playersWhitelist;

        for (Player p: players) {
            playNote(p, instrument, note, velocity);
        }
    }
}
