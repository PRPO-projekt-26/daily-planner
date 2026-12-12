package si.skupina7.cdi;

import jakarta.enterprise.context.ApplicationScoped;
import si.skupina7.cdi.exceptions.InvalidWeatherException;
import si.skupina7.cdi.model.WeatherResponse;

@ApplicationScoped
public class WeatherServiceInMemory implements WeatherService {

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

        //400 Bad request
        if(city == null || city.isBlank()){
            throw new InvalidWeatherException();
        }

        //TODO implement response 404 City not found


        //mock data
        WeatherResponse newWeatherResponse = new WeatherResponse(
                city,
                20.4,
                23.6,
                12.4,
                "There will be rain in the afternoon",
                "Partly cloudy",
                "Partly cloudy with a storm in the afternoon"
        );

        return newWeatherResponse;

    }

}
