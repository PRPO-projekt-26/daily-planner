package si.skupina7.cdi.exceptions;

public class WeatherProviderException extends RuntimeException {
    public WeatherProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}