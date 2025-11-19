package org.example12.untitled;

import org.bukkit.plugin.java.JavaPlugin;

public final class Plugin extends JavaPlugin {

    private VideoServer videoServer;

    @Override
    public void onEnable() {
        // Start the video server in the background
        videoServer = new VideoServer(this);
        videoServer.start();

        getServer().getPluginManager().registerEvents(new ChatListener(this), this);
        getLogger().info("Plugin enabled! Port 9999 ready for video.");
    }

    @Override
    public void onDisable() {
        if (videoServer != null) {
            videoServer.stopServer();
        }
    }
}