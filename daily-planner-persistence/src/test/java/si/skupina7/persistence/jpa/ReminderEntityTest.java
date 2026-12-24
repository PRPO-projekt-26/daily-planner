package si.skupina7.persistence.jpa;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

import si.skupina7.persistence.model.Reminder;

public class ReminderEntityTest {

    private final OffsetDateTime DUE_AT = OffsetDateTime.parse("2026-12-12T12:00:00Z");
    private static final String USER = "user-1";


    // Reminder -> ReminderEntity -> Reminder
    // we are testing if our conversion methods are working correctly
    // so that data is not lost or changed when we convert between the two types
    @Test
    void testroundTripConversion() {
        Reminder og = new Reminder("1", "Hello World", DUE_AT, DUE_AT.plusMinutes(42));

        Reminder result = ReminderEntity.fromReminder(USER,og).toReminder();

        // Assert that the original and the converted reminders are equal
        assertEquals(og, result);
    }


    // do unsent reminders have sentAt = null?
    @Test
    void testunsentReminderHasNullSentAt() {
        Reminder og = new Reminder("2", "Is sentAt still null?", DUE_AT, null);

        ReminderEntity entity = ReminderEntity.fromReminder(USER,og);

        assertNull(entity.toReminder().sentAt());
        assertEquals(DUE_AT, entity.getDueAt());
    }
}
