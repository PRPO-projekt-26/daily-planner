package si.skupina7.cdi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.skupina7.cdi.exceptions.InvalidReminderException;
import si.skupina7.cdi.exceptions.ReminderNotFoundException;
import si.skupina7.cdi.model.*;

@ExtendWith (MockitoExtension.class)
public class RemindersServiceInMemoryTest {

    private static final OffsetDateTime DUE_AT = OffsetDateTime.parse("2026-12-05T13:14:00+01:00");
    private static final OffsetDateTime SENT_AT = OffsetDateTime.parse("2026-12-07T13:14:00+01:00");



    @Mock RemindersRepository repo;

    @InjectMocks RemindersServiceInMemory service;

    @Test 
    void testCreateReminder(){
        when(repo.save(any(Reminder.class))).thenAnswer(call -> call.getArgument(0));

        Reminder result = service.createReminder(new ReminderRequest("Test reminder", DUE_AT));

        assertNotNull(result.id());
        assertEquals("Test reminder", result.content());
        assertEquals(DUE_AT, result.dueAt());
        assertNull(result.sentAt());
        verify(repo).save(result);
    }
    

// ================ Parameterized test for invalid reminder requests ==========================
    static List<ReminderRequest> invalidReminderRequests() {
    return Arrays.asList(
            null,
            new ReminderRequest(null, DUE_AT),
            new ReminderRequest("Invalid dueAt", null));
}

    @ParameterizedTest 
    @MethodSource ("invalidReminderRequests")
    void testCreateReminderInvalid(ReminderRequest request){
        assertThrows(InvalidReminderException.class, () -> service.createReminder(request));
       verify(repo, never()).save(any());

       // verify(repo, ...) checks which calls were made to the mock object, and in this case, we want to ensure that the save method was never called when an invalid request is provided.
       // never() expects zero calls
       // .save() is the method we are checking for calls
       // any() whatever argument was passed to the save method, we don't care about the specific argument in this case, we just want to ensure that it was never called. the argument can be even null!
    }
// =============================================================================================


    @Test 
    void testDeleteReminder() {
        // 1. pretend reminder "1" exists and gets deleted
        when(repo.deleteById("1")).thenReturn(true);  
        // 2. call the method being tested
        service.deleteReminder("1");                
        // 3. check the service asked the repo to delete "1"
        verify(repo).deleteById("1");                       
    }

    @Test void testDeleteReminderNotFound() {
        // 1. pretend there is no reminder "1"
        when(repo.deleteById("1")).thenReturn(false);
        // 2. expect this exception
        assertThrows(ReminderNotFoundException.class, () -> service.deleteReminder("1"));
        // 3. check a delete was attempted
        verify(repo).deleteById("1");
    }

    @Test 
    void testGetAllRemindersWithoutDueBefore() {
        Reminder r1 = new Reminder("1", "Reminder 1", DUE_AT, null);
        Reminder r2 = new Reminder("2", "Reminder 2", DUE_AT.plusDays(1), SENT_AT);
        Reminder r3 = new Reminder("3", "Reminder 3", DUE_AT.minusDays(1), null);

        when(repo.findAllDueBefore(null)).thenReturn(Arrays.asList(r1, r2, r3));

        ReminderList result = service.getAllReminders(null);
        assertEquals(List.of(r3, r1), result.reminders());
    }

    @Test 
    void testGetAllRemindersWithDueBefore() {
        OffsetDateTime dueBefore = DUE_AT.plusHours(1);

        Reminder r1 = new Reminder("1", "Reminder 1", DUE_AT, null);
        Reminder r2 = new Reminder("2", "Reminder 2", DUE_AT.plusDays(1), SENT_AT);
        Reminder r3 = new Reminder("3", "Reminder 3", DUE_AT.minusDays(1), null);

        when(repo.findAllDueBefore(dueBefore)).thenReturn(Arrays.asList(r1, r2, r3));

        ReminderList result = service.getAllReminders(dueBefore);
        assertEquals(List.of(r3,r1), result.reminders());
    }


