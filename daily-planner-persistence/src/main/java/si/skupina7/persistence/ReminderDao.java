package si.skupina7.persistence;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

import si.skupina7.persistence.model.Reminder;

// Defines what persistence operations are available, without specifying how they work.
public interface ReminderDao {

    Reminder save(Reminder reminder);

    boolean delete(String id);

    List<Reminder> findAllDueAtBefore(OffsetDateTime dueBefore);
    
    List<Reminder> findAll();

    Optional<Reminder> update(String reminderId, UnaryOperator<Reminder> updateFunction);
}
