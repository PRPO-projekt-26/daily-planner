package si.skupina7.cdi.model;

import java.time.OffsetDateTime;
import java.util.List;

public record CalendarDay(
        OffsetDateTime date,
        List<ScheduleEvent> events
) {
}

/*
    CalendarDay:
      type: "object"
      properties:
        date:
          type: "string"
          format: "date"
          example: "2026-11-12"

        events:
          type: "array"
          items:
            $ref: '#/components/schemas/ScheduleEvent'
 */
