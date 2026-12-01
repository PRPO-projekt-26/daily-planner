package si.skupina7.cdi;
import java.time.OffsetDateTime;

import si.skupina7.cdi.model.Reminder;
import si.skupina7.cdi.model.ReminderList;
import si.skupina7.cdi.model.ReminderPatchRequest;
import si.skupina7.cdi.model.ReminderRequest;


public interface RemindersService {
    
    Reminder createReminder(ReminderRequest reminderRequest);

    void deleteReminder(String reminderId);

    ReminderList getAllReminders(OffsetDateTime dueBefore);

    ReminderList getPersonReminders();

    Reminder patchReminders(String reminderId);

    Reminder patchRemindersUser(String reminderId, ReminderPatchRequest reminderPatchRequest);
}
