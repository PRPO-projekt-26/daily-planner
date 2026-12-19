package si.skupina7.persistence;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

import si.skupina7.persistence.model.Reminder;

// Defines what persistence operations are available, without specifying how they work.
public interface ReminderDao {

    // USER OPERATIONS

    Reminder save(String userId, Reminder reminder);

    // false if the reminder does not exist or belongs to somebody else
    boolean deleteForUser(String userId, String reminderId);

    List<Reminder> findAllForUser(String userId);

    // empty if the reminder does not exist or belongs to somebody else
    Optional<Reminder> updateForUser(String userId, String reminderId, UnaryOperator<Reminder> updateFunction);


    // SYSTEM OPERATIONS
    List<Reminder> findAllDueAtBefore(OffsetDateTime dueBefore);

    List<Reminder> findAll();

    Optional<Reminder> update(String reminderId, UnaryOperator<Reminder> updateFunction);
}
