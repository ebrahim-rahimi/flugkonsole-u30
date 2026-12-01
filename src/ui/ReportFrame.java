package ui;

import model.FlightLog;

import javax.swing.*;
import java.awt.*;

//Diese Fenster ist 2Fenster neben dem Cockpit & zeigt den letzten Status & das ganze Log.
//Vererbung
public class ReportFrame extends JFrame {

    private JLabel statusLable;
    private JTextArea logArea;

    public ReportFrame(){
        setTitle("Flight Report");
        setSize(400,400);
        setLayout(new BorderLayout());

        //oben:aktuelle status der mission
        statusLable = new JLabel("Status: RUNNING | Zeit: 0 | Position: (1,2) | Energie: 100 | Sauerstoff: 100");
        add(statusLable, BorderLayout.NORTH);

        //Alle log einträge in der Mitte
        logArea = new JTextArea();
        logArea.setEditable(false);
        add(new JScrollPane(logArea), BorderLayout.CENTER);

    //cockpit bleibt auf aber nur diese fenster schließen
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    //status & log aktuaisieren(von paket1&4 aufgerufen)
    public void updateReport(String status, int zeit, String position, int energie, int sauerstoff, FlightLog log){

        statusLable.setText("Status: " +status+ "|Zeit: " +zeit+ "|Position: " +position+ "|Energie: " +energie+ "|Sauerstoff: " + sauerstoff);

        logArea.setText("");
        for (String eintrag : log.getEintraege()){
        logArea.append(eintrag+ "\n");}
    }
}
