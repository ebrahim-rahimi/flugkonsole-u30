package ui;

import orbitdesk.MissionPort;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;

public final class CockpitFrame extends JFrame {

    private static final Color BG_DARK = new Color(8, 12, 20);
    private static final Color PANEL_DARK = new Color(15, 22, 34);
    private static final Color CARD_DARK = new Color(21, 31, 46);
    private static final Color BORDER_SUBTLE = new Color(48, 72, 102);
    private static final Color ACCENT_CYAN = new Color(0, 212, 255);
    private static final Color ACCENT_GREEN = new Color(34, 197, 94);
    private static final Color ACCENT_AMBER = new Color(245, 158, 11);
    private static final Color ACCENT_RED = new Color(239, 68, 68);
    private static final Color TEXT_PRIMARY = new Color(232, 241, 250);
    private static final Color TEXT_MUTED = new Color(138, 158, 180);

    private final MissionPort mission;
    private final JPanel flightMap;
    private final JFrame reportFrame;
    private final Runnable refreshReport;
    private final SoundEffects soundEffects = new SoundEffects();

    private final JLabel timeLabel = new JLabel();
    private final JLabel positionLabel = new JLabel();
    private final JLabel targetLabel = new JLabel();
    private final JLabel statusLabel = new JLabel();

    private final ConsoleMeterBar energyBar = new ConsoleMeterBar(0, 100, ACCENT_CYAN);
    private final ConsoleMeterBar oxygenBar = new ConsoleMeterBar(0, 100, ACCENT_GREEN);

    private final JTextArea logArea = new JTextArea();

    private final Console3DButton startButton =
            new Console3DButton("Start", new Color(14, 116, 144), new Color(6, 56, 74), ACCENT_CYAN);
    private final Console3DButton pauseButton =
            new Console3DButton("Pause", new Color(34, 49, 72), new Color(16, 24, 36), BORDER_SUBTLE);
    private final Console3DButton restartButton =
            new Console3DButton("Restart", new Color(34, 49, 72), new Color(16, 24, 36), BORDER_SUBTLE);
    private final Console3DButton reportButton =
            new Console3DButton("Flight report", new Color(26, 44, 66), new Color(12, 22, 34), ACCENT_CYAN);
    private final Console3DButton muteButton =
            new Console3DButton("Sound: ON", new Color(26, 44, 66), new Color(12, 22, 34), BORDER_SUBTLE);

    private final Console3DButton upButton =
            new Console3DButton("Up", new Color(30, 44, 65), new Color(15, 22, 34), BORDER_SUBTLE);
    private final Console3DButton downButton =
            new Console3DButton("Down", new Color(30, 44, 65), new Color(15, 22, 34), BORDER_SUBTLE);
    private final Console3DButton leftButton =
            new Console3DButton("Left", new Color(30, 44, 65), new Color(15, 22, 34), BORDER_SUBTLE);
    private final Console3DButton rightButton =
            new Console3DButton("Right", new Color(30, 44, 65), new Color(15, 22, 34), BORDER_SUBTLE);

    private final Console3DButton reserveButton =
            new Console3DButton("Emergency reserve", new Color(68, 46, 16), new Color(34, 22, 8), ACCENT_AMBER);
    private final Console3DButton dockButton =
            new Console3DButton("Dock", new Color(18, 58, 38), new Color(9, 30, 20), ACCENT_GREEN);

    private final Timer simulationTimer;

    private MissionPort.Status previousStatus = null;
    private int previousLogSize = -1;

    public CockpitFrame(
            MissionPort mission,
            JPanel flightMap,
            JFrame reportFrame,
            Runnable refreshReport
    ) {
        super("OrbitDesk - Kestrel-7 Flight Console");

        this.mission = mission;
        this.flightMap = flightMap;
        this.reportFrame = reportFrame;
        this.refreshReport = refreshReport;

        // Exactly one simulation timer.
        simulationTimer = new Timer(1000, event -> {
            mission.tick();
            refreshView();
        });

        simulationTimer.setInitialDelay(1000);
        simulationTimer.setCoalesce(true);

        buildWindow();
        connectActions();
        refreshView();

        pack();
        setMinimumSize(new Dimension(920, 740));
        setLocationRelativeTo(null);
    }

