package si.skupina7.cdi.exceptions;

public class GoogleCalendarException extends RuntimeException {
    public GoogleCalendarException(String message, Throwable cause) {
        super(message, cause);
    }
}
