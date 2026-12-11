package de.htw_berlin.plan_it;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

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
                INSERT INTO event_entity (title, module, professor, start, "end", room)
                VALUES ('Testvorlesung', 'Testmodul', 'Testperson',
                        TIMESTAMP '2026-12-11 09:45', TIMESTAMP '2026-12-11 11:15', 'T 001')
                RETURNING id
                """, Long.class);
        Long deadlineId = jdbc.queryForObject("""
                INSERT INTO event_entity (title, deadline, status)
                VALUES ('Testabgabe', TIMESTAMP '2026-12-13 23:59', 'in-progress')
                RETURNING id
                """, Long.class);

        var events = service.getAllEvents();
        EventDTO lecture = events.stream()
                .filter(event -> lectureId.equals(event.getId())).findFirst().orElseThrow();
        assertThat(lecture.getTitle()).isEqualTo("Testvorlesung");
        assertThat(lecture.getModule()).isEqualTo("Testmodul");
        assertThat(lecture.getProfessor()).isEqualTo("Testperson");
        assertThat(lecture.getRoom()).isEqualTo("T 001");
        assertThat(lecture.getStart()).isEqualTo(LocalDateTime.of(2026, 12, 11, 9, 45));
        assertThat(lecture.getEnd()).isEqualTo(LocalDateTime.of(2026, 12, 11, 11, 15));
        assertThat(lecture.getDeadline()).isNull();

        EventDTO deadline = events.stream()
                .filter(event -> deadlineId.equals(event.getId())).findFirst().orElseThrow();
        assertThat(deadline.getDeadline()).isEqualTo(LocalDateTime.of(2026, 12, 13, 23, 59));
        assertThat(deadline.getStatus()).isEqualTo("in-progress");
        assertThat(deadline.getStart()).isNull();
        assertThat(deadline.getEnd()).isNull();
    }
}
