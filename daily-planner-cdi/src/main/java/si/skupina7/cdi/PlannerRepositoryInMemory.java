package si.skupina7.cdi;

import jakarta.enterprise.context.ApplicationScoped;
import si.skupina7.cdi.model.*;
import si.skupina7.persistence.model.Reminder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class PlannerRepositoryInMemory implements PlannerRepository {

    private final List<ScheduleEvent> events = new ArrayList<>();
    private final List<Reminder> reminders = new ArrayList<>();
    private final List<CalendarDay> calendarDays = new ArrayList<>();

    @Override
    public List<ScheduleEvent> findEventsForDay(String userId, LocalDate date) {
        return events;
    }

    @Override
    public List<Reminder> findReminders(String userId) {
        return reminders;
    }

    @Override
    public List<CalendarDay> findCalendarDays(String userId, Integer year, Integer month) {
        return calendarDays;
    }
}