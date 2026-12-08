package org.morgana.cbmidi.midibox;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.morgana.cbmidi.midi.MidiPlayer;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Vector;

public class MidiBoxPlayer {
    public static HashMap<Location, MidiBoxPlayer> MidiPlayerCache = new HashMap<Location, MidiBoxPlayer>();
    public static HashMap<Location, MidiBoxPlayer> MidiPlayerSignCache = new HashMap<Location, MidiBoxPlayer>();

    static Instant nextTick = Instant.now();

    public static void Tick()
    {
        if (Instant.now().isBefore(nextTick))
            return;

        nextTick = Instant.now().plusSeconds(60);

        Vector<MidiBoxPlayer> expired = new  Vector<MidiBoxPlayer>();
        for (MidiBoxPlayer p: MidiPlayerCache.values()) {
            if (p.hasExpired())
                expired.add(p);
        }

        for(MidiBoxPlayer p: expired)
        {
            MidiPlayerCache.remove(p.speaker.getLocation());
            MidiPlayerSignCache.remove(p.screen.getLocation());
        }
    }

    public MidiBoxPlayer(Block speaker, Block screen)
    {
        this.speaker = speaker;
        this.screen = screen;

        MidiPlayerCache.put(speaker.getLocation(), this);
        MidiPlayerSignCache.put(screen.getLocation(), this);
    }

    boolean hasExpired()
    {
        return Duration.between(Instant.now(), lastUsed).getSeconds() > 600;
    }

    private Instant lastUsed = Instant.now();

    private int selectedMidi;

    private String currentSong = "";

    public MidiPlayer currentPlayer;

    public boolean isPlaying()
    {
        return currentPlayer != null && currentPlayer.isPlaying();
    }

    public Block speaker;
    public Block screen;

    public void renderSign()
    {

        if (isPlaying())
        {
            String title = currentSong;
            if (currentSong.length() > 12)
                currentSong.substring(0, 12);

            ((Sign)screen).setLine(0, "> " + currentSong + " <");
            return;
        }


    }
}