    @Test 
    void testGetPersonReminders() {
        Reminder r1 = new Reminder("1", "Reminder 1", DUE_AT, null);
        Reminder r2 = new Reminder("2", "Reminder 2", DUE_AT.plusDays(1), SENT_AT);
        Reminder r3 = new Reminder("3", "Reminder 3", DUE_AT.minusDays(1), null);

        when(repo.findAll()).thenReturn(Arrays.asList(r1, r2, r3));

        ReminderList result = service.getPersonReminders();
        assertEquals(List.of(r3, r1, r2), result.reminders());
    }


    @Test
    void testPatchReminders() {
        Reminder oldReminder = new Reminder("1", "Old content", DUE_AT, null);
        when(repo.findById("1")).thenReturn(Optional.of(oldReminder));
        when(repo.update(any(Reminder.class))).thenReturn(true);

        Reminder result = service.patchReminders("1");
        assertNotNull(result.sentAt());
        assertEquals(oldReminder.id(), result.id());
        assertEquals(oldReminder.content(), result.content());
        assertEquals(oldReminder.dueAt(), result.dueAt());
     
        verify(repo).update(result);
    }

    @Test
    void testPatchRemindersNotFound() {
        when(repo.findById("1")).thenReturn(Optional.empty());

        assertThrows(ReminderNotFoundException.class, () -> service.patchReminders("1"));
        verify(repo, never()).update(any());
    }

        @Test
    void testPatchRemindersDeletedMeanwhile() {
        Reminder old = new Reminder("1", "Old content", DUE_AT, null);
        when(repo.findById("1")).thenReturn(Optional.of(old));
        when(repo.update(any(Reminder.class))).thenReturn(false);

        assertThrows(ReminderNotFoundException.class, () -> service.patchReminders("1"));
    }

// ================= Parameterized test for patchRemindersUser ==========================
     static List<Arguments> patchCases() {  //Arguments is a ready-made type from JUnit
        OffsetDateTime newDueAt = DUE_AT.plusDays(1);

        return List.of(
                // sent content, sent dueAt, expected content, expected dueAt
                Arguments.of("New content", null,     "New content", DUE_AT),
                Arguments.of(null,          newDueAt, "Old content", newDueAt),
                Arguments.of("New content", newDueAt, "New content", newDueAt));
    }

    @ParameterizedTest
    @MethodSource("patchCases")
    void testPatchRemindersUser(String content, OffsetDateTime dueAt, String expectedContent, OffsetDateTime expectedDueAt) {
        Reminder oldReminder = new Reminder("1", "Old content", DUE_AT, SENT_AT);

        when(repo.findById("1")).thenReturn(Optional.of(oldReminder));
        when(repo.update(any(Reminder.class))).thenReturn(true);

        Reminder result = service.patchRemindersUser("1", new ReminderPatchRequest(content, dueAt));

        assertEquals(expectedContent, result.content());
        assertEquals(expectedDueAt, result.dueAt());
        assertNull(result.sentAt());
        verify(repo).update(result);
    }
// ======================================================================================

    @Test
    void testPatchRemindersUserNullRequest() {
        assertThrows(InvalidReminderException.class, 
                () -> service.patchRemindersUser("1", null));

        verify(repo, never()).update(any());
    }

    @Test
    void testPatchRemindersUserNotFound() {
        when(repo.findById("1")).thenReturn(Optional.empty());

        assertThrows(ReminderNotFoundException.class,
                () -> service.patchRemindersUser("1", new ReminderPatchRequest("New content", DUE_AT)));
        verify(repo, never()).update(any());
    }

    @Test
    void testPatchRemindersUserDeletedMeanwhile() {
        Reminder oldReminder = new Reminder("1", "Old content", DUE_AT, null);
        when(repo.findById("1")).thenReturn(Optional.of(oldReminder));
        when(repo.update(any(Reminder.class))).thenReturn(false);

        assertThrows(ReminderNotFoundException.class,
                () -> service.patchRemindersUser("1", new ReminderPatchRequest("New content", null)));
    }
}