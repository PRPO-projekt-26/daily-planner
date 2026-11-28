package si.skupina7.cdi.exceptions;

public class ReminderNotFoundException extends RuntimeException {
    public ReminderNotFoundException(String reminderId) {
        super("Reminder not found with ID: " + reminderId);
    }
}