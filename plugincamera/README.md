# Minecraft Image/Video Bridge Plugin

This repository contains a simple Bukkit/Spigot Minecraft plugin and a Python helper script to stream images or webcam frames into Minecraft by converting them to block-fill commands.

Files
- `Plugin.java` - Main plugin bootstrap. Starts the `VideoServer` and registers the chat listener.
- `VideoServer.java` - TCP server that listens on port `9999`, receives frames (128x128 bytes), converts them into a boolean matrix and generates `/fill` commands using a greedy algorithm.
- `ChatListener.java` - Listens for player commands (e.g. `/zdjecie <url>` or `/kamera`) and triggers image processing or notifications.
- `CommandGenerator.java` - Greedy algorithm to convert boolean matrices into efficient `/fill` commands.
- `ImageProcessor.java` - Utilities to fetch and convert images into a 128x128 black/white bitmap.
- `main.py` - Python script that captures webcam frames (using OpenCV) and streams them to the plugin via TCP.
- `Obraz.java` - Small helper class to model an image URL (minimal currently).

Notes
- All comments and user-facing messages have been translated to English.
- Command names in chat (like `/zdjecie` and `/kamera`) were left unchanged to preserve functionality.

Quick usage
1. Build the plugin and place the resulting JAR into your server's `plugins` folder.
2. Start the Minecraft server.
3. Run the Python script on the same machine (or update `HOST` in `main.py`):

```powershell
python .\src\main\java\org\example12\untitled\main.py
```

4. In-game, use the chat commands handled by the plugin. For example, use `/zdjecie <url>` to fetch and render an image.

Implementation details
- Frames are expected as 16384 bytes (128x128). Each byte value `1` means place a black block, `0` means leave white.
- The `CommandGenerator` groups contiguous blocks into `/fill` commands to reduce command count.

Next steps (optional)
- I can rename in-game commands to English if you want.
- I can add a `pom.xml` or build script for easy compilation.
- I can add a requirements file for Python (`requirements.txt`) with `opencv-python`.
