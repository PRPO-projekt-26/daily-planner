package si.skupina7.api;

import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.skupina7.api.model.Reminder;
import si.skupina7.api.model.ReminderList;
import si.skupina7.api.model.ReminderPatchRequest;
import si.skupina7.api.model.ReminderRequest;
import si.skupina7.cdi.ReminderService;
import si.skupina7.cdi.exceptions.InvalidReminderException;

@ExtendWith (MockitoExtension.class)
public class ReminderResourceTest {

    private static final OffsetDateTime DUE_AT = OffsetDateTime.parse("2026-12-05T13:14:00+01:00");

    // a domain reminder (id, content, dueAt, sentAt) that the mock will return
    private final si.skupina7.persistence.model.Reminder REMINDER = new si.skupina7.persistence.model.Reminder("1", "Test reminder", DUE_AT, null);
    private static final String USER = "user-1";

    @Mock // create a fake
    ReminderService service;

    @InjectMocks // create a real object and give it the mocks
    RemindersResource source; // the class that we are testing

    @Mock
    CurrentUser currentUser;                       // 1. a fake "who is signed in"

    @BeforeEach
    void signIn() {                                // 2. make it return a user id
        lenient().when(currentUser.id()).thenReturn(USER);
    }

    @Test
    void testCreateReminder() {
        ReminderRequest request = new ReminderRequest();
        request.setContent("Test reminder");
        request.setDueAt(DUE_AT);

        // when the service gets this domain request, return REMINDER
        when(service.createReminder(USER, new si.skupina7.cdi.model.ReminderRequest("Test reminder", DUE_AT))).thenReturn(REMINDER);

        Reminder result = source.createReminder(request);
        assertReminder(result); // helper method to assert the properties of the returned Reminder
    }

    private void assertReminder(Reminder reminder) {
        assertEquals("1", reminder.getId());
        assertEquals("Test reminder", reminder.getContent());
        assertEquals(DUE_AT, reminder.getDueAt());
        assertNull(reminder.getSentAt());
    }

    @Test
    void testCreateReminderNullRequest() {
        when(service.createReminder(USER,null)).thenThrow(new InvalidReminderException()); // if the service gets null, it throws InvalidReminderException

        assertThrows(InvalidReminderException.class, () -> source.createReminder(null)); // calling the resource with null gives that exception
    }


    @Test 
    void testDeleteReminder() {
        source.deleteReminder("1");
        verify(service).deleteReminder(USER,"1");    // check that call was forwarded to the service
    }


    @Test
    void testGetAllReminders() {
        when(service.getAllReminders(DUE_AT))
            .thenReturn(List.of(REMINDER));

        ReminderList result = source.getAllReminders(DUE_AT);
        assertEquals(1, result.getReminders().size());    // check that the list has one item (REMINDER)
        assertReminder(result.getReminders().get(0));       // check the first item in the list
    }


    
     @Test
    void testGetPersonReminders() {
        when(service.getPersonReminders(USER)).thenReturn(List.of(REMINDER));

        ReminderList result = source.getPersonReminders();
        assertEquals(1, result.getReminders().size());
        assertReminder(result.getReminders().get(0));
    }


    @Test
    void testPatchReminders() {
        source.patchReminders("1");
        verify(service).patchReminders("1");
    }


     @Test
    void testPatchRemindersUser() {
        ReminderPatchRequest patchRequest = new ReminderPatchRequest();
        patchRequest.setContent("Updated content");
        patchRequest.setDueAt(DUE_AT);

        si.skupina7.persistence.model.Reminder updated = new si.skupina7.persistence.model.Reminder("1", "Updated content", DUE_AT, null);
    
        // answer only for id = "1" and an equal domain patch request
        when(service.patchRemindersUser(USER,"1", new si.skupina7.cdi.model.ReminderPatchRequest("Updated content", DUE_AT)))
            .thenReturn(updated);

        Reminder result = source.patchRemindersUser("1", patchRequest);
        assertEquals("1", result.getId());
        assertEquals("Updated content", result.getContent());
        assertEquals(DUE_AT, result.getDueAt());
        assertNull(result.getSentAt());
    }

    @Test
    void testPatchRemindersUserNullRequest() {
        when(service.patchRemindersUser(USER,"1", null)).thenThrow(new InvalidReminderException());

        assertThrows(InvalidReminderException.class, () -> source.patchRemindersUser("1", null));

    }
}
