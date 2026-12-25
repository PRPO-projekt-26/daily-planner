package si.skupina7.api;



import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.skupina7.api.model.WeatherResponse;
import si.skupina7.cdi.WeatherService;
import si.skupina7.cdi.exceptions.CityNotFoundException;
import si.skupina7.cdi.exceptions.InvalidWeatherException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class WeatherResourceTest {

    @Mock
    WeatherService service;

    @InjectMocks
    WeatherResource source;

    private final si.skupina7.cdi.model.WeatherResponse response = new si.skupina7.cdi.model.WeatherResponse(
            "Test city",
            20.4,
            24.6,
            17.9,
            "Test rain",
            "Test skies",
            "Test weather response"
    );

    @Test
    void testGetCurrentWeather(){
        when(service.getCurrentWeather("Test city")).thenReturn(response);

        WeatherResponse result = source.getCurrentWeather("Test city");

        assertEquals("Test city", result.getCity());
        assertEquals(20.4, result.getCurrentTemperature());
        assertEquals(24.6, result.getMaximumTemperature());
        assertEquals(17.9, result.getMinimumTemperature());
        assertEquals("Test rain", result.getPrecipitation());
        assertEquals("Test skies", result.getCloudCover());
        assertEquals("Test weather response", result.getDescription());
     verify(service).getCurrentWeather("Test city");
     }

    @Test
    void testGetCurrentWeatherInvalidWeatherException(){
        when(service.getCurrentWeather(null)).thenThrow(new InvalidWeatherException());

        assertThrows(InvalidWeatherException.class, () -> source.getCurrentWeather(null));
    }

    @Test
    void testGetCurrentWeatherCityNotFoundException(){
        when(service.getCurrentWeather("Ba sing se")).thenThrow(new CityNotFoundException("Ba sing se"));

        assertThrows(CityNotFoundException.class, () -> source.getCurrentWeather("Ba sing se"));
    }


}
