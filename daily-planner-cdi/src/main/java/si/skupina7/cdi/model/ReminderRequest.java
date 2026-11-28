package si.skupina7.cdi.model;

import java.time.OffsetDateTime;

public record ReminderRequest(
    String content,
    OffsetDateTime dueAt
)    {
    
}

/*
 ReminderRequest:
      type: "object"
      required:
        - "content"
        - "dueAt"
      properties:
        content:
          type: "string"
          description: "Content of the reminder"
          example: "Class scheduled"

        dueAt:
          type: "string"
          format: "date-time" 
          description: "Date and time of the task in the content"
          example: "2026-05-12T16:30:00+01:00" # YYYY-MM-DDTHH:MM:SS+zamik(HH:MM)

 */