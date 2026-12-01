package si.skupina7.cdi.model;

import java.time.OffsetDateTime;

public record ReminderPatchRequest(
    String content,
    OffsetDateTime dueAt
) {
    
}

/*

    ReminderPatchRequest:
      type: "object"
      properties:
        content:
          type: "string"
          example: "do homework due to tomorrow instead of Sunday!"
        dueAt:
          type: "string"
          format: "date-time"
          example: "2026-11-12T16:30:00+01:00"
 */