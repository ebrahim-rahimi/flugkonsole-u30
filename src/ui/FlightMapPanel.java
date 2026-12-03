package ui;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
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
     * Falls back to a geometric rocket shape if the image cannot be loaded.
     */
    private void loadShipImage(String resourcePath) {
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is != null) {
                shipImage = ImageIO.read(is);
            } else {
                System.err.println("Warning: Ship PNG not found at " + resourcePath + ". Using fallback rocket graphic.");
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

        int margin = 26;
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
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        FontMetrics axisFm = g2.getFontMetrics();
        int axisBaselineOffset = (axisFm.getAscent() - axisFm.getDescent()) / 2;

        for (int col = 0; col < COLS; col++) {
            String colText = String.valueOf(col);
            int labelX = margin + col * cellW + (cellW - axisFm.stringWidth(colText)) / 2;
            g2.drawString(colText, labelX, margin - 8);
        }
        for (int row = 0; row < ROWS; row++) {
            String rowText = String.valueOf(row);
            int labelX = margin - 8 - axisFm.stringWidth(rowText);
            int labelY = margin + row * cellH + cellH / 2 + axisBaselineOffset;
            g2.drawString(rowText, labelX, labelY);
        }

        // Highlight the target docking zone
        int dockPixelX = margin + dockX * cellW;
        int dockPixelY = margin + dockY * cellH;
        g2.setColor(new Color(34, 197, 94, 85));
        g2.fillRect(dockPixelX, dockPixelY, cellW, cellH);
        g2.setColor(new Color(34, 197, 94));
        g2.setStroke(new BasicStroke(2.2f));
        g2.drawRect(dockPixelX + 2, dockPixelY + 2, cellW - 4, cellH - 4);

        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        FontMetrics dockFm = g2.getFontMetrics();
        String dockLabel = "DOCK";
        int dockLabelX = dockPixelX + (cellW - dockFm.stringWidth(dockLabel)) / 2;
        g2.drawString(dockLabel, dockLabelX, dockPixelY + cellH - 4);

        // Draw grid lines
        g2.setColor(new Color(120, 165, 205, 110));
        g2.setStroke(new BasicStroke(1.0f));
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                g2.drawRect(margin + col * cellW, margin + row * cellH, cellW, cellH);
            }
        }

        // Render the rocket / Kestrel-7 inside its grid cell
        int shipPixelX = margin + shipX * cellW;
        int shipPixelY = margin + shipY * cellH;
        drawRocket(g2, shipPixelX, shipPixelY, cellW, cellH);

        g2.dispose();
    }

    private void drawRocket(Graphics2D g2, int cellX, int cellY, int cellW, int cellH) {
        int padX = Math.max(2, cellW / 12);
        int padY = Math.max(2, cellH / 10);
        int boxX = cellX + padX;
        int boxY = cellY + padY;
        int boxW = Math.max(12, cellW - 2 * padX);
        int boxH = Math.max(10, cellH - 2 * padY);

        // Subtle locator halo around current ship cell
        g2.setColor(new Color(56, 189, 248, 45));
        g2.fillRoundRect(cellX + 1, cellY + 1, cellW - 2, cellH - 2, 6, 6);
        g2.setColor(new Color(56, 189, 248, 160));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(cellX + 1, cellY + 1, cellW - 2, cellH - 2, 6, 6);

        if (shipImage != null) {
            double imgAspect = (double) shipImage.getWidth() / Math.max(1, shipImage.getHeight());
            int drawW = boxW;
            int drawH = (int) Math.round(drawW / imgAspect);
            if (drawH > boxH) {
                drawH = boxH;
                drawW = (int) Math.round(drawH * imgAspect);
            }
            int drawX = boxX + (boxW - drawW) / 2;
            int drawY = boxY + (boxH - drawH) / 2;
            g2.drawImage(shipImage, drawX, drawY, drawW, drawH, null);
            return;
        }

        // Crisp horizontal rocket silhouette pointing right
        int cx = boxX + boxW / 2;
        int cy = boxY + boxH / 2;
        int rocketLen = Math.max(14, Math.min(boxW - 2, (int) (boxH * 1.45)));
        int rocketThick = Math.max(7, (int) (boxH * 0.68));

        int tailX = cx - rocketLen / 2;
        int noseX = cx + rocketLen / 2;
        int bodyTop = cy - rocketThick / 2;
        int bodyBottom = cy + rocketThick / 2;

        // Thruster flame
        int flameLen = Math.max(4, rocketLen / 4);
        int[] flameX = {tailX, tailX - flameLen, tailX};
        int[] flameY = {cy - rocketThick / 4, cy, cy + rocketThick / 4};
        g2.setColor(new Color(251, 146, 60));
        g2.fillPolygon(flameX, flameY, 3);

        // Top and bottom fins
        int finSpan = Math.max(4, rocketThick / 2 + 2);
        int finWidth = Math.max(5, rocketLen / 3);
        g2.setColor(new Color(14, 165, 233));
        int[] topFinX = {tailX, tailX + finWidth, tailX + finWidth / 2};
        int[] topFinY = {bodyTop - finSpan + 2, bodyTop, bodyTop};
        g2.fillPolygon(topFinX, topFinY, 3);

        int[] botFinX = {tailX, tailX + finWidth, tailX + finWidth / 2};
        int[] botFinY = {bodyBottom + finSpan - 2, bodyBottom, bodyBottom};
        g2.fillPolygon(botFinX, botFinY, 3);

        // Rocket fuselage
        int bodyEndX = noseX - Math.max(5, rocketLen / 3);
        g2.setColor(new Color(241, 245, 249));
        g2.fill(new RoundRectangle2D.Float(
                tailX, bodyTop, Math.max(6, bodyEndX - tailX), rocketThick, rocketThick / 2f, rocketThick / 2f
        ));

        // Nose cone
        int[] noseXPoints = {bodyEndX, noseX, bodyEndX};
        int[] noseYPoints = {bodyTop, cy, bodyBottom};
        g2.setColor(new Color(56, 189, 248));
        g2.fillPolygon(noseXPoints, noseYPoints, 3);

        // Cockpit porthole window
        int winR = Math.max(3, rocketThick / 2);
        int winX = bodyEndX - winR - 1;
        int winY = cy - winR / 2;
        g2.setColor(new Color(15, 23, 42));
        g2.fillOval(winX, winY, winR, winR);
        g2.setColor(new Color(125, 211, 252));
        g2.drawOval(winX, winY, winR, winR);

        // Outline for high contrast against space map
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(1.1f));
        g2.draw(new RoundRectangle2D.Float(
                tailX, bodyTop, Math.max(6, bodyEndX - tailX), rocketThick, rocketThick / 2f, rocketThick / 2f
        ));
        g2.drawPolygon(noseXPoints, noseYPoints, 3);
    }
}