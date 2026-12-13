package si.skupina7.persistence.model;

import java.time.OffsetDateTime;

public record Reminder(
    String id,
    String content,
    OffsetDateTime dueAt,
    OffsetDateTime sentAt
) {}