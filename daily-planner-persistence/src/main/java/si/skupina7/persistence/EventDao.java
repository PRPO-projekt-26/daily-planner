package si.skupina7.persistence;

import si.skupina7.persistence.model.Event;

import java.time.LocalDate;
import java.util.List;

public interface EventDao {

    List<Event> findEventsForDay(String userId, LocalDate date);
    List<Event> findEventsForMonth(String userId, Integer year, Integer month);
    void  replaceGoogleEvents(String userId, List<Event> events);

}
