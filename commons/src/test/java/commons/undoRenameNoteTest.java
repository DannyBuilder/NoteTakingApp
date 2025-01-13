
package commons;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UndoRenameNoteTest {

    @Test
    void testUndoRenameNoteInitialization() {
        // Arrange
        String previousName = "Old Note Name";
        long noteId = 12345L;

        // Act
        undoRenameNote undoRename = new undoRenameNote(previousName, noteId);

        // Assert
        assertEquals(noteId, undoRename.getId(), "The ID should match the one provided.");
        assertEquals(previousName, undoRename.getValue(), "The value should match the previous name.");
        assertEquals("Note renamed from " + previousName, undoRename.getDescription(), "The description should correctly reflect the rename.");
    }

    @Test
    void testUndoRenameNoteToString() {
        // Arrange
        String previousName = "Another Old Name";
        long noteId = 67890L;
        undoRenameNote undoRename = new undoRenameNote(previousName, noteId);

        // Act
        String undoRenameString = undoRename.toString();

        // Assert
        assertTrue(undoRenameString.contains("id=67890"), "The string representation should include the ID.");
        assertTrue(undoRenameString.contains("description=Note renamed from Another Old Name"), "The string representation should include the correct description.");
        assertTrue(undoRenameString.contains("value=Another Old Name"), "The string representation should include the correct value.");
    }

    @Test
    void testUndoRenameNoteEqualsAndHashCode() {
        // Arrange
        String previousName = "Sample Name";
        long noteId = 112233L;

        undoRenameNote undoRename1 = new undoRenameNote(previousName, noteId);
        undoRenameNote undoRename2 = new undoRenameNote(previousName, noteId);
        undoRenameNote undoRename3 = new undoRenameNote("Different Name", noteId);

        // Act & Assert
        assertEquals(undoRename1, undoRename2, "Two undoRenameNote objects with the same data should be equal.");
        assertNotEquals(undoRename1, undoRename3, "Two undoRenameNote objects with different data should not be equal.");
        assertEquals(undoRename1.hashCode(), undoRename2.hashCode(), "Hash codes for equal objects should be the same.");
    }

    @Test
    void testUndoRenameNoteWithNullValue() {
        // Arrange
        String previousName = null;
        long noteId = 99999L;

        // Act
        undoRenameNote undoRename = new undoRenameNote(previousName, noteId);

        // Assert
        assertEquals(noteId, undoRename.getId(), "The ID should match the one provided.");
        assertNull(undoRename.getValue(), "The value should be null when initialized with null.");
        assertEquals("Note renamed from null", undoRename.getDescription(), "The description should handle null values correctly.");
    }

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

    @Test
    void testUndoRenameNoteEdgeCases() {
        // Arrange
        String previousName = ""; // Empty string
        long noteId = Long.MAX_VALUE; // Maximum possible ID

        // Act
        undoRenameNote undoRename = new undoRenameNote(previousName, noteId);

        // Assert
        assertEquals(noteId, undoRename.getId(), "The ID should match the maximum possible value.");
        assertEquals(previousName, undoRename.getValue(), "The value should be an empty string.");
        assertEquals("Note renamed from ", undoRename.getDescription(), "The description should correctly handle an empty string.");
    }

    @Test
    void testUndoRenameNoteSpecialCharacters() {
        // Arrange
        String previousName = "Name@123!#$%";
        long noteId = 555L;

        // Act
        undoRenameNote undoRename = new undoRenameNote(previousName, noteId);

        // Assert
        assertEquals(noteId, undoRename.getId(), "The ID should match the one provided.");
        assertEquals(previousName, undoRename.getValue(), "The value should include special characters.");
        assertEquals("Note renamed from Name@123!#$%", undoRename.getDescription(), "The description should correctly handle special characters.");
    }
}