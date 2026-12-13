package si.skupina7.cdi;

import jakarta.ws.rs.ProcessingException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.skupina7.cdi.client.ForecastClient;
import si.skupina7.cdi.client.ForecastResponse;
import si.skupina7.cdi.client.GeocodingClient;
import si.skupina7.cdi.client.GeocodingResponse;
import si.skupina7.cdi.exceptions.CityNotFoundException;
import si.skupina7.cdi.exceptions.InvalidWeatherException;
import si.skupina7.cdi.exceptions.WeatherProviderException;
import si.skupina7.cdi.model.WeatherResponse;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class WeatherServiceInMemoryTest {

    @Mock
    GeocodingClient geocoding;
    @Mock
    ForecastClient forecast;

    @InjectMocks
    WeatherServiceInMemory service;

    private static final GeocodingResponse.Result LJ = new GeocodingResponse.Result(
            "Ljubljana",
            46.05,
            14.51
    );



    @Test
    void testGetWeatherResponse(){
        when(geocoding.search("Ljubljana", 1)).thenReturn(new GeocodingResponse(List.of(LJ)));
        when(forecast.forecast(eq(46.05), eq(14.51), anyString(), anyString())).thenReturn(forecastResponse());

        WeatherResponse result = service.getCurrentWeather("Ljubljana");

        assertEquals("Ljubljana", result.city());
        assertEquals(12.3, result.currentTemperature());
        assertEquals(15.0, result.maximumTemperature());
        assertEquals(8.0, result.minimumTemperature());
        assertEquals("No rain", result.precipitation());
        assertEquals("No rain", result.precipitation());
        assertEquals("Cloudy", result.cloudCover());
        assertEquals("Overcast", result.description());
    }
    @Test
    void testGetWeatherResponseCityNotFound(){
        when(geocoding.search("Ba sing se", 1)).thenThrow(new CityNotFoundException("ba sing se"));

        assertThrows(CityNotFoundException.class, () -> service.getCurrentWeather("Ba sing se"));
    }

    @Test
    void testGetWeatherResponseBlankCityParameter(){
        assertThrows(InvalidWeatherException.class, () -> service.getCurrentWeather(""));
        verifyNoInteractions(geocoding, forecast);
    }

    @Test
    void testGetWeatherResponseNullCityParameter(){
        assertThrows(InvalidWeatherException.class, () -> service.getCurrentWeather(null));
        verifyNoInteractions(geocoding, forecast);
    }

    @Test
    void testGetWeatherResponseNullResponse(){
        when(geocoding.search("Ba sing se", 1)).thenReturn(new GeocodingResponse(null));

        assertThrows(CityNotFoundException.class, () -> service.getCurrentWeather("Ba sing se"));
        verifyNoInteractions(forecast);
    }

    @Test
    void testGetWeatherResponseEmptyResponse() {
        when(geocoding.search("Ba sing se", 1)).thenReturn(new GeocodingResponse(List.of()));

        assertThrows(CityNotFoundException.class, () -> service.getCurrentWeather("Ba sing se"));
    }

    @Test
    void testGetWeatherResponseWeatherProviderException() {
        when(geocoding.search(anyString(), anyInt())).thenThrow(new ProcessingException("Test"));

        assertThrows(WeatherProviderException.class, () -> service.getCurrentWeather("Ljubljana"));
    }



    private ForecastResponse forecastResponse() {
        return new ForecastResponse(
                new ForecastResponse.Current(12.3, 0.0, 80, 3),
                new ForecastResponse.Daily(List.of(15.0), List.of(8.0))
        );
    }
}
