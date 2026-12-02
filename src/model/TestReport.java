package model;

import ui.ReportFrame;

public class TestReport {
    public static void main(String[] args){

        //flightlog bauen
        FlightLog log = new FlightLog();

        log.add(10,"Testflug: Berlin -> Muenchen");

        //reportframe öffnen
        ReportFrame frame = new ReportFrame();
        frame.setSize(600,400);
        frame.setVisible(true);

        //verbinden zusammen (Integration)
        frame.updateReport("RUNNING", 10, "(1,2)", 100, 90, log);
        System.out.println("Integration ok, Eintraege: " + log.getEintraege().size());
    }
}
