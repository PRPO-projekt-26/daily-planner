package si.skupina7.api;

import java.time.LocalDate;
import java.util.List;

import io.quarkus.security.Authenticated;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.skupina7.api.model.CalendarDay;
import si.skupina7.api.model.DailyOverview;
import si.skupina7.api.model.MonthlyCalendar;
import si.skupina7.api.model.Reminder;
import si.skupina7.api.model.ScheduleEvent;
import si.skupina7.api.model.WeatherResponse;
import si.skupina7.cdi.GoogleCalendarService;
import si.skupina7.cdi.PlannerService;
import si.skupina7.cdi.client.GoogleCalendarClient;


@ApplicationScoped
@Authenticated
public class PlannerResource implements PlannerApi {

    private final PlannerService service;
    private final CurrentUser currentUser;
    private final GoogleCalendarService googleService;

    @Inject
    PlannerResource(PlannerService plannerService, CurrentUser currentUser, GoogleCalendarService gs){
        this.service = plannerService;
        this.currentUser = currentUser;
        this.googleService = gs;

    }

    @Override
    public void syncGoogleCalendar(){
        googleService.syncCalendar(currentUser.id());
    }

    @Override
    public DailyOverview getDailyOverview(LocalDate date){

        return to_Dto_DailyOverview(service.getDailyOverview(currentUser.id(), date));
    }


    @Override
    public MonthlyCalendar getMonthlyCalendar(Integer month, Integer year){

        return to_Dto_MonthlyCalendar(service.getMonthlyCalendar(currentUser.id(), month, year));
    }

    private static ScheduleEvent.SourceEnum to_Dto_enum(si.skupina7.cdi.model.ScheduleEvent.EventSource source) {
        if(source == null) return  null;

        return switch (source) {
            case GOOGLE_CALENDAR -> ScheduleEvent.SourceEnum.GOOGLE_CALENDAR;
            case IMPORTED_SCHEDULE -> ScheduleEvent.SourceEnum.IMPORTED_SCHEDULE;
        };
    }
    private static ScheduleEvent to_Dto_ScheduleEvent(si.skupina7.cdi.model.ScheduleEvent ev) {
        return new ScheduleEvent()
                .id(ev.id())
                .title(ev.title())
                .description(ev.description())
                .startTime(ev.startTime())
                .endTime(ev.endTime())
                .source(to_Dto_enum(ev.source()));
    }

    private static Reminder to_Dto_Reminder(si.skupina7.persistence.model.Reminder reminder){
        return new Reminder()
                .id(reminder.id())
                .content(reminder.content())
                .dueAt(reminder.dueAt())
                .sentAt(reminder.sentAt());
    }

    private static WeatherResponse to_Dto_WeatherResponse(si.skupina7.cdi.model.WeatherResponse weather){
        return new WeatherResponse()
                .city(weather.city())
                .currentTemperature(weather.currentTemperature())
                .maximumTemperature(weather.maximumTemperature())
                .minimumTemperature(weather.minimumTemperature())
                .precipitation(weather.precipitation())
                .cloudCover(weather.cloudCover())
                .description(weather.description());
    }

    /***
     * Converts a DailyOverview from the cdi model to a DailyOverview DTO.
     * This method is used by InternalResource to convert the DTOs from the service to the DTOs that are returned by the API.
     * @param overview The DailyOverview to convert.
     * @return The converted DailyOverview DTO.
     */
    static DailyOverview to_Dto_DailyOverview(si.skupina7.cdi.model.DailyOverview overview){
        List<ScheduleEvent> ev = overview.schedule() == null ? List.of() : overview.schedule().stream().map(PlannerResource::to_Dto_ScheduleEvent).toList();
        List<Reminder> rem = overview.topReminders() == null ? List.of() : overview.topReminders().stream().map(PlannerResource::to_Dto_Reminder).toList();
        return new DailyOverview()
                .date(overview.date())
                .schedule(ev)
                .topReminders(rem)
                .weather(to_Dto_WeatherResponse(overview.weather()));
    }

    private static CalendarDay to_Dto_CalendarDay(si.skupina7.cdi.model.CalendarDay day){
        List<ScheduleEvent> ev = day.events() == null ? List.of() : day.events().stream().map(PlannerResource::to_Dto_ScheduleEvent).toList();
        return new CalendarDay()
                .date(day.date().toLocalDate())
                .events(ev);
    }

    private static MonthlyCalendar to_Dto_MonthlyCalendar(si.skupina7.cdi.model.MonthlyCalendar calendar){
        List<CalendarDay> days = calendar.days() == null ? List.of() : calendar.days().stream().map(PlannerResource::to_Dto_CalendarDay).toList();
        return new MonthlyCalendar()
                .year(calendar.year())
                .month(calendar.month())
                .days(days);
    }
}
