package si.skupina7.cdi.model;

import java.time.OffsetDateTime;

public record Reminder(
    String id,
    String content,
    OffsetDateTime dueAt,
    OffsetDateTime sentAt
) {
    
}


/*
Reminder:
      type: "object"
      required:
        - "id"
        - "content"
        - "dueAt"
        - "sentAt"
      properties:
        id:
          type: "string"
          description: "Unique reminder ID"
          example: "rem123"

        content:
          type: "string"
          example: "Class scheduled"

        dueAt:
          type: "string"
          format: "date-time"
          example: "2026-11-12T16:30:00+01:00" # YYYY-MM-DDTHH:MM:SS+(HH:MM)

        sentAt:
          type: "string"
          format: "date-time"
          nullable: true
          description: "Indicates when the push notification has been sent. If the parameter is empty it indicates that the notification has yet to be sent."
          default: null
          example: "2026-05-12T16:30:00+01:00"
 */