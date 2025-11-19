package org.example12.untitled;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

public class ImageProcessor {

    // Class field storing the URL
    private String targetUrl;

    // CONSTRUCTOR: Accepts the link as an argument when creating the object
    public ImageProcessor(String targetUrl) {
        this.targetUrl = targetUrl;
    }
    public boolean[][] getBitmap() throws IOException {
        URL url = new URL(targetUrl);
        BufferedImage originalImage = ImageIO.read(url);

        if (originalImage == null) {
            throw new IOException("Failed to decode image.");
        }

        int size = 128;
        // Scaling
        BufferedImage resizedImage = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resizedImage.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(originalImage, 0, 0, size, size, null);
        g2d.dispose();

        boolean[][] matrix = new boolean[size][size];
        int threshold = 128;

        // Convert to boolean matrix (Y = rows, X = columns)
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                Color color = new Color(resizedImage.getRGB(x, y));
                // Formula for brightness
                int brightness = (int) (0.299 * color.getRed() + 0.587 * color.getGreen() + 0.114 * color.getBlue());

                // If dark -> true (black wool), if bright -> false (white wool)
                if (brightness < threshold) {
                    matrix[y][x] = true;
                } else {
                    matrix[y][x] = false;
                }
            }
        }
        return matrix;
    }

    // Method that runs processing for the URL provided to the constructor
    public void process() {
        String outputFileName = "processed_image.png";

        try {
            // Use 'this.targetUrl' provided in the constructor
                if (isUrlImage(this.targetUrl)) {
                System.out.println("URL points to an image. Processing: " + this.targetUrl);
                processAndSaveImage(this.targetUrl, outputFileName);
                System.out.println("Done! Saved as: " + outputFileName);
            } else {
                System.out.println("The provided URL is not an image or is inaccessible.");
            }
        } catch (Exception e) {
            System.err.println("An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Standard main method for testing
    public static void main(String[] args) {
        // Option 1: Get URL from console arguments (if provided)
        String urlToProcess;

        if (args.length > 0) {
            urlToProcess = args[0];
        } else {
            // Option 2: Default test URL if no argument provided
            urlToProcess = "https://i.guim.co.uk/img/media/327aa3f0c3b8e40ab03b4ae80319064e401c6fbc/377_133_3542_2834/master/3542.jpg?width=1900&dpr=1&s=none&crop=none";
        }

        // Create the object using the CONSTRUCTOR
        ImageProcessor processor = new ImageProcessor(urlToProcess);

        // Run the processing logic
        processor.process();
    }

    // --- Metody pomocnicze (Private) ---

    private boolean isUrlImage(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("HEAD");
        connection.setRequestProperty("User-Agent", "Mozilla/5.0");

        String contentType = connection.getContentType();
        connection.disconnect();

        return contentType != null && contentType.startsWith("image/");
    }

    private void processAndSaveImage(String urlString, String outputFile) throws IOException {
        URL url = new URL(urlString);
        BufferedImage originalImage = ImageIO.read(url);

        if (originalImage == null) {
            throw new IOException("Failed to decode image from data.");
        }

        // 1. Resize to 128x128
        int targetWidth = 128;
        int targetHeight = 128;
        BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resizedImage.createGraphics();

        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(originalImage, 0, 0, targetWidth, targetHeight, null);
        g2d.dispose();

        // 2. Binarization (1-bit color: Black/White)
        BufferedImage binaryImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_BYTE_BINARY);
        int threshold = 128;

        for (int y = 0; y < targetHeight; y++) {
            for (int x = 0; x < targetWidth; x++) {
                Color color = new Color(resizedImage.getRGB(x, y));

                // Calculate brightness
                int brightness = (int) (0.299 * color.getRed() + 0.587 * color.getGreen() + 0.114 * color.getBlue());

                if (brightness < threshold) {
                    binaryImage.setRGB(x, y, Color.BLACK.getRGB());
                } else {
                    binaryImage.setRGB(x, y, Color.WHITE.getRGB());
                }
            }
        }

        ImageIO.write(binaryImage, "png", new File(outputFile));
    }
}