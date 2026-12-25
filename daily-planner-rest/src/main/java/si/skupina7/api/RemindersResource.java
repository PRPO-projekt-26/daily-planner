package si.skupina7.api;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.skupina7.api.model.Reminder;
import si.skupina7.api.model.ReminderList;
import si.skupina7.api.model.ReminderPatchRequest;
import si.skupina7.api.model.ReminderRequest;
import si.skupina7.cdi.ReminderService;


// Every endpoint needs a signed-in user. The two "system" endpoints below override this (see the notes there).
@ApplicationScoped
@Authenticated
public class RemindersResource implements RemindersApi {


    private final ReminderService service;
    private final CurrentUser currentUser;

    @Inject
    RemindersResource(ReminderService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }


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
        return to_DTO(service.createReminder(currentUser.id(), to_Domain(reminderRequest)));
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
        service.deleteReminder(currentUser.id(), reminderId);
    }


    /**
     * Retrieves a list of all the existing reminders that have to be sent out as push notifications
     *
     * @param dueBefore Retrieves only the reminders that are due before the specified date and time
     * @return Reminders retrieved successfully
     */
    // SYSTEM endpoint: returns the reminders of ALL users, so a normal signed-in user must not reach it.
    // Nobody has the "system" role yet, so it is closed until the notification sender gets its own credentials.
    @Override
    @RolesAllowed("system")
    public ReminderList getAllReminders(OffsetDateTime dueBefore) {
        return to_DTO(service.getAllReminders(dueBefore));
    }


    /**
     * Returns ALL reminders belonging to the user. Even the ones that have already been sent out as push notifications.!
     *
     * @return Person's reminders retrieved successfully
     * @return User not found
     */
    @Override
    public ReminderList getPersonReminders() {
        return to_DTO(service.getPersonReminders(currentUser.id()));
    }


    /**
     * Updates the sentAt parameter in reminders. Is called after the push notification of the reminder with the reminderId has been sent
     *
     * @param reminderId Unique ID of the reminder
     * @return Reminder updated successfully
     * @return Reminder not found
     */
    // SYSTEM endpoint, see getAllReminders
    @Override
    @RolesAllowed("system")
    public void patchReminders(String reminderId) {
        service.patchReminders(reminderId);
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
        return to_DTO(service.patchRemindersUser(currentUser.id(), reminderId, to_Domain(reminderPatchRequest)));
    }


    private static si.skupina7.cdi.model.ReminderRequest to_Domain(ReminderRequest reminderRequest) {
        if (reminderRequest == null) {
            return null; // the service throws InvalidReminderException -> 400
        }
        si.skupina7.cdi.model.ReminderRequest domainRequest =
                new si.skupina7.cdi.model.ReminderRequest(
                        reminderRequest.getContent(),
                        reminderRequest.getDueAt());
        return domainRequest;
    }


    private static si.skupina7.cdi.model.ReminderPatchRequest to_Domain(ReminderPatchRequest reminderPatchRequest) {
        if (reminderPatchRequest == null) {
            return null; // the service throws InvalidReminderException -> 400
        }
        si.skupina7.cdi.model.ReminderPatchRequest domainRequest =
                new si.skupina7.cdi.model.ReminderPatchRequest(
                        reminderPatchRequest.getContent(),
                        reminderPatchRequest.getDueAt());
        return domainRequest;
    }



    private static Reminder to_DTO(si.skupina7.persistence.model.Reminder reminder){
        return new Reminder(reminder.id(), reminder.content(), reminder.dueAt(), reminder.sentAt());
    }


    private static ReminderList to_DTO(List<si.skupina7.persistence.model.Reminder> reminderList) {

        ReminderList list = new ReminderList();
        List<si.skupina7.api.model.Reminder> reminders = new ArrayList<>();

        for (si.skupina7.persistence.model.Reminder r : reminderList) {
            reminders.add(to_DTO(r));
        }

        list.setReminders(reminders);
        return list;
    }
}