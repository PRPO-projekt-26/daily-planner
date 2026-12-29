package si.skupina7.cdi;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.skupina7.cdi.exceptions.InvalidReminderException;
import si.skupina7.cdi.exceptions.ReminderNotFoundException;
import si.skupina7.cdi.model.ReminderPatchRequest;
import si.skupina7.cdi.model.ReminderRequest;
import si.skupina7.persistence.ReminderPersistenceService;
import si.skupina7.persistence.model.Reminder; // this is the only object that we store in the database, all other objects are DTOs that are used for communication with the outside world


@ApplicationScoped
public class ReminderServiceImpl implements ReminderService {


    @Inject
    ReminderPersistenceService persistenceService;
    @Inject
    UserService userService;
    /**
     * Creates a reminder belonging to the user.
     *
     * @param reminderRequest
     * @return Reminder created successfully
     * @return Invalid reminder data
     * @return User not found
     */
    @Override
    public Reminder createReminder(String userId, ReminderRequest reminderRequest) {

        // err 400 invalid data:
        if (reminderRequest == null || reminderRequest.content() == null || reminderRequest.dueAt() == null) {
            throw new InvalidReminderException();
        }

        // The "content" column is VARCHAR(255), so longer text would fail when saved
        if (reminderRequest.content().length() > 255) {
            throw new InvalidReminderException();
        }
        // throws UserNotFoundErr if given user doesnt exists
        userService.getUser(userId);
        Reminder reminder = new Reminder(
                UUID.randomUUID().toString(),
                reminderRequest.content(),
                reminderRequest.dueAt(),
                null
        );

        return persistenceService.save(userId, reminder);
    }


    /**
     * Deletes a reminder using its unique id
     *
     * @param reminderId Unique ID of the reminder
     * @return Reminder deleted successfully
     * @return Reminder not found
     */
    @Override
    public void deleteReminder(String userId, String reminderId) {
        // also false when the reminder belongs to another user -> 404, so ids of other people's reminders are not revealed
        if(!persistenceService.deleteForUser(userId, reminderId)) {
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
    public List<Reminder> getAllReminders(OffsetDateTime dueBefore) {
        List<Reminder> filteredReminders = new ArrayList<>();

        for (Reminder r : persistenceService.findAllDueAtBefore(dueBefore)){
            if(r.sentAt() == null) {
                filteredReminders.add(r);
            }
        }
        filteredReminders.sort((a,b)-> a.dueAt().compareTo(b.dueAt()));

        return filteredReminders;
    }


    /**
     * Returns ALL reminders belonging to the user. Even the ones that have already been sent out as push notifications!
     *
     * @return Person's reminders retrieved successfully
     * @return User not found
     */
    @Override
    public List<Reminder> getPersonReminders(String userId) {
        userService.getUser(userId);
        List<Reminder> allReminders = persistenceService.findAllForUser(userId);
        allReminders.sort((a,b)-> a.dueAt().compareTo(b.dueAt()));

        return allReminders;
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
        return persistenceService.update(reminderId, old -> new Reminder(
                        old.id(), old.content(), old.dueAt(), OffsetDateTime.now()))
                .orElseThrow(() -> new ReminderNotFoundException(reminderId));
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
    public Reminder patchRemindersUser(String userId, String reminderId, ReminderPatchRequest request) {
        if (request == null) {
            throw new InvalidReminderException();
        }

        // Content is optional in a patch, so check the length only if it was provided.
        if (request.content() != null && request.content().length() > 255) {
            throw new InvalidReminderException();
        }
    userService.getUser(userId);
        return persistenceService.updateForUser(userId, reminderId, old -> new Reminder(
                        old.id(),
                        request.content() != null ? request.content() : old.content(),
                        request.dueAt() != null ? request.dueAt() : old.dueAt(),
                        null))
                .orElseThrow(() -> new ReminderNotFoundException(reminderId));
    }
}

