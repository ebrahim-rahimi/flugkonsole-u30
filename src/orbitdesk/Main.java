package orbitdesk;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // DEMO ONLY: replace with the team's real mission service.
            MissionPort mission = new DemoMissionService();

            // DEMO ONLY: replace with the real flight map.
            JPanel map = new CockpitScene(new DemoFlightMap(mission), mission);

            // DEMO ONLY: replace with the real report window.
            JTextArea reportText = new JTextArea(18, 45);
            reportText.setEditable(false);

            JFrame reportFrame = new JFrame("Flight report - Demo");
            reportFrame.add(new JScrollPane(reportText));
            reportFrame.pack();
            reportFrame.setLocationByPlatform(true);

            Runnable refreshReport = () -> {
                MissionPort.Snapshot state = mission.snapshot();

                reportText.setText(
                        "DEMO REPORT - TXT export is not implemented here.\n\n"
                                + "Status: " + state.status() + "\n"
                                + "Mission time: " + state.seconds() + " s\n"
                                + "Position: (" + state.x()
                                + ", " + state.y() + ")\n"
                                + "Energy: " + state.energy() + "\n"
                                + "Oxygen: " + state.oxygen() + "\n\n"
                                + String.join("\n", state.log())
                );
            };

            CockpitFrame cockpit = new CockpitFrame(
                    mission,
                    map,
                    reportFrame,
                    refreshReport
            );

            cockpit.setVisible(true);
        });
    }

    // DEMO ONLY: not the team's production mission service.
    private static final class DemoMissionService implements MissionPort {

        private int seconds;
        private int x = 1;
        private int y = 2;
        private int energy = 100;
        private int oxygen = 100;
        private boolean reserveUsed;

        private Status status = Status.READY;
        private final List<String> log = new ArrayList<>();

        @Override
        public Snapshot snapshot() {
            return new Snapshot(
                    seconds, x, y, 8, 2,
                    energy, oxygen, reserveUsed, status, log
            );
        }

        @Override
        public void start() {
            if (status != Status.READY) {
                return;
            }

            status = Status.RUNNING;
            addLog("Mission started.");
        }

        @Override
        public void pause() {
            if (status != Status.RUNNING) {
                return;
            }

            status = Status.PAUSED;
            addLog("Mission paused.");
        }

        @Override
        public void resume() {
            if (status != Status.PAUSED) {
                return;
            }

            status = Status.RUNNING;
            addLog("Mission resumed.");
        }

        @Override
        public void reset() {
            seconds = 0;
            x = 1;
            y = 2;
            energy = 100;
            oxygen = 100;
            reserveUsed = false;
            status = Status.READY;
            log.clear();
        }

        @Override
        public void tick() {
            if (status != Status.RUNNING) {
                return;
            }

            seconds++;
            energy = Math.max(0, energy - 2);
            oxygen = Math.max(0, oxygen - 3);

            checkFailure();

            if (status != Status.RUNNING) {
                return;
            }

            // Demo events only.
            if (seconds == 4) {
                y = Math.min(5, y + 1);
                addLog("Solar gust: downward drift, limited by map boundary.");
            }

            if (seconds == 8) {
                energy = Math.max(0, energy - 12);
                addLog("Warning: power surge. Energy -12.");
            }

            checkFailure();
        }

        @Override
        public void move(Direction direction) {
            if (status != Status.RUNNING) {
                return;
            }

            int nextX = x;
            int nextY = y;

            switch (direction) {
                case UP -> nextY--;
                case DOWN -> nextY++;
                case LEFT -> nextX--;
                case RIGHT -> nextX++;
            }

            if (nextX < 0 || nextX > 9 || nextY < 0 || nextY > 5) {
                addLog("Movement rejected: map boundary.");
                return;
            }

            x = nextX;
            y = nextY;
            energy = Math.max(0, energy - 2);

            addLog("Move " + direction + ": (" + x + ", " + y + ").");
            checkFailure();
        }

        @Override
        public void useReserve() {
            if (status != Status.RUNNING || reserveUsed) {
                return;
            }

            reserveUsed = true;
            energy = Math.min(100, energy + 15);
            oxygen = Math.min(100, oxygen + 20);

            addLog("Emergency reserve used.");
        }

        @Override
        public void dock() {
            if (status != Status.RUNNING) {
                return;
            }

            if (x == 8 && y == 2) {
                status = Status.SUCCESS;
                addLog("Docking successful.");
            } else {
                addLog("Docking rejected: ship is not at the docking zone.");
            }
        }

        private void checkFailure() {
            if (status == Status.RUNNING
                    && (energy == 0 || oxygen == 0)) {

                status = Status.FAILED;

                String reason = energy == 0 && oxygen == 0
                        ? "energy and oxygen depleted."
                        : energy == 0
                        ? "energy depleted."
                        : "oxygen depleted.";

                addLog("Mission failed: " + reason);
            }
        }

        private void addLog(String message) {
            log.add("[" + seconds + " s] " + message);
        }
    }

    // DEMO ONLY: replace with the team's real flight map when integrating.
    private static final class DemoFlightMap extends JPanel {

        private final MissionPort mission;
        private final BufferedImage background;

        private DemoFlightMap(MissionPort mission) {
            this.mission = mission;
            this.background = loadBackground();
            setPreferredSize(new Dimension(700, 300));
            setBackground(new Color(10, 14, 28));
        }

        private static BufferedImage loadBackground() {
            try (var stream = Main.class
                    .getResourceAsStream("/resources/space_map.png")) {

                if (stream == null) {
                    System.out.println("Image NOT FOUND on classpath");
                    return null;
                }

                BufferedImage image = ImageIO.read(stream);

                if (image == null) {
                    System.out.println("Image found, but format is not readable");
                }

                return image;
            } catch (IOException e) {
                System.out.println("Image error: " + e.getMessage());
                return null;
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_RENDERING,
                        RenderingHints.VALUE_RENDER_QUALITY);

                MissionPort.Snapshot state = mission.snapshot();

                int cellWidth = getWidth() / 10;
                int cellHeight = getHeight() / 6;

                if (cellWidth == 0 || cellHeight == 0) {
                    return;
                }

                int mapWidth = cellWidth * 10;
                int mapHeight = cellHeight * 6;

                if (background != null) {
                    g.drawImage(background, 0, 0, mapWidth, mapHeight, null);
                }

                // Dock zone
                int dockX = state.targetX() * cellWidth;
                int dockY = state.targetY() * cellHeight;

                g.setColor(new Color(0, 255, 170, 55));
                g.fillRoundRect(dockX + 3, dockY + 3,
                        cellWidth - 6, cellHeight - 6, 14, 14);
                g.setColor(new Color(0, 255, 170, 220));
                g.setStroke(new BasicStroke(2f));
                g.drawRoundRect(dockX + 3, dockY + 3,
                        cellWidth - 6, cellHeight - 6, 14, 14);
                g.drawString("DOCK", dockX + 10, dockY + 20);

                // Grid
                g.setColor(new Color(120, 200, 255, 45));
                g.setStroke(new BasicStroke(1f));

                for (int column = 0; column <= 10; column++) {
                    int px = column * cellWidth;
                    g.drawLine(px, 0, px, mapHeight);
                }

                for (int row = 0; row <= 6; row++) {
                    int py = row * cellHeight;
                    g.drawLine(0, py, mapWidth, py);
                }

                // Ship with glow
                int shipSize = Math.min(cellWidth, cellHeight) / 2;
                int centerX = state.x() * cellWidth + cellWidth / 2;
                int centerY = state.y() * cellHeight + cellHeight / 2;

                g.setColor(new Color(0, 220, 255, 60));
                g.fillOval(centerX - shipSize, centerY - shipSize,
                        shipSize * 2, shipSize * 2);

                g.setColor(new Color(0, 230, 255));
                g.fillOval(centerX - shipSize / 2, centerY - shipSize / 2,
                        shipSize, shipSize);

                g.setColor(Color.WHITE);
                g.drawString("K7", centerX - 8, centerY - shipSize);
            } finally {
                g.dispose();
            }
        }
    }
}