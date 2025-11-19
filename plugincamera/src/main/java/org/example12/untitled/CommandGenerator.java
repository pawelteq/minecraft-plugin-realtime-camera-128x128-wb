package org.example12.untitled;
import java.util.ArrayList;
import java.util.List;

public class CommandGenerator {

    private final int startX;
    private final int startY;
    private final int startZ;
    private final String blockName;

    // Constructor setting the canvas start point and the block material
    public CommandGenerator(int startX, int startY, int startZ, String blockName) {
        this.startX = startX;
        this.startY = startY;
        this.startZ = startZ;
        this.blockName = blockName;
    }

    public List<String> generateGreedyCommands(boolean[][] matrix) {
        List<String> commands = new ArrayList<>();
        int rows = matrix.length;       // Image height (Z axis in MC)
        int cols = matrix[0].length;    // Image width (X axis in MC)

        // Helper array to track which pixels were already covered by a rectangle
        boolean[][] visited = new boolean[rows][cols];

        for (int z = 0; z < rows; z++) {
            for (int x = 0; x < cols; x++) {
                // If a block should be placed here (true) and it hasn't been visited yet
                if (matrix[z][x] && !visited[z][x]) {

                    // 1. Find the rectangle width (move right along X axis)
                    int width = 0;
                    while (x + width < cols && matrix[z][x + width] && !visited[z][x + width]) {
                        width++;
                    }

                    // 2. Find the rectangle depth (move down along Z axis)
                    // Check if subsequent rows below have the same width of filled blocks
                    int depth = 1;
                    while (z + depth < rows) {
                        boolean rowMatch = true;
                        for (int k = 0; k < width; k++) {
                            // Jeśli napotkamy dziurę lub odwiedzony blok, przerywamy rozszerzanie w dół
                            if (!matrix[z + depth][x + k] || visited[z + depth][x + k]) {
                                rowMatch = false;
                                break;
                            }
                        }
                        if (!rowMatch) break;
                        depth++;
                    }

                    // 3. Mark the found rectangle as visited
                    for (int dz = 0; dz < depth; dz++) {
                        for (int dx = 0; dx < width; dx++) {
                            visited[z + dz][x + dx] = true;
                        }
                    }

                    // 4. Generate the /fill command
                    // Calculate coordinates in the Minecraft world
                    int x1 = startX + x;
                    int z1 = startZ + z;

                    // Subtract 1 because fill is inclusive (e.g. from 0 to 0 is 1 block)
                    int x2 = startX + x + width - 1;
                    int z2 = startZ + z + depth - 1;

                        // Command format: /fill x1 y1 z1 x2 y2 z2 block
                        // Y is constant (e.g. 128) because this is a flat image
                    String cmd = String.format("fill %d %d %d %d %d %d %s",
                            x1, startY, z1, x2, startY, z2, blockName);

                    commands.add(cmd);
                }
            }
        }
        return commands;
    }
}