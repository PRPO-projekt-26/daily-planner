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

    @Override
    @Transactional
    public Reminder save(Reminder reminder) {
        repo.persist(ReminderEntity.fromReminder(reminder));
        return reminder;
    }

    @Override
    @Transactional
    public boolean delete(String id) {
        return repo.deleteById(id);
    }

    @Override
    @Transactional
    public List<Reminder> findAllDueAtBefore(OffsetDateTime dueBefore) {
    
    if (dueBefore == null) {
        return findAll();
    }

    List<ReminderEntity> entities = repo.listAll();   // retrieves all reminder entities from the database
    List<Reminder> reminders = new ArrayList<>();

    for (ReminderEntity entity : entities) {
        if (entity.getDueAt().isBefore(dueBefore)) {
            reminders.add(entity.toReminder());
        }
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
