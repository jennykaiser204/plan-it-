package de.htw_berlin.plan_it;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * Ein Ereignis, so wie es als JSON zwischen Frontend und Backend verschickt wird.
 * Die Feldnamen sind genau die des Frontends (name, beginn, faelligAm …).
 *
 * Datum + Uhrzeit immer im Format "2026-12-14T09:45" – genau so,
 * wie das Frontend sie aus den Formularfeldern zusammensetzt.
 */
public class EventDTO {

    private static final String FORMAT = "yyyy-MM-dd'T'HH:mm";

    private Long id;
    private String typ;
    private String name;
    private String beschreibung;
    private Boolean ganztaegig;

    @JsonFormat(pattern = FORMAT)
    private LocalDateTime beginn;

    @JsonFormat(pattern = FORMAT)
    private LocalDateTime ende;

    @JsonFormat(pattern = FORMAT)
    private LocalDateTime faelligAm;

    private String status;
    private String wiederholung;
    private String erinnerung;
    private String raum;
    private String modul;
    private String lehrperson;

    public Long getId() { return id; }
    public String getTyp() { return typ; }
    public String getName() { return name; }
    public String getBeschreibung() { return beschreibung; }
    public Boolean getGanztaegig() { return ganztaegig; }
    public LocalDateTime getBeginn() { return beginn; }
    public LocalDateTime getEnde() { return ende; }
    public LocalDateTime getFaelligAm() { return faelligAm; }
    public String getStatus() { return status; }
    public String getWiederholung() { return wiederholung; }
    public String getErinnerung() { return erinnerung; }
    public String getRaum() { return raum; }
    public String getModul() { return modul; }
    public String getLehrperson() { return lehrperson; }

    public void setId(Long id) { this.id = id; }
    public void setTyp(String typ) { this.typ = typ; }
    public void setName(String name) { this.name = name; }
    public void setBeschreibung(String beschreibung) { this.beschreibung = beschreibung; }
    public void setGanztaegig(Boolean ganztaegig) { this.ganztaegig = ganztaegig; }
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
