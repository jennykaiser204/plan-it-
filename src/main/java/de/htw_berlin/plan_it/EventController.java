package de.htw_berlin.plan_it;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "${app.cors.allowed-origins}")   // gilt für alle Methoden unten (GET, POST, PUT)
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    // Alle Ereignisse laden
    @GetMapping("/events")
    public ResponseEntity<List<EventDTO>> getAllEvents() {
        return ResponseEntity.ok(eventService.getAllEvents());
    }

    // Neues Ereignis speichern – Antwort enthält das gespeicherte Ereignis mit neuer id
    @PostMapping("/events")
    public ResponseEntity<EventDTO> createEvent(@RequestBody EventDTO daten) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.createEvent(daten));
    }

    // Bestehendes Ereignis ändern
    @PutMapping("/events/{id}")
    public ResponseEntity<EventDTO> updateEvent(@PathVariable Long id, @RequestBody EventDTO daten) {
        return ResponseEntity.ok(eventService.updateEvent(id, daten));
    }
}
