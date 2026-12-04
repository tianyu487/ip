package littledaisy.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import littledaisy.exception.LittleDaisyException;

/**
 * Tests how a {@link Deadline} is created, displayed, and compared for duplicates.
 */
class DeadlineTest {
    private static final LocalDate SEP_25 = LocalDate.of(2026, 9, 25);

    @Test
    void toString_notDoneAndDone_typeIconStatusAndReadableDateShown() {
        Deadline deadline = new Deadline("submit report", SEP_25);

        assertEquals("[D][ ] submit report (by: Sep 25 2026)", deadline.toString());
        deadline.markAsDone();
        assertEquals("[D][X] submit report (by: Sep 25 2026)", deadline.toString());
    }

    @Test
    void fromInput_notARealCalendarDate_exceptionWithFormatHintThrown() {
        // 2026 is not a leap year, so 29 February does not exist.
        LittleDaisyException e = assertThrows(LittleDaisyException.class,
                () -> Deadline.fromInput("submit report", "2026-02-29"));

        assertTrue(e.getMessage().contains("yyyy-MM-dd"));
    }

    @Test
    void hasSameDetails_sameDescriptionIgnoringCaseAndSameDate_duplicateFound() {
        Deadline original = new Deadline("Submit Report", SEP_25);

        assertTrue(original.hasSameDetails(new Deadline("submit report", SEP_25)));
    }

    @Test
    void hasSameDetails_sameDescriptionButDifferentDate_notDuplicate() {
        Deadline original = new Deadline("submit report", SEP_25);

        assertFalse(original.hasSameDetails(new Deadline("submit report", SEP_25.plusDays(1))));
    }

    @Test
    void hasSameDetails_doneAndNotDoneCopies_duplicateFound() {
        // Completion status is deliberately ignored, so a finished task still blocks a re-add.
        Deadline done = new Deadline("submit report", SEP_25);
        done.markAsDone();

        assertTrue(done.hasSameDetails(new Deadline("submit report", SEP_25)));
    }

    @Test
    void hasSameDetails_todoWithSameDescription_notDuplicate() {
        Deadline deadline = new Deadline("submit report", SEP_25);

        assertFalse(deadline.hasSameDetails(new Todo("submit report")));
        assertFalse(deadline.hasSameDetails(null));
    }
}
