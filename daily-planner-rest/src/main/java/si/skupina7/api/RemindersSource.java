package si.skupina7.api;

import java.time.OffsetDateTime;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.skupina7.api.model.Reminder;
import si.skupina7.api.model.ReminderList;
import si.skupina7.api.model.ReminderPatchRequest;
import si.skupina7.api.model.ReminderRequest;
import si.skupina7.cdi.RemindersService;

@ApplicationScoped
public class RemindersSource implements RemindersApi {
    

 private final RemindersService service;

    @Inject 
    RemindersSource(RemindersService reminderService) {
        this.service = reminderService;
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
        System.out.println("This method is called when creating a new reminder!");
    return to_DTO(service.createReminder(to_Domain(reminderRequest)));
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
        System.out.println("This method is called when deleting a reminder!");
        service.deleteReminder(reminderId);
    }



     /**
     * Retrieves a list of all the existing reminders that have to be sent out as push notifications
     *
     * @param dueBefore Retrieves only the reminders that are due before the specified date and time
     * @return Reminders retrieved successfully
     */
    @Override
    public ReminderList getAllReminders(OffsetDateTime dueBefore) {
        System.out.println("This method is called when retrieving all reminders that are due before the specified date and time!");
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
        System.out.println("This method is called when retrieving ALL reminders belonging to the user!");
        return to_DTO(service.getPersonReminders());
    }



    /**
     * Updates the sentAt parameter in reminders. Is called after the push notification of the reminder with the reminderId has been sent
     *
     * @param reminderId Unique ID of the reminder
     * @return Reminder updated successfully
     * @return Reminder not found
     */
    @Override 
    public void patchReminders(String reminderId) {
        System.out.println("This method is called when updating the sentAt parameter of a reminder!");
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
        System.out.println("This method is called when updating the content and dueAt parameters of a reminder!");
        return to_DTO(service.patchRemindersUser(reminderId, to_Domain(reminderPatchRequest)));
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
    
    
    private static Reminder to_DTO(si.skupina7.cdi.model.Reminder reminder){
        return new Reminder(reminder.id(), reminder.content(), reminder.dueAt(), reminder.sentAt());
    }
    
    private static ReminderList to_DTO(si.skupina7.cdi.model.ReminderList reminderList) {
        ReminderList list = new ReminderList();
        list.setReminders(reminderList.reminders().stream().map(RemindersSource::to_DTO).toList());
        return list;
    }
}