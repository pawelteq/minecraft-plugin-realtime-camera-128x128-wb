import cv2
import socket
import time

# Configuration
HOST = '127.0.0.1'  # Minecraft server address (localhost)
PORT = 9999         # Port defined in Java
WIDTH = 128
HEIGHT = 128

def main():
    # 1. Connect to Minecraft
    client_socket = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    try:
        client_socket.connect((HOST, PORT))
        print(f"Connected to Minecraft server on port {PORT}")
    except ConnectionRefusedError:
        print("Could not connect. Ensure the MC server is running and the plugin is enabled.")
        return

    # 2. Start the camera
    # Use cv2.CAP_DSHOW flag on Windows
    cap = cv2.VideoCapture(0, cv2.CAP_DSHOW) # 0 is the default camera

    if not cap.isOpened():
        print("Cannot open camera")
        return

    print("Sending video... Press 'q' in the preview window to quit.")

    try:
        while True:
            ret, frame = cap.read()
            if not ret:
                break

            # 3. Image processing
            # Resize to 128x128
            resized = cv2.resize(frame, (WIDTH, HEIGHT))
            
            # Convert to grayscale (black and white)
            gray = cv2.cvtColor(resized, cv2.COLOR_BGR2GRAY)
            
            # Thresholding (Binarization) - black < 128, white >= 128
            # Returns matrix where 0 is black and 255 is white (may vary by type)
            _, binary = cv2.threshold(gray, 128, 255, cv2.THRESH_BINARY)

            # 4. Prepare data for sending
            # Convert to bytes: 1 for black (block), 0 for white (background)
            # In Minecraft: place black_wool where the image is black
            
            data = bytearray()
            for y in range(HEIGHT):
                for x in range(WIDTH):
                    pixel_val = binary[y, x]
                    if pixel_val < 128: # If dark
                        data.append(1)  # Send 1 (place block)
                    else:
                        data.append(0)  # Send 0 (no block / white background)

            # 5. Send to the plugin
            client_socket.sendall(data)
            
            # Optional local preview
            cv2.imshow('Minecraft Camera', binary)

            # Limit FPS (to avoid spamming the MC server with commands)
            time.sleep(0.1) # approx. 10 FPS

            if cv2.waitKey(1) & 0xFF == ord('q'):
                break

    except BrokenPipeError:
        print("Connection closed by the server.")
    finally:
        cap.release()
        client_socket.close()
        cv2.destroyAllWindows()

if __name__ == "__main__":
    main()