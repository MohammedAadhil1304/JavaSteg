import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class SteganographyApp {

    public static BufferedImage embedText(BufferedImage image, String message) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        // Add null terminator to message
        message += "\0";

        int messageIndex = 0;
        int bitIndex = 0;

        outer:
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                Color color = new Color(rgb);

                int red = color.getRed();
                int green = color.getGreen();
                int blue = color.getBlue();

                // Embed one bit of the message
                if (messageIndex < message.length()) {
                    char charToEmbed = message.charAt(messageIndex);
                    int bitToEmbed = (charToEmbed >> (7 - bitIndex)) & 1;
                    blue = (blue & 0xFE) | bitToEmbed; // Set LSB of blue

                    bitIndex++;
                    if (bitIndex == 8) { // Move to next character
                        bitIndex = 0;
                        messageIndex++;
                    }
                }

                Color newColor = new Color(red, green, blue);
                result.setRGB(x, y, newColor.getRGB());

                if (messageIndex >= message.length()) {
                    // Copy remaining pixels without modification
                    for (int yy = y; yy < height; yy++) {
                        for (int xx = (yy == y ? x + 1 : 0); xx < width; xx++) {
                            result.setRGB(xx, yy, image.getRGB(xx, yy));
                        }
                    }
                    break outer;
                }
            }
        }
        return result;
    }

    public static String extractText(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();

        StringBuilder message = new StringBuilder();
        char currentChar = 0;
        int bitIndex = 0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                Color color = new Color(rgb);

                int blue = color.getBlue();
                int bit = blue & 1; // Extract LSB

                currentChar = (char) ((currentChar << 1) | bit);
                bitIndex++;

                if (bitIndex == 8) { // One character complete
                    if (currentChar == '\0') { // Null terminator found
                        return message.toString();
                    }
                    message.append(currentChar);
                    currentChar = 0;
                    bitIndex = 0;
                }
            }
        }
        return message.toString();
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Image Steganography");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 700);
        frame.setLayout(new BorderLayout());

        // Set background and font for frame
        frame.getContentPane().setBackground(new Color(30, 30, 30));

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(50, 50, 50));
        headerPanel.setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("Image Steganography", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Monospaced", Font.BOLD, 32));
        titleLabel.setForeground(new Color(0, 204, 204));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        headerPanel.add(titleLabel, BorderLayout.CENTER);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(40, 40, 40));
        mainPanel.setLayout(new GridLayout(1, 2, 30, 30));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JButton encodeButton = new JButton("🔒 Encode Message");
        encodeButton.setFont(new Font("Arial", Font.BOLD, 18));
        encodeButton.setBackground(new Color(0, 102, 204));
        encodeButton.setForeground(Color.WHITE);
        encodeButton.setFocusPainted(false);

        JButton decodeButton = new JButton("🔓 Decode Message");
        decodeButton.setFont(new Font("Arial", Font.BOLD, 18));
        decodeButton.setBackground(new Color(34, 139, 34));
        decodeButton.setForeground(Color.WHITE);
        decodeButton.setFocusPainted(false);

        JLabel statusLabel = new JLabel("Welcome to the Steganography App", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        statusLabel.setForeground(new Color(220, 220, 220));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        encodeButton.addActionListener(e -> {
            try {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Select an image to encode");
                int result = fileChooser.showOpenDialog(frame);

                if (result == JFileChooser.APPROVE_OPTION) {
                    File inputFile = fileChooser.getSelectedFile();
                    BufferedImage image = ImageIO.read(inputFile);

                    String message = JOptionPane.showInputDialog("Enter the message to encode:");
                    BufferedImage stegoImage = embedText(image, message);

                    fileChooser.setDialogTitle("Save the encoded image");
                    result = fileChooser.showSaveDialog(frame);

                    if (result == JFileChooser.APPROVE_OPTION) {
                        File outputFile = fileChooser.getSelectedFile();
                        ImageIO.write(stegoImage, "png", outputFile);
                        statusLabel.setText("Message encoded and saved successfully at: " + outputFile.getAbsolutePath());
                    }
                }
            } catch (IOException ex) {
                ex.printStackTrace();
                statusLabel.setText("An error occurred: " + ex.getMessage());
            }
        });

        decodeButton.addActionListener(e -> {
            try {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Select an encoded image to decode");
                int result = fileChooser.showOpenDialog(frame);

                if (result == JFileChooser.APPROVE_OPTION) {
                    File inputFile = fileChooser.getSelectedFile();
                    BufferedImage stegoImage = ImageIO.read(inputFile);

                    String message = extractText(stegoImage);
                    JOptionPane.showMessageDialog(frame, "Decoded Message: " + message);
                }
            } catch (IOException ex) {
                ex.printStackTrace();
                statusLabel.setText("An error occurred: " + ex.getMessage());
            }
        });

        mainPanel.add(encodeButton);
        mainPanel.add(decodeButton);
        
        frame.add(headerPanel, BorderLayout.NORTH);
        frame.add(mainPanel, BorderLayout.CENTER);
        frame.add(statusLabel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }
}
