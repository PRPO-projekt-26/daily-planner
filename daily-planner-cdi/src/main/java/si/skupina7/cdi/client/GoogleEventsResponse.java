package si.skupina7.cdi.client;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record GoogleEventsResponse(List<Item> items, String nextPageToken) {
    // the names of the fields come from https://developers.google.com/workspace/calendar/api/v3/reference/events#resource-representations
    public record Item(String id, String summary, String description, Time start, Time end) {}
    // timed events have dateTime, all-day events have date
    public record Time(OffsetDateTime dateTime, LocalDate date) {}
}
