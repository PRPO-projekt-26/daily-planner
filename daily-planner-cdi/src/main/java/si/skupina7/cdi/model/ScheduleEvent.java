package si.skupina7.cdi.model;

import java.time.OffsetDateTime;

public record ScheduleEvent(
        String id,
        String title,
        String description,
        OffsetDateTime startTime,
        OffsetDateTime endTime,
        sourceOrigin source
) {

    public enum sourceOrigin{
        GOOGLE_CALENDAR,
        IMPORTED_SCHEDULE
    }
}

/*
    ScheduleEvent:
      type: "object"
      properties:
        id:
          type: "string"
          example: "event123"

        title:
          type: "string"
          example: "Lecture"

        description:
          type: "string"
          example: "PRPO"

        startTime:
          type: "string"
          format: "date-time"
          example: "2026-11-12T09:00:00+01:00"

        endTime:
          type: "string"
          format: "date-time"
          example: "2026-11-12T11:00:00+01:00"

        source:
          type: "string"
          description: "Origin of the event"
          enum:
            - "GOOGLE_CALENDAR"
            - "IMPORTED_SCHEDULE"
          example: "GOOGLE_CALENDAR"
 */
