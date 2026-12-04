package littledaisy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * End-to-end tests that drive littleDaisy through {@link LittleDaisy#getResponse(String)},
 * the same entry point the GUI uses.
 */
class LittleDaisyTest {
    @TempDir
    Path tempDirectory;

    @Test
    void getResponse_addListFindAndError_responsesReflectCommands() {
        LittleDaisy littleDaisy = new LittleDaisy(tempDirectory.resolve("tasks.txt"));

        assertTrue(littleDaisy.getResponse("todo Finish GUI").contains("Finish GUI"));
        assertTrue(littleDaisy.getResponse("list").contains("1.[T][ ] Finish GUI"));
        assertTrue(littleDaisy.getResponse("find gui").contains("Finish GUI"));
        assertTrue(littleDaisy.getResponse("dance").startsWith("OOPS!!!"));
    }

    @Test
    void getResponse_savedTask_newInstanceLoadsTask() {
        Path dataFile = tempDirectory.resolve("tasks.txt");
        LittleDaisy firstInstance = new LittleDaisy(dataFile);
        firstInstance.getResponse("deadline submit /by 2026-09-04");

        LittleDaisy reloadedInstance = new LittleDaisy(dataFile);

        assertTrue(reloadedInstance.getResponse("list").contains("submit (by: Sep 4 2026)"));
    }

    @Test
    void getResponse_markUnmarkAndDelete_responsesReflectChanges() {
        LittleDaisy littleDaisy = new LittleDaisy(tempDirectory.resolve("tasks.txt"));
        littleDaisy.getResponse("todo Finish GUI");

        assertTrue(littleDaisy.getResponse("mark 1").contains("[T][X] Finish GUI"));
        assertTrue(littleDaisy.getResponse("unmark 1").contains("[T][ ] Finish GUI"));
        assertTrue(littleDaisy.getResponse("delete 1").contains("Now you have 0 tasks"));
    }

    @Test
    void getResponse_help_commandReferenceReturned() {
        LittleDaisy littleDaisy = new LittleDaisy(tempDirectory.resolve("tasks.txt"));

        String response = littleDaisy.getResponse("help");

        assertTrue(response.contains("todo <description>"));
        assertTrue(response.contains("deadline <description> /by <yyyy-MM-dd>"));
        assertTrue(response.contains("bye"));
    }

    @Test
    void getResponse_duplicateTask_errorReturnedAndListUnchanged() {
        LittleDaisy littleDaisy = new LittleDaisy(tempDirectory.resolve("tasks.txt"));
        littleDaisy.getResponse("todo Read book");

        String response = littleDaisy.getResponse("todo read BOOK");

        assertTrue(response.startsWith("OOPS!!!"));
        assertTrue(response.contains("already in your list"));
        assertTrue(littleDaisy.getResponse("list").contains("1.[T][ ] Read book"));
    }

    @Test
    void getWelcomeMessage_corruptedDataFile_greetingIncludesErrorAndListStartsEmpty()
            throws IOException {
        Path dataFile = tempDirectory.resolve("tasks.txt");
        Files.writeString(dataFile, "T\t0\tfine\nnot a task record\n", StandardCharsets.UTF_8);

        LittleDaisy littleDaisy = new LittleDaisy(dataFile);

        String welcome = littleDaisy.getWelcomeMessage();
        assertTrue(welcome.startsWith("Hello! I'm"));
        assertTrue(welcome.contains("OOPS!!! Saved task data is invalid at line 2."));
        // The whole file is rejected, so even the valid first record is not loaded.
        assertFalse(littleDaisy.getResponse("list").contains("fine"));
    }

    @Test
    void getWelcomeMessage_validDataFile_greetingOnly() {
        LittleDaisy littleDaisy = new LittleDaisy(tempDirectory.resolve("tasks.txt"));

        assertFalse(littleDaisy.getWelcomeMessage().contains("OOPS"));
    }

    @Test
    void getResponse_event_eventAddedSavedAndListed() {
        Path dataFile = tempDirectory.resolve("tasks.txt");
        LittleDaisy littleDaisy = new LittleDaisy(dataFile);

        String added = littleDaisy.getResponse("event project meeting /from Mon 2pm /to 4pm");

        assertTrue(added.contains("[E][ ] project meeting (from: Mon 2pm to: 4pm)"));
        assertTrue(new LittleDaisy(dataFile).getResponse("list")
                .contains("1.[E][ ] project meeting (from: Mon 2pm to: 4pm)"));
    }

    @Test
    void getResponse_duplicateEventInDifferentCase_errorReturned() {
        LittleDaisy littleDaisy = new LittleDaisy(tempDirectory.resolve("tasks.txt"));
        littleDaisy.getResponse("event project meeting /from Mon 2pm /to 4pm");

        String response = littleDaisy.getResponse("event Project Meeting /from mon 2PM /to 4PM");

        assertTrue(response.contains("already in your list"));
    }

    @Test
    void getResponse_invalidDeadlineDate_errorReturnedAndNothingAdded() {
        LittleDaisy littleDaisy = new LittleDaisy(tempDirectory.resolve("tasks.txt"));

        String response = littleDaisy.getResponse("deadline submit /by next friday");

        assertTrue(response.startsWith("OOPS!!!"));
        assertFalse(littleDaisy.getResponse("list").contains("submit"));
    }

    @Test
    void getResponse_bye_goodbyeReturned() {
        LittleDaisy littleDaisy = new LittleDaisy(tempDirectory.resolve("tasks.txt"));

        assertEquals("Bye. Hope to see you again soon!", littleDaisy.getResponse("bye"));
    }
}
