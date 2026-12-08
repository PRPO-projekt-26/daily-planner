package si.skupina7.cdi.model;
import java.util.List;

public record ReminderList(
    List<Reminder> reminders
) {
    
}

/*
 ReminderList:
      type: "object"
      properties:
        reminders:
          type: "array"
          items:
            $ref: '#/components/schemas/Reminder'
*/