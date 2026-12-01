package orbitdesk;

import model.FlightLog;
import model.LogEntry;
import model.MissionConfig;
import model.MissionState;
import model.ReportFrame;
import persistence.MissionConfigLoader;
import service.MissionService;
import ui.FlightMapPanel;

import javax.swing.*;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MissionServiceAdapter missionAdapter;
            String startupError = null;

            try {
                MissionConfig config = new MissionConfigLoader().loadDefault();
                MissionState state = new MissionState(
                        config.getStartPosition(),
                        config.getTargetPosition(),
                        config.getInitialEnergy(),
                        config.getInitialOxygen(),
                        config.getEvents()
                );
                missionAdapter = new MissionServiceAdapter(new MissionService(state));
            } catch (Exception ex) {
                startupError = ex.getMessage();
                missionAdapter = MissionServiceAdapter.configError(startupError);
            }

            final MissionServiceAdapter mission = missionAdapter;

            FlightMapPanel flightMapPanel = new FlightMapPanel();
            JPanel cockpitScene = new CockpitScene(flightMapPanel, mission);
            ReportFrame reportFrame = new ReportFrame();

            Runnable refreshReport = () -> {
                MissionPort.Snapshot snap = mission.snapshot();
                flightMapPanel.updatePositions(snap.x(), snap.y(), snap.targetX(), snap.targetY());

                FlightLog log = new FlightLog();
                for (String line : snap.log()) {
                    log.add(0, line);
                }

                reportFrame.updateReport(
                        snap.status().name(),
                        snap.seconds(),
                        "(" + snap.x() + ", " + snap.y() + ")",
                        snap.energy(),
                        snap.oxygen(),
                        log
                );
            };

            CockpitFrame cockpit = new CockpitFrame(
                    mission,
                    cockpitScene,
                    reportFrame,
                    refreshReport
            );
            cockpit.setVisible(true);

            if (startupError != null) {
                JOptionPane.showMessageDialog(
                        cockpit,
                        "Failed to load mission configuration:\n" + startupError,
                        "Configuration Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}