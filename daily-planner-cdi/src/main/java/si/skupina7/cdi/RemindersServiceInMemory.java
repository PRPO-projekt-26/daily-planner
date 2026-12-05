package si.skupina7.cdi;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.skupina7.cdi.exceptions.InvalidReminderException;
import si.skupina7.cdi.exceptions.ReminderNotFoundException;
import si.skupina7.cdi.model.Reminder;
import si.skupina7.cdi.model.ReminderList;
import si.skupina7.cdi.model.ReminderPatchRequest;
import si.skupina7.cdi.model.ReminderRequest;


@ApplicationScoped
public class RemindersServiceInMemory implements RemindersService {
    

    @Inject 
    RemindersRepository repo;

    // TODO: this is a temporary solution until we implement user management, so we will assume that the user always exists

/**
* Creates a reminder belonging to the user.
 *
 * @param reminderRequest 
 * @return Reminder created successfully
 * @return Invalid reminder data
 * @return User not found
 */
    @Override 
    public Reminder createReminder(ReminderRequest reminderRequest) {

        // err 400 invalid data: 
        if (reminderRequest == null|| reminderRequest.content() == null || reminderRequest.dueAt() == null) {
            throw new InvalidReminderException();
        }


        Reminder reminder = new Reminder(
            UUID.randomUUID().toString(),
            reminderRequest.content(),
            reminderRequest.dueAt(),
            null
        );

        return repo.save(reminder);
    }


     /**
     * Deletes a reminder using its unique id
     *
     * @param reminderId Unique ID of the reminder
     * @return Reminder deleted successfully
     * @return Reminder not found
     */
    @Override 
    public void deleteReminder(String reminderId) {
        if(!repo.deleteById(reminderId)) {
            throw new ReminderNotFoundException(reminderId);
        }
    }


    /**
     * Retrieves a list of all the existing reminders that have to be sent out as push notifications
     *
     * @param dueBefore Retrieves only the reminders that are due before the specified date and time
     * @return Reminders retrieved successfully
     */
    @Override
    public ReminderList getAllReminders(OffsetDateTime dueBefore) {
        List<Reminder> filteredReminders = new ArrayList<>();

        for (Reminder r : repo.findAllDueBefore(dueBefore)){
            if(r.sentAt() == null) {
                filteredReminders.add(r);
            }
        }
        filteredReminders.sort((a,b)-> a.dueAt().compareTo(b.dueAt()));
        
        return new ReminderList(filteredReminders);
    }


    /**
     * Returns ALL reminders belonging to the user. Even the ones that have already been sent out as push notifications!
     *
     * @return Person's reminders retrieved successfully
     * @return User not found
     */
    @Override
    public ReminderList getPersonReminders() {
        List<Reminder> allReminders = repo.findAll();
        allReminders.sort((a,b)-> a.dueAt().compareTo(b.dueAt()));
        
        // 404 user not found:

        return new ReminderList(allReminders);
    }


    /**
     * Updates the sentAt parameter in reminders. Is called after the push notification of the reminder with the reminderId has been sent
     *
     * @param reminderId Unique ID of the reminder
     * @return Reminder updated successfully
     * @return Reminder not found
     */
    @Override 
    public Reminder patchReminders(String reminderId) {
       
        // if reminder with the given id does not exist, throw 404
        Reminder old = repo.findById(reminderId)
            .orElseThrow(() -> new ReminderNotFoundException(reminderId));

        Reminder updated = new Reminder(
            old.id(),
            old.content(),
            old.dueAt(),
            OffsetDateTime.now()
        );

        // if reminder we wanted to update was deleted in the meantime, throw 404
        if(!repo.update(updated)) {
            throw new ReminderNotFoundException(reminderId);
        }
        return updated;
    }


    /**
     * Updates the reminder using its unique id. Only the content and dueAt parameters can be updated.
     *
     * @param reminderId Unique ID of the reminder
     * @param reminderPatchRequest 
     * @return Reminder updated successfully
     * @return Invalid reminder data
     * @return Reminder not found
     */
    @Override
    public Reminder patchRemindersUser(String reminderId, ReminderPatchRequest reminderPatchRequest) {
        if (reminderPatchRequest == null) {
                    throw new InvalidReminderException();
        }

        Reminder old = repo.findById(reminderId)
            .orElseThrow(() -> new ReminderNotFoundException(reminderId));


        String newContent = reminderPatchRequest.content() != null ? reminderPatchRequest.content() : old.content();
        OffsetDateTime newDueAt = reminderPatchRequest.dueAt() != null ? reminderPatchRequest.dueAt() : old.dueAt();
        OffsetDateTime newSentAt = null;

        Reminder updated = new Reminder(
            old.id(),
            newContent,
            newDueAt,
            newSentAt
        );

        if(!repo.update(updated)) {
            throw new ReminderNotFoundException(reminderId);
        }
        return updated;
    }
}
