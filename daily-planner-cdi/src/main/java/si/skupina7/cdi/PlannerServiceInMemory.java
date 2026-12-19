package si.skupina7.cdi;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.skupina7.cdi.exceptions.InvalidCalendarException;
import si.skupina7.cdi.model.*;
import si.skupina7.persistence.model.Reminder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class PlannerServiceInMemory implements PlannerService {

    private static final String CITY = "Ljubljana";

    private final WeatherService weatherService;
    private final PlannerRepository repo;

    @Inject
    PlannerServiceInMemory(WeatherService ws, PlannerRepository r){
        this.weatherService = ws;
        this.repo = r;
    }


    @Override
    public DailyOverview getDailyOverview(String userId, LocalDate date) {

        if (date == null) {
            date = LocalDate.now();
        }


        //FILTERING and SORTING will be done in the database query!
        /*
        events.removeIf(event ->
                !event.getEndTime().isAfter(OffsetDateTime.now())
        );
        events.sort(Comparator.comparing(ScheduleEvent::getStartTime));
        */

        DailyOverview dailyOverview = new DailyOverview(
                date,
                repo.findEventsForDay(userId, date),
                repo.findReminders(userId).stream().limit(3).toList(),
                weatherService.getCurrentWeather(CITY)
        );

        return dailyOverview;
    }

    @Override
    public MonthlyCalendar getMonthlyCalendar(String userId, Integer month, Integer year) {

        LocalDate today = LocalDate.now();

        if(year == null){
            year = today.getYear();
        }

        if(month == null){
            month = today.getMonthValue();
        }

        if(month < 1 || month > 12){
            throw new InvalidCalendarException("The month parameter must be between 01 and 12.");
        }

        if(year < 1000 || year > 9999){
            throw new InvalidCalendarException("The year parameter must be between 1000 and 9999.");
        }


        MonthlyCalendar monthlyCalendar = new MonthlyCalendar(
                month,
                year,
                repo.findCalendarDays(userId, year, month)
        );
        //Sorting will be done by database query!


        return monthlyCalendar;
    }
}
