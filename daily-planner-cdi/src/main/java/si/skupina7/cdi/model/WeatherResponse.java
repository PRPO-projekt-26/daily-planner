package si.skupina7.cdi.model;

public record WeatherResponse(
        String city,
        double currentTemperature,
        double maximumTemperature,
        double minimumTemperature,
        String precipitation,
        String cloudCover,
        String description
) {
}

/*
    WeatherResponse:
      type: "object"
      required:
        - "city"
        - "currentTemperature"
        - "maximumTemperature"
        - "minimumTemperature"
        - "precipitation"
        - "cloudCover"
      properties:
        city:
          type: "string"
          example: "Radovljica"
          description: "Name of the city for which the weather information is provided."
        currentTemperature:
          type: "number"
          format: "double"
          example: 20.5
          description: "Current temperature in Celsius."
        maximumTemperature:
          type: "number"
          format: "double"
          example: 26.8
          description: "Maximum temperature tor that day in Celsius."
        minimumTemperature:
          type: "number"
          format: "double"
          example: 12.2
          description: "Minimum temperature for that day in Celsius."
        precipitation:
          type: "string"
          example: "There will be rain in the afternoon"
          description: "The rain forecast"
        cloudCover:
          type: "string"
          example: "Clear sky"
          description: "The cloud cover for that day"
        description:
          type: "string"
          example: "Sunny day"
          description: "Description of the current weather conditions."

 */