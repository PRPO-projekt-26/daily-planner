package si.skupina7.cdi;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import si.skupina7.cdi.exceptions.InvalidReminderException;
import si.skupina7.cdi.exceptions.ReminderNotFoundException;
import si.skupina7.cdi.model.ReminderPatchRequest;
import si.skupina7.cdi.model.ReminderRequest;
import si.skupina7.persistence.ReminderPersistenceService;
import si.skupina7.persistence.model.Reminder;


@ExtendWith (MockitoExtension.class)
public class ReminderServiceImplTest {

    private static final OffsetDateTime DUE_AT = OffsetDateTime.parse("2026-12-05T13:14:00+01:00");
    private static final OffsetDateTime SENT_AT = OffsetDateTime.parse("2026-12-07T13:14:00+01:00");
    private static final String USER = "user-1";



    @Mock
    ReminderPersistenceService persistence;

    @InjectMocks
    ReminderServiceImpl service;

    // TODO (user management): commented out, needs the userId version of the persistence mocks
    /*
    @Test
    void testCreateReminder(){
        when(persistence.save(USER,any(Reminder.class))).thenAnswer(call -> call.getArgument(0));

        Reminder result = service.createReminder(USER,new ReminderRequest("Test reminder", DUE_AT));

        assertNotNull(result.id());
        assertEquals("Test reminder", result.content());
        assertEquals(DUE_AT, result.dueAt());
        assertNull(result.sentAt());
        verify(persistence).save(USER,result);
    }
    */


    // ================ Parameterized test for invalid reminder requests ==========================
    static List<ReminderRequest> invalidReminderRequests() {
        return Arrays.asList(
                null,
                new ReminderRequest(null, DUE_AT),
                new ReminderRequest("Invalid dueAt", null));
    }

    // TODO (user management): commented out, needs the userId version of the persistence mocks
    /*
    @ParameterizedTest
    @MethodSource ("invalidReminderRequests")
    void testCreateReminderInvalid(ReminderRequest request){
        assertThrows(InvalidReminderException.class, () -> service.createReminder(USER,request));
       verify(persistence, never()).save(USER,any());

       // verify(persistence, ...) checks which calls were made to the mock object, and in this case, we want to ensure that the save method was never called when an invalid request is provided.
       // never() expects zero calls
       // .save() is the method we are checking for calls
       // any() whatever argument was passed to the save method, we don't care about the specific argument in this case, we just want to ensure that it was never called. the argument can be even null!
    }


    @Test
    void testDeleteReminder() {
        // 1. pretend reminder "1" exists and gets deleted
        when(persistence.delete("1")).thenReturn(true);
        // 2. call the method being tested
        service.deleteReminder("1");
        // 3. check the service asked the repo to delete "1"
        verify(persistence).delete("1");
    }

    @Test void testDeleteReminderNotFound() {
        // 1. pretend there is no reminder "1"
        when(persistence.delete("1")).thenReturn(false);
        // 2. expect this exception
        assertThrows(ReminderNotFoundException.class, () -> service.deleteReminder("1"));
        // 3. check a delete was attempted
        verify(persistence).delete("1");
    }

     */

    // =============================================================================================

    @Test
    void testGetAllRemindersWithoutDueBefore() {
        Reminder r1 = new Reminder("1", "Reminder 1", DUE_AT, null);
        Reminder r2 = new Reminder("2", "Reminder 2", DUE_AT.plusDays(1), SENT_AT);
        Reminder r3 = new Reminder("3", "Reminder 3", DUE_AT.minusDays(1), null);

        when(persistence.findAllDueAtBefore(null)).thenReturn(Arrays.asList(r1, r2, r3));

        List<Reminder> result = service.getAllReminders(null);
        assertEquals(List.of(r3, r1), result);
    }

    @Test
    void testGetAllRemindersWithDueBefore() {
        OffsetDateTime dueBefore = DUE_AT.plusHours(1);

        Reminder r1 = new Reminder("1", "Reminder 1", DUE_AT, null);
        Reminder r2 = new Reminder("2", "Reminder 2", DUE_AT.plusDays(1), SENT_AT);
        Reminder r3 = new Reminder("3", "Reminder 3", DUE_AT.minusDays(1), null);

        when(persistence.findAllDueAtBefore(dueBefore)).thenReturn(Arrays.asList(r1, r2, r3));

        List<Reminder> result = service.getAllReminders(dueBefore);
        assertEquals(List.of(r3,r1), result);
    }


    // TODO (user management): commented out, the service now reads persistence.findAllForUser(USER)
    /*
    @Test
    void testGetPersonReminders() {
        Reminder r1 = new Reminder("1", "Reminder 1", DUE_AT, null);
        Reminder r2 = new Reminder("2", "Reminder 2", DUE_AT.plusDays(1), SENT_AT);
        Reminder r3 = new Reminder("3", "Reminder 3", DUE_AT.minusDays(1), null);

        when(persistence.findAll()).thenReturn(Arrays.asList(r1, r2, r3));

        List<Reminder> result = service.getPersonReminders(USER);
        assertEquals(List.of(r3, r1, r2), result);
    }
    */


    // Helper that simulates updating a reminder through the persistence service.
    private void mockUpdate(Reminder old) {
        when(persistence.update(eq("1"), any())).thenAnswer(call -> {
            UnaryOperator<Reminder> change = call.getArgument(1);
            return Optional.of(change.apply(old));
        });
    }


    @Test
    void testPatchReminders() {
        Reminder oldReminder = new Reminder("1", "Old content", DUE_AT, null);
        mockUpdate(oldReminder);


        Reminder result = service.patchReminders("1");
        assertNotNull(result.sentAt());
        assertEquals(oldReminder.id(), result.id());
        assertEquals(oldReminder.content(), result.content());
        assertEquals(oldReminder.dueAt(), result.dueAt());

    }

    @Test
    void testPatchRemindersNotFound() {
        when(persistence.update(eq("1"), any())).thenReturn(Optional.empty());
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

    // TODO (user management): commented out, the service now calls persistence.updateForUser(...)
    /*
    @ParameterizedTest
    @MethodSource("patchCases")
    void testPatchRemindersUser(String content, OffsetDateTime dueAt, String expectedContent, OffsetDateTime expectedDueAt) {
        mockUpdate(new Reminder("1", "Old content", DUE_AT, SENT_AT));

        Reminder result = service.patchRemindersUser(USER,"1", new ReminderPatchRequest(content, dueAt));

        assertEquals(expectedContent, result.content());
        assertEquals(expectedDueAt, result.dueAt());
        assertNull(result.sentAt());
    }
    */
// ======================================================================================

    @Test
    void testPatchRemindersUserNullRequest() {
        assertThrows(InvalidReminderException.class,
                () -> service.patchRemindersUser(USER,"1", null));

        verify(persistence, never()).update(any(), any());
    }

    // TODO (user management): commented out, the service now calls persistence.updateForUser(...)
    /*
    @Test
    void testPatchRemindersUserNotFound() {
        when(persistence.update(eq("1"), any())).thenReturn(Optional.empty());

        assertThrows(ReminderNotFoundException.class,
                () -> service.patchRemindersUser(USER,"1", new ReminderPatchRequest("New content", DUE_AT)));
    }
    */
}
