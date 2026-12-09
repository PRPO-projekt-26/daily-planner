package si.skupina7.cdi;

import si.skupina7.cdi.model.WeatherResponse;

public interface WeatherService {

    WeatherResponse getCurrentWeather(String city);
}
