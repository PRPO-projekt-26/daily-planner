package si.skupina7.persistence.jpa;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import si.skupina7.persistence.EventDao;
import si.skupina7.persistence.model.Event;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class JpaEventDao implements EventDao {

    @Inject
    EventPanacheRepository repo;

    @Override
    public List<Event> findEventsForDay(String userId, LocalDate date){
        ZoneId zone = ZoneId.of("Europe/Ljubljana"); // the user's time zone
        OffsetDateTime from = date.atStartOfDay(zone).toOffsetDateTime();
        OffsetDateTime to = date.plusDays(1).atStartOfDay(zone).toOffsetDateTime();
        List<EventEntity> entityList = repo.list("userId = ?1 and startTime >= ?2 and startTime < ?3 order by startTime", userId, from, to);
        List<Event> events = new ArrayList<>();
        for(EventEntity entity : entityList){
            events.add(entity.toEvent());
        }
        return events;
    }

    @Override
    public List<Event> findEventsForMonth(String userId, Integer year, Integer month){
        ZoneId zone = ZoneId.of("Europe/Ljubljana"); // the user's time zone
        YearMonth yearMonth = YearMonth.of(year, month);
        OffsetDateTime from = yearMonth.atDay(1).atStartOfDay(zone).toOffsetDateTime();
        OffsetDateTime to = yearMonth.plusMonths(1).atDay(1).atStartOfDay(zone).toOffsetDateTime();
        List<EventEntity> entityList = repo.list("userId = ?1 and startTime >= ?2 and startTime < ?3 order by startTime", userId, from, to);
        List<Event> events = new ArrayList<>();
        for(EventEntity entity : entityList){
            events.add(entity.toEvent());
        }
        return events;
    }

    @Override
    @Transactional
    public void replaceGoogleEvents(String userId, List<Event> events){
        // delete the old events and add the new ones
        repo.delete("userId = ?1 and source = ?2", userId, Event.EventSource.GOOGLE_CALENDAR);
        for (Event event : events) {
            repo.persist(EventEntity.fromEvent(userId, event));
        }


    }


}
