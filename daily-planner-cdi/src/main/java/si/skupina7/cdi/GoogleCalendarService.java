package si.skupina7.cdi;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import si.skupina7.cdi.client.GoogleCalendarClient;
import si.skupina7.cdi.client.GoogleEventsResponse;
import si.skupina7.cdi.exceptions.GoogleCalendarException;
import si.skupina7.persistence.EventPersistenceService;
import si.skupina7.persistence.model.Event;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@ApplicationScoped
public class GoogleCalendarService {

    private static final ZoneId ZONE = ZoneId.of("Europe/Ljubljana");

    @Inject
    @RestClient
    GoogleCalendarClient client;

    @Inject
    EventPersistenceService persistence;

    public void syncCalendar(String userId) {

        // we import from the start of last month to about one year ahead
        LocalDate first = LocalDate.now(ZONE).withDayOfMonth(1);
        OffsetDateTime from = first.minusMonths(1).atStartOfDay(ZONE).toOffsetDateTime();
        OffsetDateTime to = first.plusMonths(13).atStartOfDay(ZONE).toOffsetDateTime();

        List<Event> events = fetch(from, to);
        persistence.replaceGoogleEvents(userId, events);
    }

    private List<Event> fetch(OffsetDateTime from, OffsetDateTime to) {
        List<Event> result = new ArrayList<>();
        String pageToken = null; // Google returns long lists in pages
        try {
            do {
                GoogleEventsResponse page = client.events(
                        from.toInstant().toString(),
                        to.toInstant().toString(),
                        true,
                        "startTime", // order by
                        2500, // max results
                        pageToken
                );
                // we add each item on the page to the result
                if (page.items() != null) {
                    for(GoogleEventsResponse.Item item : page.items()) {
                        result.add(toEvent(item));
                    }
                }
                pageToken = page.nextPageToken();

            } while (pageToken != null);

        } catch (WebApplicationException | ProcessingException e) {
            throw new GoogleCalendarException("Could not read Google Calendar", e);
        }
        return result;
    }

    private Event toEvent(GoogleEventsResponse.Item item) {
        //we have to make sure that the title is within the column limits
        String title = item.summary();


        if (title != null && title.length() > 255) {
            title = title.substring(0, 255); // the column is VARCHAR(255)
        }
        return new Event(
                UUID.randomUUID().toString(), // id
                title, // title
                item.description(), // description
                toDateTime(item.start()), // startTime
                toDateTime(item.end()), // endTime
                Event.EventSource.GOOGLE_CALENDAR //source
        );
    }

    // timed events have dateTime, all-day events only have a date
    private OffsetDateTime toDateTime(GoogleEventsResponse.Time time) {
        return time.dateTime() != null ? time.dateTime() : time.date().atStartOfDay(ZONE).toOffsetDateTime();
    }


}
