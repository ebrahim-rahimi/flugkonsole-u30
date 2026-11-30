package model;

import java.util.ArrayList;
import java.util.List;

//Jeder Eintrag hat Zeit+Text
// Diese klasse speichert alle Ereignisse

public class FlightLog {
    private List<String> eintraege = new ArrayList<>();

    //Neue Eintrag zum Log hinzufügen
    public void add(int zeit, String text) {
        String eintrag = "Zeit" +zeit+ ": "+ text;
        eintraege.add(eintrag);
        System.out.println(eintrag);
    }

    //Alle Einträge für das Berichtsfenster und TXT-Export geben
    public List<String> getEintraege() {return eintraege;}

    //wenn eine neue Mission beginnt, leeren der Log
    public void clear(){eintraege.clear();}
}
