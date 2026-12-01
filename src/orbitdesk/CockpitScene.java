package orbitdesk;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

/**
 * Draws the cockpit picture, places the flight map inside the
 * windshield and adds round control buttons over the joysticks.
 * View code only: every action is forwarded to MissionPort.
 */
public final class CockpitScene extends JPanel {

    // Windshield area as a fraction of the panel.
    private static final double LEFT = 0.16;
    private static final double RIGHT = 0.84;
    private static final double TOP = 0.01;
    private static final double BOTTOM = 0.46;

    // Joystick centres as a fraction of the panel. Adjust if needed.
    private static final double LEFT_STICK_X = 0.22;
    private static final double LEFT_STICK_Y = 0.76;
    private static final double RIGHT_STICK_X = 0.77;
    private static final double RIGHT_STICK_Y = 0.76;

    private static final int PAD = 38;   // button size
    private static final int GAP = 44;   // distance from the stick centre

    private final JPanel map;
    private final BufferedImage cockpit;

    private final JButton up = padButton("\u25B2", "Up");
    private final JButton down = padButton("\u25BC", "Down");
    private final JButton left = padButton("\u25C4", "Left");
    private final JButton right = padButton("\u25BA", "Right");
    private final JButton reserve = padButton("R", "Emergency reserve");
    private final JButton dock = padButton("D", "Dock");

    public CockpitScene(JPanel map, MissionPort mission) {
        this.map = map;
        this.cockpit = loadCockpit();

        setLayout(null);
        setBackground(new Color(8, 10, 20));
        setPreferredSize(new Dimension(900, 520));

        map.setBorder(BorderFactory.createLineBorder(
                new Color(0, 220, 255, 180), 2));

        // Buttons are added first so they are painted above the map.
        for (JButton b : new JButton[]{up, down, left, right, reserve, dock}) {
            add(b);
        }
        add(map);

        up.addActionListener(e -> send(mission, MissionPort.Direction.UP));
        down.addActionListener(e -> send(mission, MissionPort.Direction.DOWN));
        left.addActionListener(e -> send(mission, MissionPort.Direction.LEFT));
        right.addActionListener(e -> send(mission, MissionPort.Direction.RIGHT));

        reserve.addActionListener(e -> {
            mission.useReserve();
            map.repaint();
        });
        dock.addActionListener(e -> {
            mission.dock();
            map.repaint();
        });
    }

    private void send(MissionPort mission, MissionPort.Direction direction) {
        mission.move(direction);   // the service decides if the move is allowed
        map.repaint();
    }

    private static JButton padButton(String text, String tooltip) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                try {
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

                    boolean pressed = getModel().isPressed();
                    boolean hover = getModel().isRollover();

                    g.setColor(pressed ? new Color(0, 220, 255, 190)
                            : hover ? new Color(0, 220, 255, 110)
                            : new Color(0, 20, 40, 150));
                    g.fillOval(0, 0, getWidth() - 1, getHeight() - 1);

                    g.setColor(new Color(0, 230, 255, 220));
                    g.setStroke(new BasicStroke(2f));
                    g.drawOval(1, 1, getWidth() - 3, getHeight() - 3);
                } finally {
                    g.dispose();
                }
                super.paintComponent(graphics);
            }
        };

        button.setToolTipText(tooltip);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 14f));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setFocusable(false);
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static BufferedImage loadCockpit() {
        try (var stream = CockpitScene.class
                .getResourceAsStream("/resources/cockpit.png")) {

            if (stream == null) {
                System.out.println("Cockpit image NOT FOUND on classpath");
                return null;
            }

            BufferedImage image = ImageIO.read(stream);

            if (image == null) {
                System.out.println("Cockpit image found, but format is not readable");
            }

            return image;
        } catch (IOException e) {
            System.out.println("Cockpit image error: " + e.getMessage());
            return null;
        }
    }

    private static void place(JButton b, int cx, int cy) {
        b.setBounds(cx - PAD / 2, cy - PAD / 2, PAD, PAD);
    }

    @Override
    public void doLayout() {
        int w = getWidth();
        int h = getHeight();

        map.setBounds(
                (int) (w * LEFT),
                (int) (h * TOP),
                (int) (w * (RIGHT - LEFT)),
                (int) (h * (BOTTOM - TOP))
        );

        int lx = (int) (w * LEFT_STICK_X);
        int ly = (int) (h * LEFT_STICK_Y);
        place(up, lx, ly - GAP);
        place(down, lx, ly + GAP);
        place(left, lx - GAP, ly);
        place(right, lx + GAP, ly);

        int rx = (int) (w * RIGHT_STICK_X);
        int ry = (int) (h * RIGHT_STICK_Y);
        place(reserve, rx - GAP / 2 - 4, ry);
        place(dock, rx + GAP / 2 + 26, ry);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        if (cockpit == null) {
            return;
        }

        Graphics2D g = (Graphics2D) graphics.create();

        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(cockpit, 0, 0, getWidth(), getHeight(), null);
        } finally {
            g.dispose();
        }
    }
}