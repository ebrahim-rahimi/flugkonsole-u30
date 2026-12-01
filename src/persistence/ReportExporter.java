package persistence;

import model.FlightLog;

import java.io.FileWriter;
import java.io.IOException;

//Diese klasse exportiert den bericht als txt datei
public class ReportExporter {

    public void exportToTxt (String dateiName, String status, int zeit, String position, int energie, int sauerstoff, FlightLog log)
    { try (FileWriter writer = new FileWriter(dateiName)){

        writer.write ("Flight Report\n");
        writer.write ("Status: " +status+ "\n");
        writer.write ("Zeit: " +zeit+ "\n");
        writer.write ("Endposition: " +position+ "\n");
        writer.write ("Energie: " +energie+ "\n");
        writer.write ("Sauerstoff: " +sauerstoff+ "\n");
        writer.write ("\nErreignisse: \n");

        //Alle log einträge in die datei schreiben
        for (String eintrag: log.getEintraege()){writer.write (eintrag+ "\n");}

        System.out.println("TXT-Export fertig: " +dateiName);}

    //Fehler beim schreiben zeigen
    catch (IOException e){

        System.out.println("Fehler beim Export: "+ e.getMessage());}
    }
}
