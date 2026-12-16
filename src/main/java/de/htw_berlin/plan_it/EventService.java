package de.htw_berlin.plan_it;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

    private final ObjectProvider<EventRepository> repositories;

    public EventService(ObjectProvider<EventRepository> repositories) {
        this.repositories = repositories;
    }

    public List<EventDTO> getAllEvents() {
        EventRepository repository = repositories.getIfAvailable();
        // Das bestehende Render-Demoprofil deaktiviert die Datenbank.
        if (repository == null) {
            return getDemoEvents();
        }

        return repository.findAll(Sort.by("id")).stream()
                .map(this::toDTO)
                .toList();
    }

        //neues Ereignis anlegen
        public EventDTO createEvent(EventDTO daten) {
            EventEntity entity = new EventEntity();
            uebernehmen(daten, entity);
            return toDTO(repositories.getObject().save(entity));   // save → INSERT, Datenbank vergibt die id
        }

        //Ereignis bearbeiten
        public EventDTO updateEvent(Long id, EventDTO daten) {
            EventRepository repository = repositories.getObject();
            EventEntity entity = repository.findById(id).orElseThrow();   // vorhandenes Ereignis holen
            uebernehmen(daten, entity);
            return toDTO(repository.save(entity));                         // save → UPDATE
        }

        //Felder vom DTO ins Entity kopieren
        private void uebernehmen(EventDTO d, EventEntity e) {
            e.setTitle(d.getTitle());
            e.setModule(d.getModule());
            e.setProfessor(d.getProfessor());
            e.setStart(d.getStart());
            e.setEnd(d.getEnd());
            e.setDeadline(d.getDeadline());
            e.setRoom(d.getRoom());
            e.setStatus(d.getStatus());
        }

    private EventDTO toDTO(EventEntity entity) {
        EventDTO dto = new EventDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setModule(entity.getModule());
        dto.setProfessor(entity.getProfessor());
        dto.setStart(entity.getStart());
        dto.setEnd(entity.getEnd());
        dto.setDeadline(entity.getDeadline());
        dto.setRoom(entity.getRoom());
        dto.setStatus(entity.getStatus());
        return dto;
    }

    private List<EventDTO> getDemoEvents() {

        EventDTO event1 = new EventDTO();
        event1.setId(1L);
        event1.setTitle("Webtechnologien");
        event1.setStart((LocalDateTime.of(2026, 10, 12, 9, 45)));
        event1.setEnd((LocalDateTime.of(2026, 10, 12, 11, 15)));
        event1.setProfessor("Arif Widder");
        event1.setModule("Webtechnologien");
        event1.setRoom("A 029");

        EventDTO event2 = new EventDTO();
        event2.setId(2L);
        event2.setTitle("Milestone 1");
        event2.setProfessor("Nasaltev");
        event2.setModule("Webtechnologien");
        event2.setDeadline((LocalDateTime.of(2026, 10, 18, 23, 59)));

        EventDTO event3 = new EventDTO();
        event3.setId(3L);
        event3.setTitle("Webtech Klausur");
        event3.setProfessor("Arif Widder");
        event3.setRoom("A 029");
        event3.setModule("Webtechnologien");
        event3.setStart((LocalDateTime.of(2027, 2, 18, 10, 0)));
        event3.setEnd((LocalDateTime.of(2027, 2, 18, 12, 0)));

        return List.of(event1, event2, event3);

    }
}
