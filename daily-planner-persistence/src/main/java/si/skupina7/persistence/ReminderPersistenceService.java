package si.skupina7.persistence;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.skupina7.persistence.model.Reminder;


@ApplicationScoped
public class ReminderPersistenceService {

    @Inject
    ReminderDao dao;

    public Reminder save(Reminder reminder) {
        return dao.save(reminder);
    }

    public boolean delete(String id) {
        return dao.delete(id);
    }

    public List<Reminder> findAllDueAtBefore(OffsetDateTime dueBefore) {
        return dao.findAllDueAtBefore(dueBefore);
    }

    public List<Reminder> findAll() {
        return dao.findAll();
    }

    public Optional<Reminder> update(String reminderId, UnaryOperator<Reminder> updateFunction) {
        return dao.update(reminderId, updateFunction);
    }
}
