package org.morgana.cbmidi.midibox;

import net.minecraft.server.Packet;
import net.minecraft.server.Packet130UpdateSign;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Sign;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.morgana.cbmidi.MidiPlugin;
import org.morgana.cbmidi.midi.MidiPlayer;


import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Vector;
import java.util.logging.Level;

public class MidiBox {

    public static final String MidiBoxIdentifier = ChatColor.AQUA + "MidiBox";

    public Block block;
    public MidiPlayer currentPlayer;

    public Location cachedSignLocation;

    public String currentSongTitle = "";

    public Path currentPath;

    Vector<MidiBoxButton> buttons = new Vector<MidiBoxButton>();

    public boolean Playing() {
        return currentPlayer != null && (currentPlayer.isPlaying() || currentPlayer.justPaused());
    }

    public MidiBox(Block b)
    {
        block = b;

        Block s = getSign();

        cachedSignLocation = s.getLocation();

        currentPath = MidiPlugin.Instance.getMidiFolder();

        updateScreen();

        buttons.clear();

        buttons.add(new MidiBoxButton(){

            @Override
            public String GetIcon()
            {
                return currentPlayer.isPlaying() ? ">" : "=";
            }

            @Override
            public void Callback(Player p)
            {
                if (currentPlayer.isPlaying())
                {
                    currentPlayer.disposeOnStopped = false;
                    currentPlayer.Pause();
                }
                else {
                    currentPlayer.disposeOnStopped = true;
                    currentPlayer.Play();
                }
            }
        });

        buttons.add(new MidiBoxButton(){
            @Override
            public String GetIcon()
            {
                return currentPlayer.isLooped() ? "o" : "-";
            }

            @Override
            public void Callback(Player p)
            {
                currentPlayer.setLooped(!currentPlayer.isLooped());
            }
        });

        buttons.add(new MidiBoxButton(("x")){
            @Override
            public void Callback(Player p)
            {
                currentPlayer.disposeOnStopped = true;
                currentPlayer.Stop();
            }
        });
    }

    int cursorPos = 0;
    int subCursorPos = 0;

    void validatePath()
    {
        if (currentPath.equals(MidiPlugin.Instance.getMidiFolder()))
            return;

        while (!currentPath.equals(MidiPlugin.Instance.getMidiFolder()) &&
                !Files.isDirectory(currentPath))
            currentPath = currentPath.getParent();
    }

    List<String> getSongs()
    {
        validatePath();
        return MidiPlugin.getSongs(currentPath, true);
    }

    String getSelectedMidiSong()
    {
        List<String> midiFiles = getSongs();
        if (midiFiles.isEmpty())
            return null;

        return midiFiles.get( cursorPos + subCursorPos);
    }

    int scrollTicks = 0;

    int playerCursorPos = 0;

    String getScrolled(String text, int offset, int maxSize)
    {
        if (text.length() <= maxSize)
            return text;

        String repeatText = text;

        boolean dir = text.endsWith("/");
        if (dir)
            repeatText = repeatText.substring(0, repeatText.length()-1);

        repeatText = repeatText + " ";

        String result = "";

        for (int i = 0; i < maxSize; i++)
            result = result + repeatText.charAt((i + scrollTicks + offset) % repeatText.length());

        if (dir)
            result = result.substring(0, result.length()-1) + "/";

        return result;
    }

