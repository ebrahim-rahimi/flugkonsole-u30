package persistence;

import model.FlightLog;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ReportExporter {

    public boolean exportToTxt(String fileName, String status, int elapsedSeconds,
                               String position, int energy, int oxygen, FlightLog log) {
        Path outputPath = Path.of(fileName);
        try {
            if (outputPath.getParent() != null) {
                Files.createDirectories(outputPath.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
                writer.write("Flight Report");
                writer.newLine();
                writer.write("Status: " + status);
                writer.newLine();
                writer.write("Time: " + elapsedSeconds + "s");
                writer.newLine();
                writer.write("End Position: " + position);
                writer.newLine();
                writer.write("Energy: " + energy);
                writer.newLine();
                writer.write("Oxygen: " + oxygen);
                writer.newLine();
                writer.newLine();
                writer.write("Events:");
                writer.newLine();

                if (log != null) {
                    for (String entry : log.getEintraege()) {
                        writer.write(entry);
                        writer.newLine();
                    }
                }
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error exporting TXT report: " + e.getMessage());
            return false;
        }
    }
}