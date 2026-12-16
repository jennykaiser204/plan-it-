package de.htw_berlin.plan_it;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/events")
    public ResponseEntity<List<EventDTO>> getAllEvents() {

        List<EventDTO> events = eventService.getAllEvents();

        return ResponseEntity.ok(events);
    }

    //neues Ereignis in der Datenbank speichern
    @PostMapping("/events")
    public ResponseEntity<EventDTO> createEvent(@RequestBody EventDTO daten) {
        return ResponseEntity.ok(eventService.createEvent(daten));
    }

    //bestehendes Ereignis in der Datenbank ändern
    @PutMapping("/events/{id}")
    public ResponseEntity<EventDTO> updateEvent(@PathVariable Long id, @RequestBody EventDTO daten) {
        return ResponseEntity.ok(eventService.updateEvent(id, daten));
    }

}
