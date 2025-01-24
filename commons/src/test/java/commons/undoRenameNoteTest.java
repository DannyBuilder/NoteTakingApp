
package commons;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UndoRenameNoteTest {


    @Test
    void testUndoRenameNoteDifferentIds() {
        // Arrange
        String previousName = "Test Note";
        long noteId1 = 111L;
        long noteId2 = 222L;

        // Act
        UndoRenameNote undoRename1 = new UndoRenameNote(previousName, noteId1);
        UndoRenameNote undoRename2 = new UndoRenameNote(previousName, noteId2);

        // Assert
        assertNotEquals(undoRename1, undoRename2, "UndoRenameNote objects with different IDs should not be equal.");
    }




}