    String[] genScreen()
    {
        String[] result = new String[4];

        result[0] = MidiBoxIdentifier;

        if (!Playing())
        {
            List<String> midiFiles = getSongs();

            validateCursor();

            for (int i = 0; i < 2 && i + cursorPos < midiFiles.size(); i++) {
                String f = midiFiles.get(i + cursorPos);

                result[1 + i] = (i == subCursorPos ?
                        MidiPlugin.getConfig().getConfigString("settings.midibox.theme.song_menu.colour_selected.value")+ "> " :
                        MidiPlugin.getConfig().getConfigString("settings.midibox.theme.song_menu.colour_unselected.value") + "  ") + getScrolled(f, i, 11);
            }

            if (midiFiles.isEmpty())
                result[1] = MidiPlugin.getConfig().getConfigString("settings.midibox.theme.song_menu.colour_empty.value") + MidiPlugin.getConfig().getConfigString("settings.midibox.translation.empty_folder.value");

            result[3] = MidiPlugin.getConfig().getConfigString("settings.midibox.theme.song_menu.colour_index.value") + (cursorPos + subCursorPos + (midiFiles.isEmpty() ? 0 : 1) ) + MidiPlugin.getConfig().getConfigString("settings.midibox.theme.song_menu.colour_divider.value") + "/" + MidiPlugin.getConfig().getConfigString("settings.midibox.theme.song_menu.colour_index.value") + midiFiles.size();

            return result;

        }

        result[1] = MidiPlugin.getConfig().getConfigString("settings.midibox.theme.playing_menu.colour_status.value") +  MidiPlugin.getConfig().getConfigString("settings.midibox.translation.now_playing.value");


        result[2] = MidiPlugin.getConfig().getConfigString("settings.midibox.theme.playing_menu.colour_playing.value") + getScrolled(currentSongTitle, 0, 12);

        if (playerCursorPos >= buttons.size())
            playerCursorPos = 0;

        result[3] = "";

        for (int i = 0; i < buttons.size(); i++) {
            String icon = buttons.get(i).GetIcon();

            if (playerCursorPos == i)
                icon = MidiPlugin.getConfig().getConfigString("settings.midibox.theme.playing_menu.colour_selected.value") + "[" + icon +"]";
            else
                icon = MidiPlugin.getConfig().getConfigString("settings.midibox.theme.playing_menu.colour_unselected.value") + icon;

            result[3] = result[3] + icon + " ";
        }

        return result;
    }

    public boolean expired = false;

    boolean anyoneInRange(int range)
    {
        if (block == null || block.isEmpty())
            return false;

        Location l = block.getLocation();

        for (Player p: block.getLocation().getWorld().getPlayers()) {
            if (l.distance(p.getLocation()) < range)
                return true;
        }

        return false;
    }

    boolean hasExpired()
    {
        return expired || ( System.currentTimeMillis() - lastUsed > MidiPlugin.Instance.config.getInt("settings.midibox.inactive_time.value") &&
                        (currentPlayer == null || !currentPlayer.isPlaying() || (currentPlayer.isPlaying() && !anyoneInRange(50))));
    }

    private long lastUsed = System.currentTimeMillis();

    public void updateScreen()
    {
        if (expired)
            return;

        if (block == null || block.getType() != Material.NOTE_BLOCK) {
            expired = true;
            return;
        }

        Block sign = getSign();
        if (sign == null || !(sign.getState() instanceof Sign)) {
            expired = true;
            return;
        }

        Location l = sign.getLocation();

        if (!anyoneInRange(10))
            return;

        String[] screen = genScreen();
        for (int i = 0; i < 4; i++)
            screen[i] = screen[i] != null ?  screen[i].substring(0, Math.min(screen[i].length(), 15)) : "";

        scrollTicks++;

        if (scrollTicks > 128)
            scrollTicks = 0;

        Packet signPacket = new Packet130UpdateSign(l.getBlockX(), l.getBlockY(), l.getBlockZ(), screen);

        for (Player p: l.getWorld().getPlayers()) {
            if (p.getLocation().distance(l) < 10)
                ((CraftPlayer)p).getHandle().netServerHandler.sendPacket(signPacket);
        }
    }

    public void RightClick(Player p)
    {
        long now = System.currentTimeMillis();

        if (now - lastUsed < 10)
            return;

        lastUsed = now;

        if (Playing()) {
            playerCursorPos = playerCursorPos + 1;
            if (playerCursorPos >= buttons.size())
                playerCursorPos = 0;

            updateScreen();
        }
        else
        {
            scrollTicks = 0;
            incrementCursor();
            updateScreen();
        }
    }

    public void LeftClick(Player p)
    {
        long now = System.currentTimeMillis();

        if (now - lastUsed < 10)
            return;

        lastUsed = now;

        if (Playing())
        {
            buttons.get(playerCursorPos).Callback(p);
            updateScreen();
            return;
        }

        List<String> songs = getSongs();
        if (songs.isEmpty())
        {
            resetCursorPos();
            return;
        }

        currentSongTitle = getSelectedMidiSong();

        if (currentSongTitle == null)
            return;

        Path path = currentPath.resolve(currentSongTitle);

        if (Files.isDirectory(path)) {
            if (currentSongTitle.equals("../") && !currentPath.equals(MidiPlugin.Instance.getMidiFolder())) {
                currentPath = currentPath.getParent();
            }
            else
                currentPath = path;

            resetCursorPos();
            scrollTicks = 0;
            updateScreen();
            return;
        }

        if (!Files.exists(path) && !Files.exists(Paths.get( path.toString() + ".mid")))
            return;

        try {
            if (currentPlayer != null) {
                currentPlayer.Stop();
                currentPlayer.dispose = true;
            }

            currentPlayer = MidiPlugin.Instance.midiManager.createPlayer(block.getLocation(), path);
            currentPlayer.disposeOnStopped = true;
            currentPlayer.Start();

            playerCursorPos = 0;
            scrollTicks = 0;
            updateScreen();

        } catch (Exception e) {
            MidiPlugin.log(Level.SEVERE, "ERROR LOADING SONG " + e.toString());
        }
    }