    private void buildWindow() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(10, 12, 10, 12));
        setContentPane(root);

        styleTelemetryLabel(timeLabel, TEXT_PRIMARY);
        styleTelemetryLabel(positionLabel, TEXT_PRIMARY);
        styleTelemetryLabel(targetLabel, TEXT_PRIMARY);
        styleTelemetryLabel(statusLabel, ACCENT_GREEN);

        JPanel information = new JPanel(new GridLayout(2, 4, 8, 6));
        information.setBackground(PANEL_DARK);
        information.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));

        information.add(timeLabel);
        information.add(positionLabel);
        information.add(targetLabel);
        information.add(statusLabel);

        information.add(createResourceTitleLabel("Energy"));
        information.add(energyBar);
        information.add(createResourceTitleLabel("Oxygen"));
        information.add(oxygenBar);

        root.add(information, BorderLayout.NORTH);

        flightMap.setMinimumSize(new Dimension(700, 340));

        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setBackground(CARD_DARK);
        logArea.setForeground(TEXT_PRIMARY);
        logArea.setCaretColor(ACCENT_CYAN);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBorder(new EmptyBorder(4, 8, 4, 8));

        TitledBorder logBorder = BorderFactory.createTitledBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                "Flight log",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12),
                ACCENT_CYAN
        );

        JScrollPane logScrollPane = new JScrollPane(logArea);
        logScrollPane.setBackground(PANEL_DARK);
        logScrollPane.getViewport().setBackground(CARD_DARK);
        logScrollPane.setBorder(logBorder);
        logScrollPane.setPreferredSize(new Dimension(860, 105));
        logScrollPane.setMinimumSize(new Dimension(700, 75));

        JSplitPane center = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                flightMap,
                logScrollPane
        );

        center.setBackground(BG_DARK);
        center.setBorder(null);
        center.setDividerSize(5);
        center.setResizeWeight(0.85);
        center.setPreferredSize(new Dimension(900, 540));

        root.add(center, BorderLayout.CENTER);
        root.add(createControls(), BorderLayout.SOUTH);

        // Closing the report must not close the cockpit.
        reportFrame.setDefaultCloseOperation(
                WindowConstants.HIDE_ON_CLOSE
        );
    }

    private JPanel createControls() {
        JPanel controls = new JPanel(new BorderLayout(8, 6));
        controls.setBackground(PANEL_DARK);
        controls.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(7, 10, 8, 10)
        ));

        JPanel missionControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        missionControls.setBackground(PANEL_DARK);
        missionControls.add(startButton);
        missionControls.add(pauseButton);
        missionControls.add(restartButton);
        missionControls.add(reportButton);
        missionControls.add(muteButton);

        JPanel directions = new JPanel(new GridLayout(2, 3, 6, 4));
        directions.setBackground(PANEL_DARK);
        directions.add(new JLabel());
        directions.add(upButton);
        directions.add(new JLabel());
        directions.add(leftButton);
        directions.add(downButton);
        directions.add(rightButton);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        actions.setBackground(PANEL_DARK);
        actions.add(reserveButton);
        actions.add(dockButton);

        controls.add(missionControls, BorderLayout.NORTH);
        controls.add(directions, BorderLayout.CENTER);
        controls.add(actions, BorderLayout.SOUTH);

        return controls;
    }

    private void connectActions() {
        startButton.addActionListener(event -> {
            soundEffects.play(SoundEffects.Effect.START);
            perform(mission::start);
        });

        pauseButton.addActionListener(event -> {
            MissionPort.Status status = mission.snapshot().status();

            if (status == MissionPort.Status.RUNNING) {
                perform(mission::pause);
            } else if (status == MissionPort.Status.PAUSED) {
                perform(mission::resume);
            }
        });

        restartButton.addActionListener(event -> {
            simulationTimer.stop();
            perform(mission::reset);
        });

        upButton.addActionListener(event -> {
            soundEffects.play(SoundEffects.Effect.MOVE);
            perform(() -> mission.move(MissionPort.Direction.UP));
        });

        downButton.addActionListener(event -> {
            soundEffects.play(SoundEffects.Effect.MOVE);
            perform(() -> mission.move(MissionPort.Direction.DOWN));
        });

        leftButton.addActionListener(event -> {
            soundEffects.play(SoundEffects.Effect.MOVE);
            perform(() -> mission.move(MissionPort.Direction.LEFT));
        });

        rightButton.addActionListener(event -> {
            soundEffects.play(SoundEffects.Effect.MOVE);
            perform(() -> mission.move(MissionPort.Direction.RIGHT));
        });

        reserveButton.addActionListener(event -> {
            soundEffects.play(SoundEffects.Effect.RESERVE);
            perform(mission::useReserve);
        });

        dockButton.addActionListener(event -> {
            soundEffects.play(SoundEffects.Effect.DOCK);
            perform(mission::dock);
        });

        reportButton.addActionListener(event -> {
            refreshReport.run();
            reportFrame.setVisible(true);
            reportFrame.toFront();
        });

        muteButton.addActionListener(event -> {
            boolean nextMuted = !soundEffects.isMuted();
            soundEffects.setMuted(nextMuted);
            muteButton.setText(nextMuted ? "Sound: OFF" : "Sound: ON");
        });
    }

    private void perform(Runnable action) {
        action.run();

        // Commands update the GUI immediately, without waiting for a tick.
        refreshView();
    }

    private void refreshView() {
        MissionPort.Snapshot state = mission.snapshot();

        timeLabel.setText("Mission time: " + state.seconds() + " s");

        positionLabel.setText(
                "Position: (" + state.x() + ", " + state.y() + ")"
        );

        targetLabel.setText(
                "Dock: (" + state.targetX()
                        + ", " + state.targetY() + ")"
        );

        statusLabel.setText("Status: " + state.status());
        statusLabel.setForeground(colorForStatus(state.status()));

        energyBar.setValue(state.energy());
        energyBar.setDisplayText(state.energy() + " / 100");
        energyBar.setAccentColor(colorForResource(state.energy(), ACCENT_CYAN));

        oxygenBar.setValue(state.oxygen());
        oxygenBar.setDisplayText(state.oxygen() + " / 100");
        oxygenBar.setAccentColor(colorForResource(state.oxygen(), ACCENT_GREEN));

        int currentLogSize = state.log().size();
        String logText = String.join(
                System.lineSeparator(),
                state.log()
        );

        if (!logText.equals(logArea.getText())) {
            logArea.setText(logText);
            logArea.setCaretPosition(logArea.getDocument().getLength());
        }

        boolean running =
                state.status() == MissionPort.Status.RUNNING;

        boolean paused =
                state.status() == MissionPort.Status.PAUSED;

        startButton.setEnabled(
                state.status() == MissionPort.Status.READY
        );

        pauseButton.setEnabled(running || paused);
        pauseButton.setText(paused ? "Resume" : "Pause");

        restartButton.setEnabled(
                state.status() != MissionPort.Status.CONFIG_ERROR
        );

        upButton.setEnabled(running);
        downButton.setEnabled(running);
        leftButton.setEnabled(running);
        rightButton.setEnabled(running);

        reserveButton.setEnabled(running && !state.reserveUsed());
        dockButton.setEnabled(running);

        playTransitionSounds(state, currentLogSize);

        synchronizeTimer(running);

        flightMap.repaint();
        refreshReport.run();
    }

    private void playTransitionSounds(MissionPort.Snapshot state, int currentLogSize) {
        MissionPort.Status currentStatus = state.status();

        if (previousStatus != null && currentStatus != previousStatus) {
            if (currentStatus == MissionPort.Status.FAILED
                    || currentStatus == MissionPort.Status.CONFIG_ERROR) {
                soundEffects.play(SoundEffects.Effect.ALERT);
            }
        } else if (previousLogSize >= 0 && currentLogSize > previousLogSize && !state.log().isEmpty()) {
            String latestEntry = state.log().get(state.log().size() - 1);
            if (latestEntry.contains("WARNING")
                    || latestEntry.contains("SOLAR_GUST")
                    || latestEntry.contains("POWER_SURGE")
                    || latestEntry.contains("Solar gust")
                    || latestEntry.contains("Power surge")) {
                soundEffects.play(SoundEffects.Effect.ALERT);
            }
        }

        previousStatus = currentStatus;
        previousLogSize = currentLogSize;
    }

    private void synchronizeTimer(boolean running) {
        if (running && !simulationTimer.isRunning()) {
            simulationTimer.start();
        } else if (!running && simulationTimer.isRunning()) {
            simulationTimer.stop();
        }
    }

    private static void styleTelemetryLabel(JLabel label, Color textColor) {
        label.setOpaque(true);
        label.setBackground(CARD_DARK);
        label.setForeground(textColor);
        label.setFont(new Font("Monospaced", Font.BOLD, 12));
        label.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
    }

    private static JLabel createResourceTitleLabel(String title) {
        JLabel label = new JLabel(title);
        label.setForeground(TEXT_MUTED);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setBorder(new EmptyBorder(0, 4, 0, 4));
        return label;
    }

    private static Color colorForStatus(MissionPort.Status status) {
        if (status == null) {
            return TEXT_PRIMARY;
        }
        return switch (status) {
            case READY, SUCCESS -> ACCENT_GREEN;
            case RUNNING -> ACCENT_CYAN;
            case PAUSED -> ACCENT_AMBER;
            case FAILED, CONFIG_ERROR -> ACCENT_RED;
        };
    }

    private static Color colorForResource(int value, Color normalColor) {
        if (value <= 20) {
            return ACCENT_RED;
        }
        if (value <= 45) {
            return ACCENT_AMBER;
        }
        return normalColor;
    }

    private static final class Console3DButton extends JButton {
        private final Color topColor;
        private final Color bottomColor;
        private final Color glowColor;

        Console3DButton(String text, Color topColor, Color bottomColor, Color glowColor) {
            super(text);
            this.topColor = topColor;
            this.bottomColor = bottomColor;
            this.glowColor = glowColor;

            setFont(new Font("SansSerif", Font.BOLD, 12));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(5, 16, 7, 16));
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension base = super.getPreferredSize();
            return new Dimension(Math.max(base.width + 14, 96), Math.max(base.height + 2, 30));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                boolean enabled = isEnabled();
                boolean pressed = enabled && getModel().isPressed();
                boolean hover = enabled && getModel().isRollover();

                int shadowDepth = pressed ? 1 : 3;
                int bodyTop = pressed ? 2 : 0;
                int bodyH = Math.max(10, h - shadowDepth - bodyTop);

                // Drop shadow beneath the 3D button
                g2.setColor(new Color(0, 0, 0, 120));
                g2.fillRoundRect(1, bodyTop + shadowDepth, w - 2, bodyH, 8, 8);

                Color c1 = !enabled ? new Color(24, 32, 45) : (hover ? topColor.brighter() : topColor);
                Color c2 = !enabled ? new Color(16, 22, 32) : (hover ? bottomColor.brighter() : bottomColor);

                GradientPaint gradient = new GradientPaint(0, bodyTop, c1, 0, bodyTop + bodyH, c2);
                g2.setPaint(gradient);
                g2.fillRoundRect(0, bodyTop, w - 1, bodyH, 8, 8);

                // Top specular bevel highlight
                if (enabled && !pressed) {
                    g2.setColor(new Color(255, 255, 255, hover ? 75 : 42));
                    g2.drawLine(4, bodyTop + 1, w - 5, bodyTop + 1);
                }

                // Outer frame
                Color border = !enabled
                        ? new Color(40, 54, 72)
                        : (hover ? glowColor : glowColor.darker());
                g2.setColor(border);
                g2.setStroke(new BasicStroke(hover ? 1.5f : 1.0f));
                g2.drawRoundRect(0, bodyTop, w - 1, bodyH, 8, 8);

                // Centered label with subtle press shift
                FontMetrics fm = g2.getFontMetrics(getFont());
                String text = getText();
                int tx = (w - fm.stringWidth(text)) / 2 + (pressed ? 1 : 0);
                int ty = bodyTop + (bodyH - fm.getHeight()) / 2 + fm.getAscent() + (pressed ? 1 : 0);

                if (enabled) {
                    g2.setColor(new Color(0, 0, 0, 150));
                    g2.drawString(text, tx, ty + 1);
                }
                g2.setColor(enabled ? TEXT_PRIMARY : TEXT_MUTED);
                g2.drawString(text, tx, ty);
            } finally {
                g2.dispose();
            }
        }
    }

    private static final class ConsoleMeterBar extends JComponent {
        private final int min;
        private final int max;
        private int value;
        private String displayText = "0 / 100";
        private Color accentColor;

        ConsoleMeterBar(int min, int max, Color accentColor) {
            this.min = min;
            this.max = max;
            this.value = max;
            this.accentColor = accentColor;
            setPreferredSize(new Dimension(160, 24));
        }

        void setValue(int value) {
            this.value = Math.max(min, Math.min(max, value));
            repaint();
        }

        void setDisplayText(String displayText) {
            this.displayText = displayText;
            repaint();
        }

        void setAccentColor(Color accentColor) {
            this.accentColor = accentColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Recessed dark track
                g2.setColor(new Color(11, 17, 27));
                g2.fillRoundRect(0, 0, w - 1, h - 1, 7, 7);

                // Inner top shadow for recessed look
                g2.setColor(new Color(0, 0, 0, 130));
                g2.drawLine(3, 1, w - 4, 1);

                double ratio = (max > min) ? (double) (value - min) / (double) (max - min) : 0.0;
                int fillW = (int) Math.round((w - 4) * Math.max(0.0, Math.min(1.0, ratio)));
                if (fillW > 0) {
                    GradientPaint barGrad = new GradientPaint(
                            0, 2, accentColor.brighter(),
                            0, h - 2, accentColor.darker()
                    );
                    g2.setPaint(barGrad);
                    g2.fillRoundRect(2, 2, Math.max(6, fillW), h - 4, 5, 5);

                    // Gloss strip across upper half of bar
                    g2.setColor(new Color(255, 255, 255, 55));
                    g2.fillRoundRect(2, 2, Math.max(6, fillW), (h - 4) / 2, 5, 5);
                }

                // Frame border
                g2.setColor(BORDER_SUBTLE);
                g2.setStroke(new BasicStroke(1.0f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 7, 7);

                // Centered value text
                g2.setFont(new Font("Monospaced", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(displayText)) / 2;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();

                g2.setColor(new Color(0, 0, 0, 180));
                g2.drawString(displayText, tx + 1, ty + 1);
                g2.setColor(TEXT_PRIMARY);
                g2.drawString(displayText, tx, ty);
            } finally {
                g2.dispose();
            }
        }
    }
}