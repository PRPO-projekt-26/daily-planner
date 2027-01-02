package si.skupina7.cdi;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.skupina7.cdi.exceptions.InvalidCalendarException;
import si.skupina7.cdi.model.*;
import si.skupina7.persistence.EventPersistenceService;
import si.skupina7.persistence.ReminderPersistenceService;
import si.skupina7.persistence.model.Event;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@ApplicationScoped
public class PlannerServiceImpl implements PlannerService {

    private static final String CITY = "Ljubljana";
    private static final ZoneId ZONE = ZoneId.of("Europe/Ljubljana");

    private final WeatherService weatherService;
    private final EventPersistenceService eventPersistence;
    private final ReminderPersistenceService reminderPersistence;
    private final UserService user;



    @Inject
    PlannerServiceImpl(WeatherService ws, EventPersistenceService p, ReminderPersistenceService r, UserService u){
        this.weatherService = ws;
        this.eventPersistence = p;
        this.reminderPersistence = r;
        this.user = u;

    }


    @Override
    public DailyOverview getDailyOverview(String userId, LocalDate date) {


        user.getUser(userId);

        if (date == null) {
            date = LocalDate.now(ZONE);
        }


        DailyOverview dailyOverview = new DailyOverview(
                date,
                to_Dto_EventToScheduledEvent(eventPersistence.findEventsForDay(userId, date)),
                reminderPersistence.findAllForUser(userId).stream().limit(3).toList(),
                weatherService.getCurrentWeather(CITY)
        );

        return dailyOverview;
    }

    @Override
    public MonthlyCalendar getMonthlyCalendar(String userId, Integer month, Integer year) {

        LocalDate today = LocalDate.now(ZONE);

        user.getUser(userId);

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

        List<Event> events = eventPersistence.findEventsForMonth(userId, year, month);
        Map<LocalDate, List<ScheduleEvent>> eventsByDay = new TreeMap<>();

        for (Event event : events) {
            LocalDate day = event.startTime().atZoneSameInstant(ZONE).toLocalDate();

            // if the day doesn't exist yet in the map create a new key
            if (!eventsByDay.containsKey(day)) {
                eventsByDay.put(day, new ArrayList<>());
            }
            eventsByDay.get(day).add(new ScheduleEvent(
                    event.id(),
                    event.title(),
                    event.description(),
                    event.startTime(),
                    event.endTime(),
                    event.source() == null ? null : ScheduleEvent.EventSource.valueOf(event.source().name()))
            );
        }

        List<CalendarDay> days = new ArrayList<>();

        for (Map.Entry<LocalDate, List<ScheduleEvent>> entry : eventsByDay.entrySet()) {
            OffsetDateTime date = entry.getKey().atStartOfDay(ZONE).toOffsetDateTime();
            List<ScheduleEvent> eventsOfDay = entry.getValue();

            days.add(new CalendarDay(date, eventsOfDay));
        }

        return new MonthlyCalendar(month, year, days);

    }

    private List<ScheduleEvent> to_Dto_EventToScheduledEvent(List<Event> events){
        List<ScheduleEvent> list = new ArrayList<>();
        for(Event e : events){
            list.add(new ScheduleEvent(
                    e.id(),
                    e.title(),
                    e.description(),
                    e.startTime(),
                    e.endTime(),
                    e.source() == null ? null : ScheduleEvent.EventSource.valueOf(e.source().name()))
            );
        }
        return list;
    }



}
