package si.skupina7.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.skupina7.persistence.model.Event;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class EventPersistenceService {

    @Inject
    EventDao dao;

    public List<Event> findEventsForDay(String userId, LocalDate date){ return dao.findEventsForDay(userId, date);}

    public List<Event> findEventsForMonth(String userId, Integer year, Integer month){return dao.findEventsForMonth(userId, year, month);}

    public void replaceGoogleEvents(String userId, List<Event> events) { dao.replaceGoogleEvents(userId, events);}

}
