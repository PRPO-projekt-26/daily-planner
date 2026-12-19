package si.skupina7.persistence.jpa;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import si.skupina7.persistence.model.Reminder;

@Entity
@Table(name = "reminder")
public class ReminderEntity {

    @Id
    String id;

    @Column(name ="content")
    String content;
    @Column(name ="due_at")
    OffsetDateTime dueAt;
    @Column(name ="sent_at")
    OffsetDateTime sentAt;
    // Google "sub" of the owner.
    @Column(name ="user_id")
    String userId;


    static ReminderEntity fromReminder(String userId, Reminder reminder) {
        ReminderEntity entity = new ReminderEntity();
        entity.userId = userId;
        entity.id = reminder.id();
        entity.content = reminder.content();
        entity.dueAt = reminder.dueAt();
        entity.sentAt = reminder.sentAt();
        return entity;
    }

    Reminder toReminder() {
        return new Reminder(id, content, dueAt, sentAt);
    }


    public OffsetDateTime getDueAt() {
        return dueAt;
    }
}


// ======================================================================
// we wont implement ReminderListEntity, because
// ReminderList is constructed when the service returns data
// so we dont need to persist it in the database, we will just persist the reminders!!
// ======================================================================

// ======================================================================
// also we wont implement ReminderPatchRequestEntity and ReminderRequestEntity, because
// they are just used for the REST API(when creating/updating/.. reminder), and we dont need to persist them in the database!
// ======================================================================