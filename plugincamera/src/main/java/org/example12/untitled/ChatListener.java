package org.example12.untitled;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent; 
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class ChatListener implements Listener {

    private final JavaPlugin plugin;

    public ChatListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    // Use PlayerCommandPreprocessEvent
    @EventHandler
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        String message = event.getMessage(); // This gets the whole command, e.g. "/zdjecie url"

        if (message.startsWith("/zdjecie ")) {
            event.setCancelled(true); // Cancel the command to prevent the "Unknown command" message

            String url = message.replace("/zdjecie ", "");
            event.getPlayer().sendMessage(ChatColor.YELLOW + "Downloading and processing image...");

            // Rest unchanged - run asynchronously
            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                try {
                    ImageProcessor processor = new ImageProcessor(url);
                    boolean[][] matrix = processor.getBitmap();

                    CommandGenerator generator = new CommandGenerator(0, 128, 0, "black_wool");
                    List<String> blackWoolCommands = generator.generateGreedyCommands(matrix);

                    Bukkit.getScheduler().runTask(plugin, () -> {
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "fill 0 128 0 127 128 127 white_wool");

                        int count = 0;
                        for (String cmd : blackWoolCommands) {
                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
                            count++;
                        }

                        event.getPlayer().sendMessage(ChatColor.GREEN + "Done! Image generated (" + count + " fill commands).");
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                    event.getPlayer().sendMessage(ChatColor.RED + "Error: " + e.getMessage());
                }
            });
        }
        if (message.startsWith("/kamera")) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.YELLOW + "Capturing and processing camera feed...");
        }
    }
}