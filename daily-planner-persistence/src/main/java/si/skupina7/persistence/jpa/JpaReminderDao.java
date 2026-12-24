package si.skupina7.persistence.jpa;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import si.skupina7.persistence.ReminderDao;
import si.skupina7.persistence.model.Reminder;

@ApplicationScoped
public class JpaReminderDao implements ReminderDao {

    @Inject
    ReminderPanacheRepository repo;

    // =====================================================================
    // operations for ONE user
    // The ownership check lives here, in the lowest layer, so no caller can forget it:
    // a reminder that belongs to somebody else looks exactly like a reminder that does not exist.
    // =====================================================================

    @Override
    @Transactional
    public Reminder save(String userId, Reminder reminder) {
        repo.persist(ReminderEntity.fromReminder(userId, reminder));
        return reminder;
    }

    @Override
    @Transactional
    public boolean deleteForUser(String userId, String reminderId) {
        ReminderEntity entity = repo.findById(reminderId);
        if (entity == null || !userId.equals(entity.userId)) {
            return false;
        }
        repo.delete(entity);
        return true;
    }

    @Override
    @Transactional
    public List<Reminder> findAllForUser(String userId) {

        List<ReminderEntity> entityList  = repo.list("userId = ?1", userId);
        List<Reminder> reminders = new ArrayList<>();
        for (ReminderEntity entity : entityList) {
            reminders.add(entity.toReminder());
        }
        return reminders;
    }

    @Override
    @Transactional
    public Optional<Reminder> updateForUser(String userId, String reminderId, UnaryOperator<Reminder> updateFunction) {

        ReminderEntity entity = repo.findById(reminderId);
        if (entity == null || !userId.equals(entity.userId)) {
            return Optional.empty();
        }
        Reminder updatedReminder = updateFunction.apply(entity.toReminder());

        entity.content = updatedReminder.content();
        entity.dueAt = updatedReminder.dueAt();
        entity.sentAt = updatedReminder.sentAt();

        return Optional.of(updatedReminder);
    }


    // =====================================================================
    // system operations: all users
    // =====================================================================

    @Override
    @Transactional
    public List<Reminder> findAllDueAtBefore(OffsetDateTime dueBefore) {
        if (dueBefore == null) {
            return findAll();
        }

        List<ReminderEntity> entities = repo.list("dueAt < ?1", dueBefore);
        List<Reminder> reminders = new ArrayList<>();

        for (ReminderEntity entity : entities) {
            reminders.add(entity.toReminder());
        }

        return reminders;
    }

    // ReminderEntity --> Reminder!!!
    @Override
    @Transactional
    public List<Reminder> findAll() {
        List<ReminderEntity> entities = repo.listAll();
        List<Reminder> reminders = new ArrayList<>();

        for (ReminderEntity entity : entities) {
            reminders.add(entity.toReminder());
        }

        return reminders;
    }

    @Override
    @Transactional
    public Optional<Reminder> update(String reminderId, UnaryOperator<Reminder> updateFunction) {

        // return reminder entity from the database by id, if it exists
        ReminderEntity entity = repo.findById(reminderId);
        if (entity == null) {
            return Optional.empty();
        }

        // When findById() retrieves an entity inside a transaction, Hibernate starts managing that entity.
        // When we change its fields, Hibernate detects those changes and writes them to the database when the transaction commits.
        // because of that, we don't need to call repo.persist(entity) again after updating the fields!

        // if it exists, apply the update function to the reminder entity and persist the changes
        Reminder updatedReminder = updateFunction.apply(entity.toReminder());

        // we dont check if this parameters are null, since this is job for the service layer
        // we just update the entity with the new values, and `persist` it to the database  (update old entity with the new values)
        entity.content = updatedReminder.content();
        entity.dueAt = updatedReminder.dueAt();
        entity.sentAt = updatedReminder.sentAt();

        return Optional.of(updatedReminder);
    }
}
