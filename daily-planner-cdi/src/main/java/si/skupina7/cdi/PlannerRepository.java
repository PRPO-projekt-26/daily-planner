package si.skupina7.cdi;

import si.skupina7.cdi.model.CalendarDay;
import si.skupina7.persistence.model.Reminder;
import si.skupina7.cdi.model.ScheduleEvent;

import java.time.LocalDate;
import java.util.List;

public interface PlannerRepository {

    List<ScheduleEvent> findEventsForDay(String userId, LocalDate date);
    List<Reminder> findReminders(String userId);
    List<CalendarDay> findCalendarDays(String userId, Integer year, Integer month);

}

/*
public interface PlannerService {

    DailyOverview getDailyOverview(LocalDate date);

    MonthlyCalendar getMonthlyCalendar(Integer month, Integer year);

}
 */