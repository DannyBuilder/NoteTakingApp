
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
        undoRenameNote undoRename1 = new undoRenameNote(previousName, noteId1);
        undoRenameNote undoRename2 = new undoRenameNote(previousName, noteId2);

        // Assert
        assertNotEquals(undoRename1, undoRename2, "UndoRenameNote objects with different IDs should not be equal.");
    }




}