package si.skupina7.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.skupina7.api.model.WeatherResponse;
import si.skupina7.cdi.WeatherService;

@ApplicationScoped
public class WeatherResource implements WeatherApi{

    private final WeatherService weather;

    @Inject
    WeatherResource(WeatherService weatherService){
        this.weather = weatherService;
    }

    @Override
    public WeatherResponse getCurrentWeather(String city){

        return to_DTO(weather.getCurrentWeather(city));
    }

    private static WeatherResponse to_DTO(si.skupina7.cdi.model.WeatherResponse weather){
        return new WeatherResponse()
                .city(weather.city())
                .currentTemperature(weather.currentTemperature())
                .maximumTemperature(weather.maximumTemperature())
                .minimumTemperature(weather.minimumTemperature())
                .precipitation(weather.precipitation())
                .cloudCover(weather.cloudCover())
                .description(weather.description());
    }
}
