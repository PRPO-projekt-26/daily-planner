package si.skupina7.cdi.exceptions;

public class InvalidReminderException extends RuntimeException {
    public InvalidReminderException() {
        super("Invalid reminder");
    }
}
