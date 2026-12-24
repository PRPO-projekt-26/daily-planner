package si.skupina7.cdi;

import java.time.OffsetDateTime;
import java.util.List;

import si.skupina7.cdi.model.ReminderPatchRequest;
import si.skupina7.cdi.model.ReminderRequest;
import si.skupina7.persistence.model.Reminder;

// getAllReminders and patchReminders are SYSTEM operations (notifications) and have no user.
public interface ReminderService {

    Reminder createReminder(String userId, ReminderRequest reminderRequest);

    void deleteReminder(String userId, String reminderId);

    List<Reminder> getAllReminders(OffsetDateTime dueBefore);

    List<Reminder> getPersonReminders(String userId);

    Reminder patchReminders(String reminderId);

    Reminder patchRemindersUser(String userId, String reminderId, ReminderPatchRequest reminderPatchRequest);
}

