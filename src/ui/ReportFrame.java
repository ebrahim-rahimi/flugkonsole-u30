package ui;

import model.FlightLog;
import persistence.ReportExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class ReportFrame extends JFrame {

    private static final Color BG_DARK = new Color(13, 19, 28);
    private static final Color PANEL_DARK = new Color(22, 31, 45);
    private static final Color ACCENT_CYAN = new Color(0, 210, 255);
    private static final Color TEXT_PRIMARY = new Color(226, 236, 245);
    private static final Color BORDER_SUBTLE = new Color(51, 71, 96);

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
        setSize(560, 440);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG_DARK);

        statusLabel = new JLabel(formatStatusLine());
        statusLabel.setForeground(ACCENT_CYAN);
        statusLabel.setBackground(PANEL_DARK);
        statusLabel.setOpaque(true);
        statusLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));

        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.setBackground(BG_DARK);
        topWrapper.setBorder(new EmptyBorder(10, 10, 0, 10));
        topWrapper.add(statusLabel, BorderLayout.CENTER);
        add(topWrapper, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(PANEL_DARK);
        logArea.setForeground(TEXT_PRIMARY);
        logArea.setCaretColor(ACCENT_CYAN);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(0, 10, 0, 10),
                new LineBorder(BORDER_SUBTLE, 1, true)
        ));
        scrollPane.getViewport().setBackground(PANEL_DARK);
        add(scrollPane, BorderLayout.CENTER);

        JButton exportButton = new JButton("Export TXT Report");
        exportButton.setBackground(new Color(0, 145, 195));
        exportButton.setForeground(Color.WHITE);
        exportButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        exportButton.setFocusPainted(false);
        exportButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        exportButton.addActionListener(e -> exportReport());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        bottomPanel.setBackground(BG_DARK);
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
        logArea.setCaretPosition(0);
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