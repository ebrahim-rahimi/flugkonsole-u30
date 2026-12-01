package orbitdesk;

import javax.swing.*;
import java.awt.*;

public final class CockpitFrame extends JFrame {

    private final MissionPort mission;
    private final JPanel flightMap;
    private final JFrame reportFrame;
    private final Runnable refreshReport;

    private final JLabel timeLabel = new JLabel();
    private final JLabel positionLabel = new JLabel();
    private final JLabel targetLabel = new JLabel();
    private final JLabel statusLabel = new JLabel();

    private final JProgressBar energyBar = new JProgressBar(0, 100);
    private final JProgressBar oxygenBar = new JProgressBar(0, 100);

    private final JTextArea logArea = new JTextArea();

    private final JButton startButton = new JButton("Start");
    private final JButton pauseButton = new JButton("Pause");
    private final JButton restartButton = new JButton("Restart");

    private final JButton upButton = new JButton("Up");
    private final JButton downButton = new JButton("Down");
    private final JButton leftButton = new JButton("Left");
    private final JButton rightButton = new JButton("Right");

    private final JButton reserveButton =
            new JButton("Emergency reserve");

    private final JButton dockButton = new JButton("Dock");
    private final JButton reportButton = new JButton("Flight report");

    private final Timer simulationTimer;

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
        setMinimumSize(new Dimension(850, 650));
        setLocationRelativeTo(null);
    }

    private void buildWindow() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );
        setContentPane(root);

        energyBar.setStringPainted(true);
        oxygenBar.setStringPainted(true);

        JPanel information = new JPanel(
                new GridLayout(2, 4, 12, 8)
        );

        information.add(timeLabel);
        information.add(positionLabel);
        information.add(targetLabel);
        information.add(statusLabel);

        information.add(new JLabel("Energy"));
        information.add(energyBar);
        information.add(new JLabel("Oxygen"));
        information.add(oxygenBar);

        root.add(information, BorderLayout.NORTH);

        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        JScrollPane logScrollPane = new JScrollPane(logArea);
        logScrollPane.setBorder(
                BorderFactory.createTitledBorder("Flight log")
        );

        JSplitPane center = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                flightMap,
                logScrollPane
        );

        center.setResizeWeight(0.75);
        center.setPreferredSize(new Dimension(850, 450));

        root.add(center, BorderLayout.CENTER);
        root.add(createControls(), BorderLayout.SOUTH);

        // Closing the report must not close the cockpit.
        reportFrame.setDefaultCloseOperation(
                WindowConstants.HIDE_ON_CLOSE
        );
    }

    private JPanel createControls() {
        JPanel controls = new JPanel(new BorderLayout(10, 10));

        JPanel missionControls = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        missionControls.add(startButton);
        missionControls.add(pauseButton);
        missionControls.add(restartButton);
        missionControls.add(reportButton);

        JPanel directions = new JPanel(
                new GridLayout(2, 3, 5, 5)
        );

        directions.add(new JLabel());
        directions.add(upButton);
        directions.add(new JLabel());
        directions.add(leftButton);
        directions.add(downButton);
        directions.add(rightButton);

        JPanel actions = new JPanel(new FlowLayout());
        actions.add(reserveButton);
        actions.add(dockButton);

        controls.add(missionControls, BorderLayout.NORTH);
        controls.add(directions, BorderLayout.CENTER);
        controls.add(actions, BorderLayout.SOUTH);

        return controls;
    }

    private void connectActions() {
        startButton.addActionListener(event ->
                perform(mission::start)
        );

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

        upButton.addActionListener(event ->
                perform(() -> mission.move(MissionPort.Direction.UP))
        );

        downButton.addActionListener(event ->
                perform(() -> mission.move(MissionPort.Direction.DOWN))
        );

        leftButton.addActionListener(event ->
                perform(() -> mission.move(MissionPort.Direction.LEFT))
        );

        rightButton.addActionListener(event ->
                perform(() -> mission.move(MissionPort.Direction.RIGHT))
        );

        reserveButton.addActionListener(event ->
                perform(mission::useReserve)
        );

        dockButton.addActionListener(event ->
                perform(mission::dock)
        );

        reportButton.addActionListener(event -> {
            refreshReport.run();
            reportFrame.setVisible(true);
            reportFrame.toFront();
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

        energyBar.setValue(state.energy());
        energyBar.setString(state.energy() + " / 100");

        oxygenBar.setValue(state.oxygen());
        oxygenBar.setString(state.oxygen() + " / 100");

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

        synchronizeTimer(running);

        flightMap.repaint();
        refreshReport.run();
    }

    private void synchronizeTimer(boolean running) {
        if (running && !simulationTimer.isRunning()) {
            simulationTimer.start();
        } else if (!running && simulationTimer.isRunning()) {
            simulationTimer.stop();
        }
    }
}