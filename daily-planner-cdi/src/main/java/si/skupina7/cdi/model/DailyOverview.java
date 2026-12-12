package si.skupina7.cdi.model;


import java.time.LocalDate;
import java.util.List;

import si.skupina7.persistence.model.Reminder;

public record DailyOverview (
        LocalDate date,
        List<ScheduleEvent> schedule,
        List<Reminder> topReminders,
        WeatherResponse weather

) {

}

/*
    DailyOverview:
      type: "object"
      properties:
        date:
          type: "string"
          format: "date"
          example: "2026-05-12"

        schedule:
          type: "array"
          description: "All scheduled events for that day"
          items:
            $ref: '#/components/schemas/ScheduleEvent'

        topReminders:
          type: "array"
          description: "The person's top three most recent reminders"
          maxItems: 3
          items:
            $ref: '#/components/schemas/Reminder'

        weather:
          $ref: '#/components/schemas/WeatherResponse'
*/