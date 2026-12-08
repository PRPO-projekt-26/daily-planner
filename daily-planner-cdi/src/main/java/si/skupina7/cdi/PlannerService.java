package si.skupina7.cdi;


import si.skupina7.cdi.model.DailyOverview;
import si.skupina7.cdi.model.MonthlyCalendar;

import java.time.LocalDate;

public interface PlannerService {

    DailyOverview getDailyOverview(LocalDate date);

    MonthlyCalendar getMonthlyCalendar(Integer month, Integer year);

}