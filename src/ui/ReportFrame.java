package ui;

import model.FlightLog;
import persistence.ReportExporter;

import javax.swing.*;
import java.awt.*;

public class ReportFrame extends JFrame {

    private final JLabel statusLabel;
    private final JTextArea logArea;
    private final ReportExporter exporter = new ReportExporter();

    private String currentStatus = "READY";
    private int currentSeconds = 0;
    private String currentPosition = "(1, 2)";
    private int currentEnergy = 100;
    private int currentOxygen = 100;
    private FlightLog currentLog = new FlightLog();

    public ReportFrame() {
        setTitle("Flight Report");
        setSize(520, 420);
        setLayout(new BorderLayout(8, 8));

        statusLabel = new JLabel(formatStatusLine());
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));
        add(statusLabel, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        JButton exportButton = new JButton("Export TXT Report");
        exportButton.addActionListener(e -> exportReport());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(exportButton);
        add(bottomPanel, BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    public void updateReport(String status, int elapsedSeconds, String position,
                             int energy, int oxygen, FlightLog log) {
        this.currentStatus = status;
        this.currentSeconds = elapsedSeconds;
        this.currentPosition = position;
        this.currentEnergy = energy;
        this.currentOxygen = oxygen;
        this.currentLog = log != null ? log : new FlightLog();

        statusLabel.setText(formatStatusLine());

        logArea.setText("");
        for (String entry : this.currentLog.getEintraege()) {
            logArea.append(entry + "\n");
        }
    }

    private void exportReport() {
        String targetFile = "reports/flight-report.txt";
        boolean ok = exporter.exportToTxt(
                targetFile,
                currentStatus,
                currentSeconds,
                currentPosition,
                currentEnergy,
                currentOxygen,
                currentLog
        );
        if (ok) {
            JOptionPane.showMessageDialog(
                    this,
                    "Report exported to " + targetFile,
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to export flight report.",
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String formatStatusLine() {
        return "Status: " + currentStatus
                + " | Time: " + currentSeconds + "s"
                + " | Position: " + currentPosition
                + " | Energy: " + currentEnergy
                + " | Oxygen: " + currentOxygen;
    }
}