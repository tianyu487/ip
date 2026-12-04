package littledaisy.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests how an {@link Event} is displayed and compared for duplicates.
 */
class EventTest {
    @Test
    void toString_notDoneAndDone_typeIconStatusAndTimeSpanShown() {
        Event event = new Event("project meeting", "Mon 2pm", "4pm");

        assertEquals("[E][ ] project meeting (from: Mon 2pm to: 4pm)", event.toString());
        event.markAsDone();
        assertEquals("[E][X] project meeting (from: Mon 2pm to: 4pm)", event.toString());
    }

    @Test
    void hasSameDetails_sameFieldsInDifferentCase_duplicateFound() {
        Event original = new Event("Project Meeting", "Mon 2PM", "4PM");

        assertTrue(original.hasSameDetails(new Event("project meeting", "mon 2pm", "4pm")));
    }

    @Test
    void hasSameDetails_differentStart_notDuplicate() {
        Event original = new Event("project meeting", "Mon 2pm", "4pm");

        assertFalse(original.hasSameDetails(new Event("project meeting", "Tue 2pm", "4pm")));
    }

    @Test
    void hasSameDetails_differentEnd_notDuplicate() {
        Event original = new Event("project meeting", "Mon 2pm", "4pm");

        assertFalse(original.hasSameDetails(new Event("project meeting", "Mon 2pm", "5pm")));
    }

    @Test
    void hasSameDetails_differentDescription_notDuplicate() {
        Event original = new Event("project meeting", "Mon 2pm", "4pm");

        assertFalse(original.hasSameDetails(new Event("team lunch", "Mon 2pm", "4pm")));
    }
}
