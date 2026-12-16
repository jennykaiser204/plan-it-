package de.htw_berlin.plan_it;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

// Braucht eine Datenbank: SPRING_DATASOURCE_URL / _USERNAME / _PASSWORD setzen.
// @Transactional: alles, was der Test einträgt, wird danach wieder zurückgenommen.
@SpringBootTest
@Transactional
class EventServiceDatabaseTests {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EventService service;

    @Test
    void loadsDatabaseFieldsWithoutShiftingLocalTimes() {
        // SQL-Literale stellen sicher, dass bereits gespeicherte lokale Zeiten
        // auch beim Lesen durch Hibernate unverändert bleiben.
        Long lectureId = jdbc.queryForObject("""
                INSERT INTO ereignis (typ, name, modul, lehrperson, beginn, ende, raum, ganztaegig, wiederholung, erinnerung)
                VALUES ('veranstaltung', 'Testvorlesung', 'Testmodul', 'Testperson',
                        TIMESTAMP '2026-12-11 09:45', TIMESTAMP '2026-12-11 11:15', 'T 001', false, 'woechentlich', 'keine')
                RETURNING id
                """, Long.class);
        Long deadlineId = jdbc.queryForObject("""
                INSERT INTO ereignis (typ, name, faellig_am, status, ganztaegig, wiederholung, erinnerung)
                VALUES ('deadline', 'Testabgabe', TIMESTAMP '2026-12-13 23:59', 'in-arbeit', false, 'nie', '1tag')
                RETURNING id
                """, Long.class);

        var events = service.getAllEvents();
        EventDTO lecture = events.stream()
                .filter(event -> lectureId.equals(event.getId())).findFirst().orElseThrow();
        assertThat(lecture.getTyp()).isEqualTo("veranstaltung");
        assertThat(lecture.getName()).isEqualTo("Testvorlesung");
        assertThat(lecture.getModul()).isEqualTo("Testmodul");
        assertThat(lecture.getLehrperson()).isEqualTo("Testperson");
        assertThat(lecture.getRaum()).isEqualTo("T 001");
        assertThat(lecture.getWiederholung()).isEqualTo("woechentlich");
        assertThat(lecture.getBeginn()).isEqualTo(LocalDateTime.of(2026, 12, 11, 9, 45));
        assertThat(lecture.getEnde()).isEqualTo(LocalDateTime.of(2026, 12, 11, 11, 15));
        assertThat(lecture.getFaelligAm()).isNull();

        EventDTO deadline = events.stream()
                .filter(event -> deadlineId.equals(event.getId())).findFirst().orElseThrow();
        assertThat(deadline.getFaelligAm()).isEqualTo(LocalDateTime.of(2026, 12, 13, 23, 59));
        assertThat(deadline.getStatus()).isEqualTo("in-arbeit");
        assertThat(deadline.getErinnerung()).isEqualTo("1tag");
        assertThat(deadline.getBeginn()).isNull();
        assertThat(deadline.getEnde()).isNull();
    }

    @Test
    void createsAndUpdatesEvents() {
        EventDTO neu = new EventDTO();
        neu.setTyp("klausur");
        neu.setName("  Probeklausur  ");
        neu.setModul("Statistik");
        neu.setLehrperson("Prof. Test");
        neu.setBeginn(LocalDateTime.of(2027, 1, 20, 10, 0));
        neu.setEnde(LocalDateTime.of(2027, 1, 20, 12, 0));
        neu.setRaum("");

        EventDTO gespeichert = service.createEvent(neu);
        assertThat(gespeichert.getId()).isNotNull();
        assertThat(gespeichert.getName()).isEqualTo("Probeklausur");    // Leerzeichen entfernt
        assertThat(gespeichert.getRaum()).isNull();                       // leerer Text → null
        assertThat(gespeichert.getWiederholung()).isEqualTo("nie");       // Standardwert
        assertThat(gespeichert.getGanztaegig()).isFalse();

        gespeichert.setName("Probeklausur (verschoben)");
        gespeichert.setBeginn(LocalDateTime.of(2027, 1, 21, 10, 0));
        gespeichert.setEnde(LocalDateTime.of(2027, 1, 21, 12, 0));
        EventDTO geaendert = service.updateEvent(gespeichert.getId(), gespeichert);

        assertThat(geaendert.getId()).isEqualTo(gespeichert.getId());
        assertThat(geaendert.getName()).isEqualTo("Probeklausur (verschoben)");
        assertThat(geaendert.getBeginn()).isEqualTo(LocalDateTime.of(2027, 1, 21, 10, 0));
        assertThat(geaendert.getLehrperson()).isEqualTo("Prof. Test");
    }
}
