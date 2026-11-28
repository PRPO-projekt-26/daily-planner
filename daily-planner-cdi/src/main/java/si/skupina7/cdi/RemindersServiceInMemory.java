package si.skupina7.cdi;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.enterprise.context.ApplicationScoped;
import si.skupina7.cdi.exceptions.InvalidReminderException;
import si.skupina7.cdi.exceptions.ReminderNotFoundException;
import si.skupina7.cdi.model.Reminder;
import si.skupina7.cdi.model.ReminderList;
import si.skupina7.cdi.model.ReminderPatchRequest;
import si.skupina7.cdi.model.ReminderRequest;


@ApplicationScoped
public class RemindersServiceInMemory implements RemindersService {
    

    // mock base {id, reminder}
    private final Map<String, Reminder> reminders = new ConcurrentHashMap<>();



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

        // 404 user not found:
        // because there is no user management implemented, we will assume that user always exists
        // TODO: when user management is implemented, add this check if the user exists in the database
        // if (!userExists(reminderRequest.getUserId())) {
        //     throw new NotFoundException("User not found");
        // }

        Reminder reminder = new Reminder(
            UUID.randomUUID().toString(),
            reminderRequest.content(),
            reminderRequest.dueAt(),
            null
        );

        reminders.put(reminder.id(), reminder);
        return reminder;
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
        // ATOMIC OPERATION:
        // reminders.remove(reminderId) is a single atomic operation 
        // on a ConcurrentHashMap and returns the removed value, 
        // or null if the key wasn’t there.
        if (reminders.remove(reminderId) == null) {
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

        for (Reminder r : reminders.values()){
            if(r.sentAt() == null && (dueBefore == null || r.dueAt().isBefore(dueBefore))){
                filteredReminders.add(r);
            }
        }
        filteredReminders.sort((a,b)-> a.dueAt().compareTo(b.dueAt()));

        // Create a ReminderList object and set the filtered reminders
        ReminderList reminderList = new ReminderList(filteredReminders);
        return reminderList;
    }

    /**
     * Returns ALL reminders belonging to the user. Even the ones that have already been sent out as push notifications.!
     *
     * @return Person's reminders retrieved successfully
     * @return User not found
     */
    @Override
    public ReminderList getPersonReminders() {
        
        // 404 user not found:
        // because there is no user management implemented, we will assume that user always exists
        // TODO: when user management is implemented, add this check if the user exists in the database
        // if (!userExists(reminderRequest.getUserId())) {
        //     throw new NotFoundException("User not found");
        // }
        
        List<Reminder> all = new ArrayList<>(reminders.values());
        all.sort((a,b)-> a.dueAt().compareTo(b.dueAt()));

        ReminderList list = new ReminderList(all);
        return list;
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
        System.out.println("This method is called when updating the sentAt parameter of a reminder!");
       
        // ATOMIC OPERATION:
        // computeIfPresent runs atomically per key, so concurrent updates can't interleave!!
        // computeIfPresent will only update the reminder if it is present in the map, otherwise it will return null
        //example of use:     capitalCities.computeIfPresent("England", (k, v) -> v + "(" + k + ")");
        Reminder updatedReminder = reminders.computeIfPresent(reminderId, (id, reminder) -> {
            return new Reminder(        // cuz record is immutable, we need to create a new instance of the reminder with the updated sentAt parameter
            reminder.id(),
            reminder.content(),
            reminder.dueAt(),
            OffsetDateTime.now()
            );
        });
        if (updatedReminder == null) {
            throw new ReminderNotFoundException(reminderId);

        }
        return updatedReminder;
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

        // ATOMIC OPERATION:
        Reminder updatedReminder = reminders.computeIfPresent(reminderId, (id, reminder) -> {
            if (reminderPatchRequest.content() != null) {
                return new Reminder(
                    reminder.id(),
                    reminderPatchRequest.content(),
                    reminder.dueAt(),
                    reminder.sentAt()
                );
            }

            OffsetDateTime newSentAt = reminder.sentAt();
            OffsetDateTime newDueAt = reminderPatchRequest.dueAt();
            if (newDueAt != null) {    
                if (!newDueAt.isEqual(reminder.dueAt())){    // isEqual compares the instant (ignores offset differences) for example: 2026-11-12T16:30:00+01:00 isEqual to 2026-11-12T15:30:00Z
                   newDueAt = reminderPatchRequest.dueAt();
                    newSentAt = null;                     // new reminder has been set, so the sentAt parameter should be reset to null, indicating that the push notification has not been sent yet
                }
            }
            return new Reminder(
                reminder.id(),
                reminder.content(),
                newDueAt,
                newSentAt
            );
        });
        if (updatedReminder == null) {
                throw new ReminderNotFoundException(reminderId);
        }
        return updatedReminder;
    }
}
