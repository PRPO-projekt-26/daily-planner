package si.skupina7.cdi;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import si.skupina7.cdi.client.ForecastClient;
import si.skupina7.cdi.client.ForecastResponse;
import si.skupina7.cdi.client.GeocodingClient;
import si.skupina7.cdi.client.GeocodingResponse;
import si.skupina7.cdi.exceptions.CityNotFoundException;
import si.skupina7.cdi.exceptions.InvalidWeatherException;
import si.skupina7.cdi.exceptions.WeatherProviderException;
import si.skupina7.cdi.model.WeatherResponse;

@ApplicationScoped
public class WeatherServiceInMemory implements WeatherService {

    private final GeocodingClient geocoding;
    private final ForecastClient forecast;

    @Inject
    WeatherServiceInMemory(@RestClient GeocodingClient g, @RestClient ForecastClient f){
        this.geocoding = g;
        this.forecast = f;
    }

    /**
     * Retrieve the current weather information for a specified location.
     *
     * @param city Name of the city to retrieve weather information for.
     * @return Successful retrieval of weather information.
     * @return Bad request. The city parameter is missing or invalid.
     * @return City not found
     */
    @Override
    public WeatherResponse getCurrentWeather(String city){

        //TODO implement response 404 City not found

        //400 Bad request
        if(city == null || city.isBlank()){
            throw new InvalidWeatherException();
        }

        try{
            /*
            count = 1 makes sure that the request gets only one response since different places can have same names
             */
            GeocodingResponse geoResponse = geocoding.search(city, 1);

            if(geoResponse.results() == null || geoResponse.results().isEmpty()){
                throw new CityNotFoundException(city);
            }

            GeocodingResponse.Result location = geoResponse.results().getFirst();

            /*
            forecast.forecast(...) strings looks like that because current and daily are query parameters
            in the url its gonna look a something like this:
            ...current=temperature_2m,precipitation,cloud_cover,weather_code&daily=temperature_2m_max,temperature_2m_min...
             */
            ForecastResponse forecastResponse = forecast.forecast(
                    location.latitude(),
                    location.longitude(),
                    "temperature_2m,precipitation,cloud_cover,weather_code",
                    "temperature_2m_max,temperature_2m_min"
            );

            return new WeatherResponse(location.name(),
                    forecastResponse.current().temperature(),
                    forecastResponse.daily().max().getFirst(),
                    forecastResponse.daily().min().getFirst(),
                    precipitationToString(forecastResponse.current().precipitation()),
                    cloudCoverToString(forecastResponse.current().cloudCover()),
                    weatherCodeToString(forecastResponse.current().weatherCode())
                    );

        /*
        WebApplicationException - the server answered, but with an error status
        ProcessingException: the request never completed properly (no internet, timeout, response cannot be parsed)
         */
        }catch (WebApplicationException | ProcessingException e){
            throw new WeatherProviderException("Weather provider unavailable ", e);
        }

    }

    private String precipitationToString(double per){
        if(per == 0.0) return "No rain";
        if(per < 2.5) return "Light rain";
        if(per < 5.0) return "Moderate rain";
        return "Heavy rain";
    }

    private String cloudCoverToString(int percent){
        if (percent < 20) return "Clear sky";
        if (percent < 60) return "Partly cloudy";
        return "Cloudy";
    }

    /*
    Open-Meteo uses 28 WMO Weather interpretation codes
     */
    private String weatherCodeToString(int code){
        return switch (code) {
            case 0 -> "Clear sky";
            case 1, 2 -> "Mostly clear, partly cloudy";
            case 3 -> "Overcast";
            case 45, 48 -> "Fog";
            case 51, 53, 55, 56, 57 -> "Drizzle";
            case 61, 63, 65, 66, 67 -> "Rain";
            case 71, 73, 75, 77 -> "Snow";
            case 80, 81, 82 -> "Rain showers";
            case 85, 86 -> "Snow showers";
            case 95, 96, 99 -> "Thunderstorm";
            default -> "Unknown conditions";
        };
    }

}
