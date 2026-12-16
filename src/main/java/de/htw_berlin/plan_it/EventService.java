package de.htw_berlin.plan_it;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class EventService {

    private static final Set<String> TYPEN = Set.of("termin", "deadline", "klausur", "veranstaltung");

    private final ObjectProvider<EventRepository> repositories;

    public EventService(ObjectProvider<EventRepository> repositories) {
        this.repositories = repositories;
    }

    // ------------------------------------------------------------
    // Alle Ereignisse laden (GET /api/v1/events)
    // ------------------------------------------------------------
    public List<EventDTO> getAllEvents() {
        EventRepository repository = repositories.getIfAvailable();
        // Ohne Datenbank (z. B. Profil "render" mit abgeschalteter Datenbank): Beispieldaten
        if (repository == null) {
            return getDemoEvents();
        }

        return repository.findAll(Sort.by("id")).stream()
                .map(this::toDTO)
                .toList();
    }

    // ------------------------------------------------------------
    // Neues Ereignis speichern (POST /api/v1/events)
    // ------------------------------------------------------------
    public EventDTO createEvent(EventDTO daten) {
        pruefen(daten);
        EventEntity entity = new EventEntity();
        uebernehmen(daten, entity);
        return toDTO(repository().save(entity));
    }

    // ------------------------------------------------------------
    // Bestehendes Ereignis ändern (PUT /api/v1/events/{id})
    // ------------------------------------------------------------
    public EventDTO updateEvent(Long id, EventDTO daten) {
        pruefen(daten);
        EventEntity entity = repository().findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ereignis " + id + " gibt es nicht"));
        uebernehmen(daten, entity);
        return toDTO(repository().save(entity));
    }


    // ------------------------------------------------------------
    // Hilfsmethoden
    // ------------------------------------------------------------

    private EventRepository repository() {
        EventRepository repository = repositories.getIfAvailable();
        if (repository == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Keine Datenbank verbunden");
        }
        return repository;
    }

    // Prüft die wichtigsten Regeln – das Frontend prüft schon vorher, das hier ist die Absicherung
    private void pruefen(EventDTO daten) {
        if (daten.getName() == null || daten.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name fehlt");
        }
        if (daten.getTyp() == null || !TYPEN.contains(daten.getTyp())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unbekannter Typ: " + daten.getTyp());
        }
        if ("deadline".equals(daten.getTyp())) {
            if (daten.getFaelligAm() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fälligkeit fehlt");
            }
        } else {
            if (daten.getBeginn() == null || daten.getEnde() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Beginn oder Ende fehlt");
            }
            if (daten.getEnde().isBefore(daten.getBeginn())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ende liegt vor dem Beginn");
            }
        }
    }

    // DTO (vom Frontend) → Entity (Datenbank)
    private void uebernehmen(EventDTO daten, EventEntity entity) {
        entity.setTyp(daten.getTyp());
        entity.setName(daten.getName().trim());
        entity.setBeschreibung(leerZuNull(daten.getBeschreibung()));
        entity.setGanztaegig(Boolean.TRUE.equals(daten.getGanztaegig()));
        entity.setBeginn(daten.getBeginn());
        entity.setEnde(daten.getEnde());
        entity.setFaelligAm(daten.getFaelligAm());
        entity.setStatus(daten.getStatus());
        entity.setWiederholung(daten.getWiederholung() != null ? daten.getWiederholung() : "nie");
        entity.setErinnerung(daten.getErinnerung() != null ? daten.getErinnerung() : "keine");
        entity.setRaum(leerZuNull(daten.getRaum()));
        entity.setModul(leerZuNull(daten.getModul()));
        entity.setLehrperson(leerZuNull(daten.getLehrperson()));
    }

    // Entity (Datenbank) → DTO (ans Frontend)
    private EventDTO toDTO(EventEntity entity) {
        EventDTO dto = new EventDTO();
        dto.setId(entity.getId());
        dto.setTyp(entity.getTyp());
        dto.setName(entity.getName());
        dto.setBeschreibung(entity.getBeschreibung());
        dto.setGanztaegig(entity.isGanztaegig());
        dto.setBeginn(entity.getBeginn());
        dto.setEnde(entity.getEnde());
        dto.setFaelligAm(entity.getFaelligAm());
        dto.setStatus(entity.getStatus());
        dto.setWiederholung(entity.getWiederholung());
        dto.setErinnerung(entity.getErinnerung());
        dto.setRaum(entity.getRaum());
        dto.setModul(entity.getModul());
        dto.setLehrperson(entity.getLehrperson());
        return dto;
    }

    private static String leerZuNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }

    // Beispieldaten, falls keine Datenbank verbunden ist
    private List<EventDTO> getDemoEvents() {
        EventDTO event1 = new EventDTO();
        event1.setId(1L);
        event1.setTyp("veranstaltung");
        event1.setName("Webtechnologien");
        event1.setGanztaegig(false);
        event1.setBeginn(LocalDateTime.of(2026, 10, 12, 9, 45));
        event1.setEnde(LocalDateTime.of(2026, 10, 12, 11, 15));
        event1.setWiederholung("woechentlich");
        event1.setErinnerung("keine");
        event1.setLehrperson("Arif Widder");
        event1.setModul("Webtechnologien");
        event1.setRaum("A 029");

        EventDTO event2 = new EventDTO();
        event2.setId(2L);
        event2.setTyp("deadline");
        event2.setName("Milestone 1");
        event2.setGanztaegig(false);
        event2.setLehrperson("Nasaltev");
        event2.setModul("Webtechnologien");
        event2.setFaelligAm(LocalDateTime.of(2026, 10, 18, 23, 59));
        event2.setStatus("offen");
        event2.setWiederholung("nie");
        event2.setErinnerung("keine");

        EventDTO event3 = new EventDTO();
        event3.setId(3L);
        event3.setTyp("klausur");
        event3.setName("Webtech Klausur");
        event3.setGanztaegig(false);
        event3.setLehrperson("Arif Widder");
        event3.setRaum("A 029");
        event3.setModul("Webtechnologien");
        event3.setBeginn(LocalDateTime.of(2027, 2, 18, 10, 0));
        event3.setEnde(LocalDateTime.of(2027, 2, 18, 12, 0));
        event3.setWiederholung("nie");
        event3.setErinnerung("keine");

        return List.of(event1, event2, event3);
    }
}
