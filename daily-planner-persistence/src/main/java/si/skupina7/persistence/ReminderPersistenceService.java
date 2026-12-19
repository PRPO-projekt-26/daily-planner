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

    // user

    public Reminder save(String userId, Reminder reminder) {
        return dao.save(userId, reminder);
    }

    public boolean deleteForUser(String userId, String reminderId) {
        return dao.deleteForUser(userId, reminderId);
    }

    public List<Reminder> findAllForUser(String userId) {
        return dao.findAllForUser(userId);
    }

    public Optional<Reminder> updateForUser(String userId, String reminderId, UnaryOperator<Reminder> updateFunction) {
        return dao.updateForUser(userId, reminderId, updateFunction);
    }

    // system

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
