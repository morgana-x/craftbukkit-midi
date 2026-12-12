package org.morgana.cbmidi.midibox;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.morgana.cbmidi.MidiPlugin;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Vector;
import java.util.logging.Level;

public class MidiBoxUploadManager {
    static Vector<MidiBoxUpload> uploads = new Vector<MidiBoxUpload>();

    public static void DownloadFile(String url, Player p)
    {
        if (!url.startsWith("https://") && !url.startsWith("http://"))
            url = "http://" + url;

        try {
            DownloadFile(URI.create(url).toURL(), p);
        } catch (MalformedURLException e) {
            p.sendMessage(ChatColor.RED + "Invalid link");
        }
    }

    public static void DeleteFile(int index, Player p)
    {
        if (index < 0)
        {
            p.sendMessage(ChatColor.RED + "Index must be >= 0!");
            return;
        }

        Object[] files = new Object[0];

        try {
            files = Files.list(MidiPlugin.Instance.getMidiUploadFolder(p)).toArray();
        } catch (IOException ignored) {
        }

        if (files.length == 0)
        {
            p.sendMessage(ChatColor.RED + "You don't have any uploads");
            return;
        }

        if (index >= files.length)
        {
            p.sendMessage(ChatColor.RED + "Index too high! " + index + " > " + files.length);
            return;
        }

        DeleteFile( ((Path)files[index]).getFileName().toString(), p);
    }

    public static void DeleteFile(String fileName, Player p)
    {
        fileName = fileName.replace("/", "").replace("\\", "");

        Path filePath = MidiPlugin.Instance.getMidiUploadFolder(p).resolve(fileName);
        if (!Files.exists(filePath))
        {
            p.sendMessage(ChatColor.RED + "No such file " + fileName + " in your uploads folder!");
            return;
        }

        try {
            Files.delete(filePath);
            p.sendMessage(ChatColor.RED + "Deleted " + fileName);
        }
        catch (IOException e)
        {
            p.sendMessage(ChatColor.RED + "Failed to delete " + fileName + " IO ERROR");
            MidiPlugin.log(Level.SEVERE, e.toString());
        }
    }

    static void DownloadFile(URL url, Player p) {
        if (!p.hasPermission("MidiUpload"))
        {
            p.sendMessage(ChatColor.RED + "Lack permission to upload files!");
            return;
        }

        if (!isWhitelistedDomain(url))
        {
            p.sendMessage(url.getHost() + " is not a whitelisted domain!");
            return;
        }

        for (MidiBoxUpload upload : uploads) {
            if (upload.player == p) {
                p.sendMessage(ChatColor.RED + "Already have an active upload");
                return;
            }
        }

        Path uploadFolder = MidiPlugin.Instance.getMidiUploadFolder(p);

        if (!Files.isDirectory(uploadFolder))
        {
            try {
                Files.createDirectory(uploadFolder);
            } catch (IOException e) {
                p.sendMessage(ChatColor.RED + "Error creating upload folder");
                MidiPlugin.log(Level.SEVERE, e.toString());
                return;
            }
        }

        try {
            long numFiles = Files.list(uploadFolder).count();
            long maxFiles = MidiPlugin.getConfig().getLong("settings.midibox.upload.max_files.value");
            if (numFiles >= maxFiles)
            {
                p.sendMessage(ChatColor.RED + "Max limit of uploaded files reached " + numFiles + " >= " + maxFiles );
                return;
            }
        }
        catch (IOException e)
        {
            return;
        }

        Path outFile = validateFile(url, p);
        if (outFile == null) {
            return;
        }

        try {
            p.sendMessage(ChatColor.GREEN + "Uploading file...");

            MidiBoxUpload upload = new MidiBoxUpload(url, outFile, p);
            uploads.add(upload);
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        upload.Init();
                    } catch (IOException e) {
                        p.sendMessage(ChatColor.RED + "Error while initialising upload");
                        MidiPlugin.log(Level.SEVERE, e.toString());
                    }
                }
            }).start();
        }
        catch (Exception e)
        {
            MidiPlugin.log(Level.SEVERE, e.toString());
            p.sendMessage( ChatColor.RED + "Error initialising upload");
        }
    }

    static boolean isWhitelistedDomain(URL url)
    {
        String[] whitelist = MidiPlugin.getConfig().getConfigString("settings.midibox.upload.whitelisted_domains.value").split(" ");

        if (whitelist.length == 0)
            return true;

        String host = url.getHost();
        String hostStripped = host;

        if (hostStripped.startsWith("www.") && hostStripped.length() > 4)
            hostStripped = hostStripped.substring(4);

        for (String domain: whitelist) {
            if (domain.equals(host) || domain.equals(hostStripped))
                return true;
        }

        return false;
    }

    static Path validateFile(URL url, Player player)
    {
        if (url == null)
        {
            player.sendMessage(ChatColor.RED + "NULL URL");
            return null;
        }

        String urlPath = url.toString();

        if (!urlPath.contains("/")) {
            player.sendMessage(ChatColor.RED + "Invalid link");
            return null;
        }

        String fileName = urlPath.substring(urlPath.lastIndexOf('/')).replace("\\", "").replace("/", "");

        if (fileName.isEmpty() || !fileName.toLowerCase().endsWith(".mid"))
        {
            player.sendMessage(ChatColor.RED + "Invalid midi file name " + fileName);
            return null;
        }

        if (fileName.length() > 128)
        {
            player.sendMessage(ChatColor.RED + "File name too large > 128 chars");
            return null;
        }

        Path uploadFolder = MidiPlugin.Instance.getMidiUploadFolder(player);

        Path destination = uploadFolder.resolve(fileName);

        if (Files.exists(destination))
        {
            player.sendMessage(ChatColor.RED + "That file already exists!");
            return null;
        }

        return destination;
    }

    public void tick()
    {
        Vector<MidiBoxUpload> list;
        Vector<MidiBoxUpload> expired = new Vector<MidiBoxUpload>();

        list = (Vector<MidiBoxUpload>) uploads.clone();

        for (MidiBoxUpload up: list) {
            if (up.Disposed())
                expired.add(up);
            else
                up.tick();
        }

        for (MidiBoxUpload up : expired)
            uploads.remove(up);
    }
}
