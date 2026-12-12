package org.morgana.cbmidi.midibox;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.morgana.cbmidi.MidiPlugin;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;

public class MidiBoxUpload {

    BufferedInputStream downloadStream;
    FileOutputStream fileStream;
    final byte[] buffer = new byte[1024];
    Player player;

    Path outFile;

    long fileSize = 0;

    public boolean disposed = false;

    long start;

    HttpURLConnection conn;

    URL url;

    long maxBytes = MidiPlugin.getConfig().getLong("settings.midibox.upload.max_file_size.value");

    void initConnection(URL url) throws IOException {
        this.url = url;

        conn = (HttpURLConnection)url.openConnection();

        conn.setInstanceFollowRedirects(true);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(15000);

        conn.connect();

        int response = conn.getResponseCode();

        if (response >= HttpURLConnection.HTTP_MOVED_PERM  && response <= HttpURLConnection.HTTP_SEE_OTHER) {
            String redirect = conn.getHeaderField("Location");

            conn.disconnect();

            initConnection(URI.create(redirect).toURL());
        }
    }

    public MidiBoxUpload(URL url, Path outFile, Player p) throws IOException {

        player = p;
        this.url = url;
        this.outFile = outFile;
    }

    public void Init() throws IOException {

        try {
            initConnection(url);

            downloadStream = new BufferedInputStream(conn.getInputStream());
            fileStream = new FileOutputStream(outFile.toFile());

            start = System.currentTimeMillis();
            initialised = true;
        }
        catch (IOException e)
        {
            Dispose(false);
            throw e;
        }
    }


    boolean initialised = false;

    public void Dispose(boolean deleteFile)
    {
        initialised = true;
        disposed = true;
        try {
            if (downloadStream != null) {
                downloadStream.close();
                downloadStream = null;
            }
            if (fileStream != null) {
                fileStream.close();
                fileStream = null;
            }

            if (conn != null) {
                conn.disconnect();
                conn = null;
            }

            if (deleteFile && outFile != null && Files.exists(outFile))
                Files.delete(outFile);

        } catch (IOException e) {
            MidiPlugin.log(Level.SEVERE, e.toString());
        }
    }

    public boolean Disposed()
    {
        if (!initialised)
            return false;

        return disposed || conn == null || fileStream == null || downloadStream == null || player == null || !player.isOnline();
    }

    public void tick()
    {
        if (!initialised)
            return;

        if (Disposed())
            return;

        // https://stackoverflow.com/questions/921262/how-can-i-download-and-save-a-file-from-the-internet-using-java
        try {

            int count = downloadStream.read(buffer, 0, buffer.length);
            if (count == -1) {
                Dispose(false);
                player.sendMessage(ChatColor.GREEN + "Upload finished!");
                return;
            }

            fileSize += count;

            if (fileSize > maxBytes)
            {
                Dispose(true);
                player.sendMessage(ChatColor.RED + "File too large! > " + (maxBytes / 1000) + " kilobytes");
                return;
            }

            fileStream.write(buffer, 0, count);

        } catch (IOException e) {
            Dispose(true);
            MidiPlugin.log(Level.SEVERE, e.toString());
            player.sendMessage(ChatColor.RED + "An error occurred while uploading!");
        }
    }
}
