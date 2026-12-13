package si.skupina7.persistence;

import java.time.OffsetDateTime;
import java.util.function.UnaryOperator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import org.mockito.junit.jupiter.MockitoExtension;

import si.skupina7.persistence.model.Reminder;


@ExtendWith(MockitoExtension.class)
public class ReminderPersistenceServiceTest {

    @Mock
    ReminderDao dao;

    @InjectMocks
    ReminderPersistenceService service;


    private final OffsetDateTime TIME = OffsetDateTime.parse("2023-01-01T12:00:00Z");
    private final Reminder REMINDER = new Reminder("1", "Test reminder", TIME, null);

    @Test
    void  testSaveUsesInjectedDao() {
        service.save(REMINDER);
        verify(dao).save(REMINDER);
    }

    @Test
    void testDeleteUsesInjectedDao() {
        service.delete("1");
        verify(dao).delete("1");
    }

    @Test
    void testFindAllUsesInjectedDao() {
        service.findAll();
        verify(dao).findAll();
    }

    @Test
    void testFindByIdUsesInjectedDao() {
        service.findAllDueAtBefore(TIME);
        verify(dao).findAllDueAtBefore(TIME);
    }

    @Test
     void updateUsesInjectedDao() {
        UnaryOperator<Reminder> change = r -> r;      // a function that changes nothing
        service.update("1", change);
        verify(dao).update("1", change);  // same id and same function
    }
}
