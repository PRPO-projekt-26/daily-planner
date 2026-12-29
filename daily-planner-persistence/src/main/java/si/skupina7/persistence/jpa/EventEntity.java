package si.skupina7.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import si.skupina7.persistence.model.Event;

import java.time.OffsetDateTime;

@Entity
@Table(name="event")
public class EventEntity {

    @Id
    String id;

    @Column(name="title")
    String title;
    @Column(name="description")
    String description;
    @Column(name="start_time")
    OffsetDateTime startTime;
    @Column(name="end_time")
    OffsetDateTime endTime;
    @Column(name="source")
    Event.EventSource source;

    @Column(name="user_id")
    String userId;

    Event toEvent(){
        return new Event(id, title, description, startTime, endTime, source);
    }

    static EventEntity fromEvent(String userId, Event event){
        EventEntity ev = new EventEntity();
        ev.id = event.id();
        ev.title = event.title();
        ev.description = event.description();
        ev.startTime = event.startTime();
        ev.endTime = event.endTime();
        ev.source = event.source();
        ev.userId = userId;
        return ev;
    }

}
