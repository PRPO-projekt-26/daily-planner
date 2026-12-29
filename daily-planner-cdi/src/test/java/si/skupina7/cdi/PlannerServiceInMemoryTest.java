//package si.skupina7.cdi;
//
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import si.skupina7.cdi.exceptions.CityNotFoundException;
//import si.skupina7.cdi.exceptions.InvalidCalendarException;
//import si.skupina7.cdi.model.*;
//import si.skupina7.persistence.EventPersistenceService;
//import si.skupina7.persistence.model.Reminder;
//
//import java.time.LocalDate;
//import java.time.OffsetDateTime;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class PlannerServiceInMemoryTest {
//
//    private static final LocalDate DATE = LocalDate.of(2026, 5, 18);
//    private static final String USER = "user-1";
//
//
//    @Mock
//    EventPersistenceService eventPersistence;
//    @Mock WeatherService weatherService;
//
//    @InjectMocks
//    PlannerServiceImpl service;
//
//    private final WeatherResponse weatherResponse = new WeatherResponse(
//            "Test city",
//            20.4,
//            24.6,
//            17.9,
//            "Test rain",
//            "Test skies",
//            "Test weather response"
//    );
//
//
//    @Test
//    void testGetDailyOverview(){
//        List<ScheduleEvent> events = List.of();
//        when(repo.findEventsForDay(USER,DATE)).thenReturn(events);
//        when(repo.findReminders(USER)).thenReturn(List.of());
//        when(weatherService.getCurrentWeather(anyString())).thenReturn(weatherResponse);
//
//        DailyOverview result = service.getDailyOverview(USER,DATE);
//
//        assertEquals(DATE, result.date());
//        assertEquals(events, result.schedule());
//        assertEquals(weatherResponse, result.weather());
//
//        verify(repo).findEventsForDay(USER,DATE);
//        verify(repo).findReminders(USER);
//        verify(weatherService).getCurrentWeather("Ljubljana");
//    }
//
//    @Test
//    void testGetDailyOverviewLimitRemindersToThree() {
//        List<Reminder> reminders = List.of(reminder("1"), reminder("2"), reminder("3"), reminder("4"), reminder("5"));
//        when(repo.findEventsForDay(USER,DATE)).thenReturn(List.of());
//        when(repo.findReminders(USER)).thenReturn(reminders);
//        when(weatherService.getCurrentWeather(anyString())).thenReturn(weatherResponse);
//
//        DailyOverview result = service.getDailyOverview(USER,DATE);
//
//        assertEquals(3, result.topReminders().size());
//        assertEquals(reminders.subList(0, 3), result.topReminders());
//    }
//
//    private Reminder reminder(String id){return new Reminder(id, "test", OffsetDateTime.now(), null);}
//
//
//    @Test
//    void testGetDailyOverviewNullDateDefault() {
//        when(repo.findEventsForDay(eq(USER),any())).thenReturn(List.of());
//        when(repo.findReminders(USER)).thenReturn(List.of());
//        when(weatherService.getCurrentWeather(anyString())).thenReturn(weatherResponse);
//
//        DailyOverview result = service.getDailyOverview(USER,null);
//
//        assertEquals(LocalDate.now(), result.date());
//        verify(repo).findEventsForDay(USER,result.date());
//    }
//
//    @Test
//    void testGetDailyOverviewWeatherException() {
//        when(repo.findEventsForDay(USER,DATE)).thenReturn(List.of());
//        when(repo.findReminders(USER)).thenReturn(List.of());
//        when(weatherService.getCurrentWeather(anyString())).thenThrow(new CityNotFoundException("Ljubljana"));
//
//        assertThrows(CityNotFoundException.class, () -> service.getDailyOverview(USER,DATE));
//    }
//
//    @Test
//    void testGetMonthlyCalendar() {
//        List<CalendarDay> days = List.of(new CalendarDay(OffsetDateTime.parse("2026-12-05T13:14:00+01:00"), List.of()));
//        when(repo.findCalendarDays(USER,2026, 5)).thenReturn(days);
//
//        MonthlyCalendar result = service.getMonthlyCalendar(USER,5, 2026);
//
//        assertEquals(days, result.days());
//        assertEquals(5, result.month());
//        assertEquals(2026, result.year());
//    }
//
//    @Test
//    void testGetMonthlyCalendarInvalidMonth(){
//        InvalidCalendarException e = assertThrows(InvalidCalendarException.class, () -> service.getMonthlyCalendar(USER,18, 2026));
//
//        assertEquals("The month parameter must be between 01 and 12.", e.getMessage());
//        verifyNoInteractions(repo);
//    }
//
//    @Test
//    void testGetMonthlyCalendarInvalidYear(){
//        InvalidCalendarException e = assertThrows(InvalidCalendarException.class, () -> service.getMonthlyCalendar(USER,6, 100001));
//
//        assertEquals("The year parameter must be between 1000 and 9999.", e.getMessage());
//        verifyNoInteractions(repo);
//    }
//
//    @Test
//    void testGetMonthlyCalendarNullMonthDefault(){
//        Integer currentMonth = LocalDate.now().getMonthValue();
//        List<CalendarDay> days = List.of(new CalendarDay(OffsetDateTime.parse("2026-12-05T13:14:00+01:00"), List.of()));
//        when(repo.findCalendarDays(USER,2026, currentMonth)).thenReturn(days);
//
//        MonthlyCalendar result = service.getMonthlyCalendar(USER,null, 2026);
//
//        assertEquals(currentMonth, result.month());
//        assertEquals(2026, result.year());
//        assertEquals(days, result.days());
//
//    }
//
//    @Test
//    void testGetMonthlyCalendarNullYearDefault(){
//        Integer currentYear = LocalDate.now().getYear();
//        List<CalendarDay> days = List.of(new CalendarDay(OffsetDateTime.parse("2026-12-05T13:14:00+01:00"), List.of()));
//        when(repo.findCalendarDays(USER,currentYear, 10)).thenReturn(days);
//
//        MonthlyCalendar result = service.getMonthlyCalendar(USER,10, null);
//
//        assertEquals(10, result.month());
//        assertEquals(currentYear, result.year());
//        assertEquals(days, result.days());
//
//    }
//}
//
