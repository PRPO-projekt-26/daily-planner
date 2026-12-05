package si.skupina7.cdi;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.enterprise.context.ApplicationScoped;
import si.skupina7.cdi.model.Reminder;

@ApplicationScoped 
class RemindersRepository {
    private final Map<String, Reminder> reminders = new ConcurrentHashMap<>();

    /**
     * Saves a reminder to the repository.
     * @param reminder the reminder to save
     * @return the saved reminder
     */
    Reminder save(Reminder reminder) {
        reminders.put(reminder.id(), reminder);
        return reminder;
    }

    /**
     * Deletes a reminder by its ID.
     * @param id the ID of the reminder to delete
     * @return true if the reminder was deleted, false if it was not found
     */
    boolean deleteById(String id) {
        return reminders.remove(id) != null;
    }
    

    /**
     * Returns all reminders that are due before the specified date and time if the reminder has not been sent yet.
     * @param dueBefore is optional
     * @return a list of reminders that are due before the specified date and time
     * 
     * !!! "Already sent reminders shouldn't be sent again" is a business rule, and business rules belong in the service layer.
     */
    List<Reminder> findAllDueBefore(OffsetDateTime dueBefore) {
        // if dueBefore is null, return all reminders
        if (dueBefore == null) {
            return findAll();   
        }
        List<Reminder> dueReminders = new ArrayList<>();
        for (Reminder r : reminders.values()){
            if(r.dueAt().isBefore(dueBefore))
                dueReminders.add(r);
        }
        return dueReminders;
    }


    /**
     * Returns all reminders
     */
    List<Reminder> findAll() {
        return new ArrayList<>(reminders.values());
    }
    

    /**
     * Returns all reminders for the specified user.
     * @param userId the ID of the user
     * @return a list of reminders for the user
     */
    // TODO: when user management is added, add findByUserId(String userId)
    // and use it in getPersonReminders() instead of findAll() to retrieve only the reminders belonging to the user.


    /**
     * Updates a reminder in the repository.
     * @param reminder the reminder to update
     * @return true if the reminder was updated, false if it was not found
     */    
    boolean update(Reminder reminder) {
        return reminders.replace(reminder.id(), reminder) != null;
    }
    
    /**
     * Finds a reminder by its ID.
     * @param id the ID of the reminder to find
     * @return an Optional containing the found reminder, or empty if not found
     */
    Optional<Reminder> findById(String id) {
        return Optional.ofNullable(reminders.get(id));
    }
}
/*

public interface RemindersService {
    
    Reminder createReminder(ReminderRequest reminderRequest);

    void deleteReminder(String reminderId);

    ReminderList getAllReminders(OffsetDateTime dueBefore);

    ReminderList getPersonReminders();

    Reminder patchReminders(String reminderId);

    Reminder patchRemindersUser(String reminderId, ReminderPatchRequest reminderPatchRequest);
}
 */