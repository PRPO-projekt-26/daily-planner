package si.skupina7.persistence.jpa;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;



// Uses Panache and Hibernate to perform operations against PostgreSQL.
@ApplicationScoped
public class ReminderPanacheRepository implements PanacheRepositoryBase<ReminderEntity, String> {}


/*
it allowes us to use

// Save an entity
repository.persist(reminderEntity);

// Find by ID
ReminderEntity reminder = repository.findById(id);

// Get all entities
List<ReminderEntity> reminders = repository.listAll();

// Delete by ID
boolean deleted = repository.deleteById(id);
 */