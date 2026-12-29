package util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.swing.ImageIcon;

/*
 * IconManager handles all ImageIcons for YTF Express.
 * - First checks if a real image file exists inside images/ (e.g., images/ST01.png or .jpg).
 * - If not found, automatically draws a clean custom food icon using AWT Graphics2D
 *   so every ingredient card always shows a nice ImageIcon without crashing!
 */
public class IconManager {
    private String imagesFolderPath;

    public IconManager() {
        this.imagesFolderPath = "images";
        ensureImagesFolder();
    }

    // Creates the 'images/' folder automatically if missing
    private void ensureImagesFolder() {
        File dir = new File(imagesFolderPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    // Tries to load a real photo (png/jpg) from images/, otherwise draws a fallback icon
    public ImageIcon getItemIcon(String itemId, String category) {
        ImageIcon loaded = loadScaledImage(itemId, 48, 48);
        if (loaded != null) {
            return loaded;
        }
        return createFallbackFoodIcon(itemId, category);
    }

    // Loads images/logo.png if present, otherwise draws the YTF Express bowl logo
    public ImageIcon getAppLogoIcon(int size) {
        ImageIcon loaded = loadScaledImage("logo", size, size);
        if (loaded != null) {
            return loaded;
        }

        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        enableSmoothDrawing(g2);

        // Soft circular badge background
        g2.setColor(new Color(255, 245, 224));
        g2.fillOval(1, 1, size - 2, size - 2);
        g2.setColor(new Color(230, 126, 34));
        g2.setStroke(new BasicStroke(Math.max(1.5f, size / 20f)));
        g2.drawOval(2, 2, size - 4, size - 4);

        // Chopsticks
        g2.setColor(new Color(141, 85, 36));
        g2.setStroke(new BasicStroke(Math.max(1.5f, size / 18f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine((int) (size * 0.35), (int) (size * 0.45), (int) (size * 0.78), (int) (size * 0.18));
        g2.drawLine((int) (size * 0.42), (int) (size * 0.48), (int) (size * 0.84), (int) (size * 0.25));

        // Steam wisps
        g2.setColor(new Color(180, 190, 200));
        g2.setStroke(new BasicStroke(Math.max(1.0f, size / 28f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc((int) (size * 0.28), (int) (size * 0.20), (int) (size * 0.10), (int) (size * 0.18), 60, 180);
        g2.drawArc((int) (size * 0.44), (int) (size * 0.16), (int) (size * 0.10), (int) (size * 0.20), -120, 180);

        // Warm soup line & food dots peeking out of bowl
        g2.setColor(new Color(231, 76, 60));
        g2.fillOval((int) (size * 0.27), (int) (size * 0.40), (int) (size * 0.16), (int) (size * 0.14));
        g2.setColor(new Color(46, 204, 113));
        g2.fillOval((int) (size * 0.45), (int) (size * 0.41), (int) (size * 0.18), (int) (size * 0.12));
        g2.setColor(new Color(241, 196, 15));
        g2.fillOval((int) (size * 0.56), (int) (size * 0.42), (int) (size * 0.15), (int) (size * 0.13));

        // Bowl body
        g2.setColor(new Color(28, 78, 66));
        g2.fillArc((int) (size * 0.16), (int) (size * 0.30), (int) (size * 0.68), (int) (size * 0.52), 180, 180);
        g2.setColor(new Color(22, 60, 50));
        g2.fillRoundRect((int) (size * 0.36), (int) (size * 0.78), (int) (size * 0.28), (int) (size * 0.08), 3, 3);

        // Bowl rim highlight
        g2.setColor(new Color(255, 255, 255, 190));
        g2.setStroke(new BasicStroke(Math.max(1.0f, size / 30f)));
        g2.drawLine((int) (size * 0.18), (int) (size * 0.56), (int) (size * 0.82), (int) (size * 0.56));

        g2.dispose();
        return new ImageIcon(img);
    }

    // Draws crisp 16x16 icons for toolbar and action buttons
    public ImageIcon getActionIcon(String type) {
        int s = 16;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        enableSmoothDrawing(g2);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        if ("CLEAR".equals(type)) {
            g2.setColor(new Color(192, 57, 43));
            g2.drawLine(3, 3, 12, 12);
            g2.drawLine(12, 3, 3, 12);
        } else if ("KITCHEN".equals(type)) {
            g2.setColor(new Color(44, 62, 80));
            g2.fillRoundRect(2, 6, 12, 7, 3, 3);
            g2.drawArc(4, 2, 8, 6, 0, 180);
            g2.drawLine(1, 6, 15, 6);
        } else if ("CHECKOUT".equals(type)) {
            g2.setColor(Color.WHITE);
            g2.drawLine(2, 8, 6, 12);
            g2.drawLine(6, 12, 14, 4);
        } else if ("EDIT".equals(type)) {
            g2.setColor(new Color(41, 128, 185));
            g2.drawLine(3, 13, 12, 4);
            g2.drawLine(10, 2, 14, 6);
            g2.drawLine(2, 14, 5, 13);
        } else if ("REMOVE".equals(type)) {
            g2.setColor(new Color(192, 57, 43));
            g2.drawRect(4, 5, 8, 9);
            g2.drawLine(2, 5, 14, 5);
            g2.drawLine(6, 3, 10, 3);
        } else if ("BOIL".equals(type)) {
            g2.setColor(new Color(211, 84, 0));
            g2.fillArc(2, 6, 12, 8, 180, 180);
            g2.drawLine(2, 10, 14, 10);
            g2.drawLine(5, 3, 5, 7);
            g2.drawLine(8, 2, 8, 7);
            g2.drawLine(11, 3, 11, 7);
        } else if ("READY".equals(type)) {
            g2.setColor(new Color(39, 174, 96));
            g2.fillOval(1, 1, 14, 14);
            g2.setColor(Color.WHITE);
            g2.drawLine(4, 8, 7, 11);
            g2.drawLine(7, 11, 12, 5);
        } else if ("REFRESH".equals(type)) {
            g2.setColor(new Color(52, 73, 94));
            g2.drawArc(2, 2, 12, 12, 45, 290);
            g2.drawLine(11, 2, 14, 5);
            g2.drawLine(11, 6, 14, 5);
        } else if ("DETAILS".equals(type)) {
            g2.setColor(new Color(44, 62, 80));
            g2.drawRect(3, 2, 10, 12);
            g2.drawLine(5, 6, 11, 6);
            g2.drawLine(5, 9, 11, 9);
            g2.drawLine(5, 12, 9, 12);
        }

        g2.dispose();
        return new ImageIcon(img);
    }

    // Looks for images/<name>.png or images/<name>.jpg and scales smoothly
    private ImageIcon loadScaledImage(String name, int width, int height) {
        String[] extensions = {".png", ".jpg", ".jpeg"};
        for (String ext : extensions) {
            try {
                File imgFile = new File(imagesFolderPath + "/" + name + ext);
                if (imgFile.exists() && imgFile.isFile()) {
                    ImageIcon rawIcon = new ImageIcon(imgFile.getAbsolutePath());
                    if (rawIcon.getIconWidth() > 0 && rawIcon.getIconHeight() > 0) {
                        Image scaled = rawIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                        return new ImageIcon(scaled);
                    }
                }
            } catch (Exception e) {
                System.err.println("Could not load image " + name + ext + ": " + e.getMessage());
            }
        }
        return null;
    }

    // Draws a distinct food illustration for each YTF item ID (fallback if no photo file)
    private ImageIcon createFallbackFoodIcon(String itemId, String category) {
        int s = 48;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        enableSmoothDrawing(g2);

        // Soft white circular plate behind every food item
        g2.setColor(new Color(255, 255, 255, 215));
        g2.fillOval(3, 3, s - 6, s - 6);
        g2.setColor(new Color(0, 0, 0, 28));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawOval(3, 3, s - 6, s - 6);

        if ("ST01".equals(itemId)) {
            // Stuffed Tauhu Pok: golden tofu pocket with white fish paste
            g2.setColor(new Color(218, 150, 58));
            g2.fillRoundRect(10, 12, 28, 24, 8, 8);
            g2.setColor(new Color(250, 238, 215));
            g2.fillRoundRect(14, 10, 20, 11, 6, 6);
            g2.setColor(new Color(160, 100, 30));
            g2.drawRoundRect(10, 12, 28, 24, 8, 8);
        } else if ("ST02".equals(itemId)) {
            // Stuffed Brinjal: purple eggplant half with creamy paste filling
            g2.setColor(new Color(115, 58, 145));
            g2.fillRoundRect(9, 13, 30, 22, 14, 14);
            g2.setColor(new Color(250, 240, 225));
            g2.fillRoundRect(13, 18, 22, 11, 8, 8);
            g2.setColor(new Color(210, 155, 70));
            g2.fillOval(18, 20, 12, 6);
        } else if ("ST03".equals(itemId)) {
            // Stuffed Red Chili: red pepper with creamy paste strip
            g2.setColor(new Color(39, 174, 96));
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawLine(34, 13, 39, 9);
            g2.setColor(new Color(220, 52, 42));
            g2.fillOval(9, 16, 28, 16);
            g2.setColor(new Color(252, 242, 224));
            g2.fillRoundRect(14, 19, 18, 7, 6, 6);
        } else if ("ST04".equals(itemId)) {
            // Fried Wantan: crispy golden triangle dumpling
            int[] xs = {24, 10, 38};
            int[] ys = {10, 36, 36};
            g2.setColor(new Color(230, 160, 45));
            g2.fillPolygon(xs, ys, 3);
            g2.setColor(new Color(175, 105, 25));
            g2.drawPolygon(xs, ys, 3);
            g2.setColor(new Color(255, 215, 110));
            g2.fillOval(19, 23, 10, 8);
        } else if ("FB01".equals(itemId)) {
            // Bursting Fish Ball: glossy white/cream sphere
            g2.setColor(new Color(245, 236, 214));
            g2.fillOval(12, 12, 24, 24);
            g2.setColor(new Color(195, 182, 155));
            g2.drawOval(12, 12, 24, 24);
            g2.setColor(Color.WHITE);
            g2.fillOval(17, 16, 7, 6);
        } else if ("FB02".equals(itemId)) {
            // Jumbo Lobster Ball: big orange-coral striped ball
            g2.setColor(new Color(245, 124, 70));
            g2.fillOval(10, 10, 28, 28);
            g2.setColor(new Color(255, 235, 220));
            g2.fillArc(10, 10, 28, 28, 120, 120);
            g2.setColor(new Color(200, 82, 35));
            g2.drawOval(10, 10, 28, 28);
            g2.setColor(Color.WHITE);
            g2.fillOval(16, 15, 7, 5);
        } else if ("FB03".equals(itemId)) {
            // Cheese Tofu: pale tofu square with melted yellow cheese core
            g2.setColor(new Color(250, 244, 222));
            g2.fillRoundRect(11, 11, 26, 26, 6, 6);
            g2.setColor(new Color(245, 192, 42));
            g2.fillOval(17, 17, 14, 14);
            g2.setColor(new Color(205, 178, 125));
            g2.drawRoundRect(11, 11, 26, 26, 6, 6);
        } else if ("FB04".equals(itemId)) {
            // Fuzhou Fish Ball: ivory ball with savory meat filling peek
            g2.setColor(new Color(246, 242, 230));
            g2.fillOval(11, 11, 26, 26);
            g2.setColor(new Color(160, 92, 68));
            g2.fillOval(18, 19, 12, 10);
            g2.setColor(new Color(190, 178, 150));
            g2.drawOval(11, 11, 26, 26);
        } else if ("VG01".equals(itemId)) {
            // Kangkung: leafy green stems & pointed leaves
            g2.setColor(new Color(88, 180, 96));
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawLine(18, 36, 22, 18);
            g2.drawLine(28, 36, 28, 16);
            g2.setColor(new Color(39, 152, 72));
            g2.fillOval(13, 12, 14, 11);
            g2.fillOval(23, 10, 13, 12);
            g2.fillOval(17, 19, 14, 10);
        } else if ("VG02".equals(itemId)) {
            // Bok Choy: white stalk base + green spoon leaves
            g2.setColor(new Color(235, 248, 228));
            g2.fillRoundRect(17, 24, 14, 13, 8, 8);
            g2.setColor(new Color(46, 168, 86));
            g2.fillOval(12, 11, 13, 16);
            g2.fillOval(23, 11, 13, 16);
            g2.setColor(new Color(32, 122, 60));
            g2.fillOval(17, 9, 14, 15);
        } else if ("VG03".equals(itemId)) {
            // Sweet Corn: golden cob ring with kernel grid
            g2.setColor(new Color(244, 198, 42));
            g2.fillRoundRect(12, 13, 24, 22, 8, 8);
            g2.setColor(new Color(208, 154, 18));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawLine(20, 14, 20, 34);
            g2.drawLine(28, 14, 28, 34);
            g2.drawLine(13, 20, 35, 20);
            g2.drawLine(13, 28, 35, 28);
            g2.setColor(new Color(255, 232, 130));
            g2.drawRoundRect(12, 13, 24, 22, 8, 8);
        } else if ("VG04".equals(itemId)) {
            // White Radish: clean daikon slice
            g2.setColor(new Color(246, 248, 244));
            g2.fillOval(11, 12, 26, 24);
            g2.setColor(new Color(185, 205, 180));
            g2.setStroke(new BasicStroke(2.0f));
            g2.drawOval(11, 12, 26, 24);
            g2.setColor(new Color(220, 232, 218));
            g2.drawOval(17, 18, 14, 12);
        } else if ("ND01".equals(itemId)) {
            // Yellow Mee: wavy golden noodle strands
            g2.setColor(new Color(242, 192, 46));
            g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(11, 14, 14, 10, 0, 180);
            g2.drawArc(23, 14, 14, 10, 180, 180);
            g2.drawArc(11, 21, 14, 10, 0, 180);
            g2.drawArc(23, 21, 14, 10, 180, 180);
            g2.drawArc(13, 28, 22, 8, 0, 180);
        } else if ("ND02".equals(itemId)) {
            // Kuey Teow: flat wide white rice noodle ribbons
            g2.setColor(new Color(248, 246, 235));
            g2.setStroke(new BasicStroke(5.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(12, 17, 36, 17);
            g2.drawLine(11, 25, 37, 25);
            g2.drawLine(13, 33, 35, 33);
            g2.setColor(new Color(200, 195, 175));
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawLine(12, 19, 36, 19);
            g2.drawLine(11, 27, 37, 27);
        } else if ("ND03".equals(itemId)) {
            // Bihun (Extra): fine white vermicelli + green '+L' extra badge
            g2.setColor(new Color(220, 222, 224));
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int y = 14; y <= 32; y += 4) {
                g2.drawArc(11, y, 13, 5, 0, 180);
                g2.drawArc(22, y, 13, 5, 180, 180);
            }
            // Extra badge
            g2.setColor(new Color(230, 126, 34));
            g2.fillOval(28, 7, 15, 15);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.drawString("+", 32, 18);
        } else {
            // Fallback for any new custom items added to data/menu.csv later
            Color badgeColor = getCategoryBadgeColor(category);
            g2.setColor(badgeColor);
            g2.fillOval(10, 10, 28, 28);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            String label = (category != null && category.length() > 0) ? category.substring(0, 1) : "Y";
            FontMetrics fm = g2.getFontMetrics();
            int tx = (s - fm.stringWidth(label)) / 2;
            int ty = (s - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(label, tx, ty);
        }

        g2.dispose();
        return new ImageIcon(img);
    }

    private Color getCategoryBadgeColor(String category) {
        if ("Stuffed".equals(category))   return new Color(211, 120, 48);
        if ("FishBall".equals(category))  return new Color(52, 140, 205);
        if ("Vegetable".equals(category)) return new Color(46, 160, 82);
        if ("Noodle".equals(category))    return new Color(212, 168, 36);
        return new Color(28, 78, 66);
    }

    private void enableSmoothDrawing(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
}