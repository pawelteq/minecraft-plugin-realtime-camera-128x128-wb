package org.example12.untitled;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.DataInputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class VideoServer extends Thread {

    private final JavaPlugin plugin;
    private ServerSocket serverSocket;
    private boolean running = true;

    public VideoServer(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        try {
            // Open port 9999 to receive video data
            serverSocket = new ServerSocket(9999);
            plugin.getLogger().info("Video server listening on port 9999...");

            while (running) {
                // Wait for a connection from the Python script
                Socket socket = serverSocket.accept();
                DataInputStream in = new DataInputStream(socket.getInputStream());

                // Bufor na jedną klatkę (128 * 128 bajtów)
                // Buffer for a single frame (128 * 128 bytes)
                byte[] buffer = new byte[128 * 128];

                while (running && socket.isConnected()) {
                    try {
                        // Read exactly 16384 bytes (one frame)
                        in.readFully(buffer);

                        // Convert bytes to your boolean[][] matrix
                        boolean[][] matrix = new boolean[128][128];
                        for (int i = 0; i < buffer.length; i++) {
                            int y = i / 128;
                            int x = i % 128;
                            // 1 = black, 0 = white
                            matrix[y][x] = buffer[i] == 1;
                        }

                        // Generate commands (Greedy algorithm)
                        CommandGenerator generator = new CommandGenerator(0, 128, 0, "black_wool");
                        List<String> commands = generator.generateGreedyCommands(matrix);

                        // Execute on the server main thread (synchronization)
                        Bukkit.getScheduler().runTask(plugin, () -> {
                            // 1. Clear the canvas (may flicker, but necessary for Greedy approach)
                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "fill 0 128 0 127 128 127 white_wool");

                            // 2. Draw new blocks
                            for (String cmd : commands) {
                                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
                            }
                        });

                        // Optional: small delay to avoid overloading the server (e.g. 10 FPS)
                        Thread.sleep(100);

                    } catch (Exception e) {
                        // If the connection is broken (e.g., the script stops), wait for a new one
                        break;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stopServer() {
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}