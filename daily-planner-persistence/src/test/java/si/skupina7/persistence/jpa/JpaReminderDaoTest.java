package si.skupina7.persistence.jpa;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import si.skupina7.persistence.model.Reminder;


@ExtendWith(MockitoExtension.class)
public class JpaReminderDaoTest {

    private final OffsetDateTime TIME = OffsetDateTime.parse("2024-06-01T12:00:00Z");
    private final Reminder REMINDER = new Reminder("1", "Test reminder", TIME,null);
    private static final String USER = "user-1";

    @Mock
    ReminderPanacheRepository repo;

    @InjectMocks
    JpaReminderDao dao;


    @Test
    void testSave() {
        Reminder savedReminder = dao.save(USER,REMINDER);

        // prepare a "captor" for an argument of type ReminderEntity
        ArgumentCaptor<ReminderEntity> entity = ArgumentCaptor.forClass(ReminderEntity.class);
        verify(repo).persist(entity.capture());                 // persist was called once; keep its argument
        assertEquals(REMINDER, entity.getValue().toReminder()); // the entity holds the correct data
        assertEquals(REMINDER, savedReminder);                  // save returns the given reminder
    }

    //these functions were changed and will be removed or updated later
    /*
    @Test
    void testDelete() {
        // mock: deleting id "1" succeeds
        when(repo.deleteById("1")).thenReturn(true);

        // the DAO must pass that true through
        assertTrue(dao.delete("1"));
    }

     */

    @Test
    void testFindAll() {
        // mock: the repository returns a list with one reminder
        when(repo.listAll()).thenReturn(List.of(ReminderEntity.fromReminder(USER,REMINDER)));

        // the DAO converts it back to a Reminder
        assertEquals(List.of(REMINDER), dao.findAll());
    }

    @Test
    void testFindAllDueAtBefore() {
        when(repo.list("dueAt < ?1", TIME))
                .thenReturn(List.of(ReminderEntity.fromReminder(USER,REMINDER)));

        assertEquals(List.of(REMINDER), dao.findAllDueAtBefore(TIME));
}

    @Test
    void testUpdate() {
        // the existing record
        ReminderEntity entity = ReminderEntity.fromReminder(USER,REMINDER);
        // mock: finding id "1" returns the entity
        when(repo.findById("1")).thenReturn(entity);      

        // new values: different content and a due time one day later
        Reminder updatedReminder = new Reminder("1", "Updated reminder", TIME.plusDays(1), null);

        // r -> updatedReminder: a function that replaces the old reminder r with the new one
        assertEquals(Optional.of(updatedReminder), dao.update("1", r -> updatedReminder));
        
        // the entity fields really changed
        assertEquals(updatedReminder, entity.toReminder());
    }
}