    public static boolean isMidiBox(Block block)
    {
        if (block == null)
            return false;

        if ((block.getState() instanceof Sign))
            return isMidiBox(getNoteBlockFromSign(block));

        if (block.getType() != Material.NOTE_BLOCK)
            return false;

        Block s = getSign(block);

        if (s == null)
            return false;

        if (!(s.getState() instanceof Sign))
            return false;

        Sign signState = (Sign)s.getState();

        return signState.getLine(0).trim().equals(MidiBoxIdentifier);
    }

    public static boolean isSign(Block b)
    {
        return  (b.getState() instanceof Sign);
    }

    public static Block getNoteBlockFromSign(Block block)
    {
        if (!isSign(block))
            return null;

        for (int i = 0; i < 4; i++)
        {
            Block b = block.getRelative(BlockFace.values()[i]);
            if (b.getType() == Material.NOTE_BLOCK)
                return b;
        }

        return null;
    }

    public static Block getSign(Block block)
    {
        for (int i = 0; i < 4; i++)
        {
            Block b = block.getRelative(BlockFace.values()[i]);
            if (!isSign(b))
                continue;

            Sign state = (Sign)(b.getState());

            org.bukkit.material.Sign signData = (org.bukkit.material.Sign)state.getData();

            if (!signData.isWallSign())
                continue;

            if (signData.getAttachedFace() == null)
                continue;

            if (b.getRelative(signData.getAttachedFace()) == block)
                return b;
        }

        return null;
    }

    public Block getSign()
    {
        if (block == null || block.isEmpty() || block.getType() != Material.NOTE_BLOCK) {
            return null;
        }

        Block cachedBlock = cachedSignLocation != null ? cachedSignLocation.getBlock() : null;
        if (cachedBlock != null && isSign(cachedBlock))
            return cachedBlock;

        return getSign(block);
    }


    void incrementCursor()
    {
        subCursorPos++;
        if (subCursorPos > 1)
        {
            subCursorPos = 0;
            cursorPos += 2;
        }

        validateCursor();
    }

    void validateCursor()
    {
        if (subCursorPos > 1)
            subCursorPos = 0;

        List<String> songs = getSongs();
        if (cursorPos + subCursorPos >= songs.size())
        {
            cursorPos = 0;
            subCursorPos = 0;
        }
    }

    void resetCursorPos()
    {
        cursorPos = 0;
        subCursorPos = 0;
        validateCursor();
    }

    public void setInactiveText()
    {
        Block signBlock = getSign();
        if (!isSign(signBlock))
            return;

        Sign state = (Sign) (signBlock.getState());

        state.setLine(0, MidiBox.MidiBoxIdentifier);
        state.setLine(2, MidiPlugin.Instance.config.getConfigString("settings.midibox.translation.click_start.value"));

        state.update();
    }


    public static MidiBox SetupMidiBox(Block noteBlock, BlockFace signFace)
    {
        if (signFace.ordinal() > 3)
            return null;

        if (noteBlock.getType() != Material.NOTE_BLOCK)
            return null;

        try {
            Block signBlock = noteBlock.getRelative(signFace);
            signBlock.setType(Material.WALL_SIGN);

            Sign state = (Sign)(signBlock.getState());

            org.bukkit.material.Sign data = (org.bukkit.material.Sign) state.getData();
            data.setFacingDirection(signFace);

            state.setData(data);

            state.update();

            MidiBox box = new MidiBox(noteBlock);
            box.setInactiveText();
            box.updateScreen();
            return box;
        }
        catch (Exception e)
        {
            MidiPlugin.log(Level.SEVERE, "Error setting up new midibox " + e.toString());
            return null;
        }
    }

    public void Dispose()
    {
        if (currentPlayer != null) {
            currentPlayer.Stop();
            currentPlayer.dispose = true;
        }
        expired = true;
    }

}
