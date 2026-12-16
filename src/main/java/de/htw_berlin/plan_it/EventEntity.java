package de.htw_berlin.plan_it;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Ein Ereignis im Kalender – eine Zeile in der Datenbank-Tabelle "ereignis".
 * Die Felder entsprechen genau dem Datenmodell des Frontends.
 */
@Entity
@Table(name = "ereignis")
public class EventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // termin, deadline, klausur, veranstaltung
    @Column(nullable = false, length = 20)
    private String typ;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String beschreibung;

    // nur bei typ = termin
    @Column(nullable = false)
    private boolean ganztaegig;

    // termin, klausur, veranstaltung
    private LocalDateTime beginn;
    private LocalDateTime ende;

    // nur deadline (Spalte in der Datenbank: faellig_am)
    private LocalDateTime faelligAm;

    // nur deadline: offen, in-arbeit, erledigt
    @Column(length = 20)
    private String status;

    // nie, taeglich, woechentlich, zweiwoechentlich, monatlich
    @Column(nullable = false, length = 20)
    private String wiederholung = "nie";

    // keine, 5min, 15min, 30min, 1std, 1tag, 1woche
    @Column(nullable = false, length = 20)
    private String erinnerung = "keine";

    private String raum;
    private String modul;

    // deadline, klausur, veranstaltung
    private String lehrperson;

    public EventEntity() {}

    public Long getId() { return id; }
    public String getTyp() { return typ; }
    public String getName() { return name; }
    public String getBeschreibung() { return beschreibung; }
    public boolean isGanztaegig() { return ganztaegig; }
    public LocalDateTime getBeginn() { return beginn; }
    public LocalDateTime getEnde() { return ende; }
    public LocalDateTime getFaelligAm() { return faelligAm; }
    public String getStatus() { return status; }
    public String getWiederholung() { return wiederholung; }
    public String getErinnerung() { return erinnerung; }
    public String getRaum() { return raum; }
    public String getModul() { return modul; }
    public String getLehrperson() { return lehrperson; }

    public void setTyp(String typ) { this.typ = typ; }
    public void setName(String name) { this.name = name; }
    public void setBeschreibung(String beschreibung) { this.beschreibung = beschreibung; }
    public void setGanztaegig(boolean ganztaegig) { this.ganztaegig = ganztaegig; }
    public void setBeginn(LocalDateTime beginn) { this.beginn = beginn; }
    public void setEnde(LocalDateTime ende) { this.ende = ende; }
    public void setFaelligAm(LocalDateTime faelligAm) { this.faelligAm = faelligAm; }
    public void setStatus(String status) { this.status = status; }
    public void setWiederholung(String wiederholung) { this.wiederholung = wiederholung; }
    public void setErinnerung(String erinnerung) { this.erinnerung = erinnerung; }
    public void setRaum(String raum) { this.raum = raum; }
    public void setModul(String modul) { this.modul = modul; }
    public void setLehrperson(String lehrperson) { this.lehrperson = lehrperson; }
}
