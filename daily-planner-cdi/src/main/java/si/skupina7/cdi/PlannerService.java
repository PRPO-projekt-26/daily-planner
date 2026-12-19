package si.skupina7.cdi;


import si.skupina7.cdi.model.DailyOverview;
import si.skupina7.cdi.model.MonthlyCalendar;

import java.time.LocalDate;

public interface PlannerService {

    DailyOverview getDailyOverview(String userId, LocalDate date);

    MonthlyCalendar getMonthlyCalendar(String userId, Integer month, Integer year);

}