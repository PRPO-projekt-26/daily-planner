package si.skupina7.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.skupina7.cdi.PlannerService;
import si.skupina7.cdi.WeatherService;
import si.skupina7.cdi.exceptions.InvalidCalendarException;
import si.skupina7.cdi.exceptions.InvalidWeatherException;
import si.skupina7.cdi.model.DailyOverview;
import si.skupina7.cdi.model.MonthlyCalendar;
import si.skupina7.cdi.model.ScheduleEvent;
import si.skupina7.cdi.model.WeatherResponse;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PlannerSourceTest {

    @Mock
    PlannerService service;

    @Mock
    CurrentUser currentUser;

    @InjectMocks
    PlannerSource source;

    private static final LocalDate DATE = LocalDate.of(2026, 5, 21);
    private static final String USER = "user-1";
    private static final si.skupina7.cdi.model.WeatherResponse WEATHER_RESPONSE =  new si.skupina7.cdi.model.WeatherResponse(
            "Test city",
            20.4,
            24.6,
            17.9,
            "Test rain",
            "Test skies",
            "Test weather response"
    );

    private final DailyOverview response = new DailyOverview(
            DATE,
            new ArrayList<>(),
            new ArrayList<>(),
            WEATHER_RESPONSE
    );

    private final MonthlyCalendar calendar = new MonthlyCalendar(12,2026, new ArrayList<>());


    @BeforeEach
    void signIn() {
        lenient().when(currentUser.id()).thenReturn(USER);
    }

    @Test
    void testGetDailyOverview(){
        when(service.getDailyOverview(USER, DATE)).thenReturn(response);

        si.skupina7.api.model.DailyOverview result = source.getDailyOverview(DATE);

        assertEquals(DATE, result.getDate());
        assertEquals(new ArrayList<>(), result.getSchedule());
        assertEquals(new ArrayList<>(), result.getTopReminders());

        si.skupina7.api.model.WeatherResponse weatherResult = result.getWeather();
        assertEquals("Test city", weatherResult.getCity());
        assertEquals(20.4, weatherResult.getCurrentTemperature());
        assertEquals(24.6, weatherResult.getMaximumTemperature());
        assertEquals(17.9, weatherResult.getMinimumTemperature());
        assertEquals("Test rain", weatherResult.getPrecipitation());
        assertEquals("Test skies", weatherResult.getCloudCover());
        assertEquals("Test weather response", weatherResult.getDescription());

        verify(service).getDailyOverview(USER, DATE);
    }

    @Test
    void testGetMonthlyCalendar(){
        when(service.getMonthlyCalendar(USER, 12, 2026)).thenReturn(calendar);

        si.skupina7.api.model.MonthlyCalendar result = source.getMonthlyCalendar(12,2026);

        assertEquals(12, result.getMonth());
        assertEquals(2026, result.getYear());
        assertEquals(new ArrayList<>(), result.getDays());
        verify(service).getMonthlyCalendar(USER, 12, 2026);
    }

    @Test
    void testGetMonthlyCalendarInvalidCalendarException(){
        when(service.getMonthlyCalendar(USER, 18, 2026)).thenThrow(new InvalidCalendarException("The month parameter must be between 01 and 12."));

        assertThrows(InvalidCalendarException.class, () -> source.getMonthlyCalendar(18, 2026));
    }


}
