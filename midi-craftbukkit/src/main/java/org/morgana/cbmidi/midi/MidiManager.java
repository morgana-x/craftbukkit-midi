package org.morgana.cbmidi.midi;

import org.bukkit.Location;
import org.morgana.cbmidi.MidiPlugin;
import org.morgana.cbmidi.midi.MidiPlayer;
import org.morgana.cbmidi.midi.MidiReader;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.Sequence;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Vector;
import java.util.logging.Level;

public class MidiManager {

    public static List<MidiPlayer> midiPlayers = new Vector<MidiPlayer>();

    public MidiPlayer createPlayer(Location l, Sequence s)
    {
        MidiPlayer p = new MidiPlayer(new MidiReader(s), l);

        addPlayer(p);
        return p;
    }

    public MidiPlayer createPlayer(Location l, String filePath) throws InvalidMidiDataException, IOException {
        return createPlayer(l, MidiPlugin.Instance.getMidiFolder().resolve(filePath));
    }

    public MidiPlayer createPlayer(Location l, Path filePath) throws InvalidMidiDataException, IOException {
        MidiReader r = null;

        filePath = Files.exists(filePath) ? filePath : Paths.get(filePath.toString() + ".mid");

        r = new MidiReader(new File(filePath.toString()));

        MidiPlayer p = new MidiPlayer(r, l);

        addPlayer(p);
        return p;
    }

    public MidiPlayer getMidiPlayerAtLocation(Location l)
    {
        for (MidiPlayer p: midiPlayers) {
            if (p.origin == l)
                return p;
        }

        return null;
    }

    public MidiPlayer addPlayer(MidiPlayer p)
    {
        MidiPlayer old = getMidiPlayerAtLocation(p.origin);
        if (old != null)
        {
            old.Stop();
            old.dispose = true;
        }

        midiPlayers.add(p);
        return p;
    }

    public void removePlayer(MidiPlayer p)
    {
        p.Stop();
        midiPlayers.remove(p);
    }

    public void playPlayer(MidiPlayer p)
    {
        p.Play();
    }

    public void tick()
    {
        Vector<MidiPlayer> toDispose = new Vector<>();

        for (MidiPlayer p: midiPlayers) {

            if (p.dispose) {
                toDispose.add(p);
                continue;
            }

            if ((p.origin.getWorld().getBlockAt(p.origin).isEmpty()) ||
                    (!p.isPlaying() && !p.isLooped() && p.disposeOnStopped && p.started && !p.justPaused()))
            {
                p.dispose = true;
                continue;
            }

            try {
                p.Tick();
            }
            catch (Exception e)
            {
                p.dispose = true;
                MidiPlugin.Instance.logger(Level.SEVERE, "ERROR PLAYING MIDI PLAYER \n" + e.toString());
            }
        }

        for (MidiPlayer p: toDispose)
        {
            if (p.dispose)
                removePlayer(p);
        }
    }
}
