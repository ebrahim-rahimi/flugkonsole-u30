package ui;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class FlightMapPanel extends JPanel {

    public static final int COLS = 10; // x: 0..9
    public static final int ROWS = 6;  // y: 0..5

    private int shipX = 1;
    private int shipY = 2;
    private int dockX = 8;
    private int dockY = 2;

    private BufferedImage shipImage;
    private BufferedImage spaceMapImage;

    public FlightMapPanel() {
        setPreferredSize(new Dimension(700, 420));
        setBackground(new Color(20, 28, 38));
        loadShipImage("/kestrel7.png");
        loadSpaceMapImage("/space_map.png");
    }

    /**
     * Loads the spacecraft PNG from the classpath resources.
     * Falls back to a geometric shape if the image cannot be loaded.
     */
    private void loadShipImage(String resourcePath) {
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is != null) {
                shipImage = ImageIO.read(is);
            } else {
                System.err.println("Warning: Ship PNG not found at " + resourcePath + ". Using fallback graphic.");
            }
        } catch (IOException e) {
            System.err.println("Error loading ship PNG: " + e.getMessage());
        }
    }

    /**
     * Loads the space map background image from the classpath resources.
     * Falls back to a solid dark space color if the image cannot be loaded.
     */
    private void loadSpaceMapImage(String resourcePath) {
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is != null) {
                spaceMapImage = ImageIO.read(is);
            } else {
                System.err.println("Warning: Space map image not found at " + resourcePath + ". Using solid background.");
            }
        } catch (IOException e) {
            System.err.println("Error loading space map image: " + e.getMessage());
        }
    }

    /**
     * Updates ship and docking zone coordinates and triggers a repaint.
     */
    public void updatePositions(int shipX, int shipY, int dockX, int dockY) {
        this.shipX = shipX;
        this.shipY = shipY;
        this.dockX = dockX;
        this.dockY = dockY;
        repaint();
    }

    /**
     * Checks whether the given grid coordinates lie within the 10x6 map bounds.
     */
    public static boolean isWithinBounds(int x, int y) {
        return x >= 0 && x < COLS && y >= 0 && y < ROWS;
    }

    /**
     * Checking whether the ship is currently positioned on the docking zone.
     */
    public boolean isAtDockingZone() {
        return shipX == dockX && shipY == dockY;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int margin = 30;
        int gridWidth = Math.max(10, getWidth() - 2 * margin);
        int gridHeight = Math.max(10, getHeight() - 2 * margin);
        int cellW = gridWidth / COLS;
        int cellH = gridHeight / ROWS;
        int drawW = cellW * COLS;
        int drawH = cellH * ROWS;

        // Draw space map background inside the 10x6 grid area
        if (spaceMapImage != null) {
            g2.drawImage(spaceMapImage, margin, margin, drawW, drawH, null);
            g2.setColor(new Color(10, 16, 28, 115));
            g2.fillRect(margin, margin, drawW, drawH);
        }

        // Draw column (0..9) and row (0..5) axis labels centered using FontMetrics
        g2.setColor(new Color(200, 215, 230));
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        FontMetrics axisFm = g2.getFontMetrics();
        int axisBaselineOffset = (axisFm.getAscent() - axisFm.getDescent()) / 2;

        for (int col = 0; col < COLS; col++) {
            String colText = String.valueOf(col);
            int labelX = margin + col * cellW + (cellW - axisFm.stringWidth(colText)) / 2;
            g2.drawString(colText, labelX, margin - 10);
        }
        for (int row = 0; row < ROWS; row++) {
            String rowText = String.valueOf(row);
            int labelX = margin - 12 - axisFm.stringWidth(rowText);
            int labelY = margin + row * cellH + cellH / 2 + axisBaselineOffset;
            g2.drawString(rowText, labelX, labelY);
        }

        // Highlight the target docking zone
        int dockPixelX = margin + dockX * cellW;
        int dockPixelY = margin + dockY * cellH;
        g2.setColor(new Color(34, 197, 94, 85));
        g2.fillRect(dockPixelX, dockPixelY, cellW, cellH);
        g2.setColor(new Color(34, 197, 94));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRect(dockPixelX + 2, dockPixelY + 2, cellW - 4, cellH - 4);

        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        FontMetrics dockFm = g2.getFontMetrics();
        String dockLabel = "DOCK";
        int dockLabelX = dockPixelX + (cellW - dockFm.stringWidth(dockLabel)) / 2;
        g2.drawString(dockLabel, dockLabelX, dockPixelY + cellH - 6);

        // Draw grid lines
        g2.setColor(new Color(120, 165, 205, 110));
        g2.setStroke(new BasicStroke(1.0f));
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                g2.drawRect(margin + col * cellW, margin + row * cellH, cellW, cellH);
            }
        }

        // Render the Kestrel-7 PNG
        int shipPixelX = margin + shipX * cellW;
        int shipPixelY = margin + shipY * cellH;
        int pad = 8;

        if (shipImage != null) {
            g2.drawImage(shipImage, shipPixelX + pad, shipPixelY + pad, cellW - 2 * pad, cellH - 2 * pad, null);
        } else {
            g2.setColor(new Color(56, 189, 248));
            int[] xPoints = {
                    shipPixelX + pad,
                    shipPixelX + cellW - pad,
                    shipPixelX + pad
            };
            int[] yPoints = {
                    shipPixelY + pad,
                    shipPixelY + cellH / 2,
                    shipPixelY + cellH - pad
            };
            g2.fillPolygon(xPoints, yPoints, 3);
            g2.setColor(Color.WHITE);
            g2.drawPolygon(xPoints, yPoints, 3);
        }

        g2.dispose();
    }
}