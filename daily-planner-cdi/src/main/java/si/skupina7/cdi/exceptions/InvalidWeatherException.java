package si.skupina7.cdi.exceptions;

public class InvalidWeatherException extends RuntimeException {
    public InvalidWeatherException() {
        super("The city parameter cannot be empty.");
    }
}
