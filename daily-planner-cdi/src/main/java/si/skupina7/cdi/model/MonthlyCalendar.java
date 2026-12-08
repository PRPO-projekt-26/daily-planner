package si.skupina7.cdi.model;

import java.util.List;

public record MonthlyCalendar(
        Integer year,
        Integer month,
        List<CalendarDay> days
) {
}

/*
    MonthlyCalendar:
      type: "object"
      properties:
        year:
          type: "integer"
          description: "The requested year"
          example: "2026"

        month:
          type: "integer"
          description: "The requested month"
          example: "05"

        days:
          type: "array"
          description: "All days and their scheduled events in the requested month"
          items:
            $ref: '#/components/schemas/CalendarDay'
 */