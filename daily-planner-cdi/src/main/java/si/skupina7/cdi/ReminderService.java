package si.skupina7.cdi;

import java.time.OffsetDateTime;
import java.util.List;

import si.skupina7.cdi.model.ReminderPatchRequest;
import si.skupina7.cdi.model.ReminderRequest;
import si.skupina7.persistence.model.Reminder;


public interface ReminderService {
    
    Reminder createReminder(ReminderRequest reminderRequest);

    void deleteReminder(String reminderId);

    List<Reminder> getAllReminders(OffsetDateTime dueBefore);

    List<Reminder> getPersonReminders();

    Reminder patchReminders(String reminderId);

    Reminder patchRemindersUser(String reminderId, ReminderPatchRequest reminderPatchRequest);
}

