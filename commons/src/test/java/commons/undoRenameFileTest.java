package commons;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class UndoRenameFileTest {




    @Test
    public void testUndoRenameFileInequality() {
        // Arrange
        long noteId1 = 1;
        long noteId2 = 2;
        String oldFileName1 = "old_name.txt";
        String oldFileName2 = "another_old_name.txt";

        EmbeddedFile file1 = new EmbeddedFile();
        file1.setId(100L);
        file1.setName("new_name.txt");

        EmbeddedFile file2 = new EmbeddedFile();
        file2.setId(101L);
        file2.setName("different_name.txt");

        UndoRenameFile undoAction1 = new UndoRenameFile(file1, oldFileName1, noteId1);
        UndoRenameFile undoAction2 = new UndoRenameFile(file2, oldFileName2, noteId2);

        // Act & Assert
        assertNotEquals(undoAction1, undoAction2);
    }

    @Test
    public void testHashCodeConsistency() {
        // Arrange
        long noteId = 1;
        String oldFileName = "old_name.txt";
        EmbeddedFile file = new EmbeddedFile();
        file.setId(100L);
        file.setName("new_name.txt");

        UndoRenameFile undoAction = new UndoRenameFile(file, oldFileName, noteId);

        // Act
        int hashCode1 = undoAction.hashCode();
        int hashCode2 = undoAction.hashCode();

        // Assert
        assertEquals(hashCode1, hashCode2);
    }

    @Test
    public void testNullEquality() {
        // Arrange
        long noteId = 1;
        String oldFileName = "old_name.txt";
        EmbeddedFile file = new EmbeddedFile();
        file.setId(100L);
        file.setName("new_name.txt");

        UndoRenameFile undoAction = new UndoRenameFile(file, oldFileName, noteId);

        // Act & Assert
        assertNotEquals(undoAction, null);
    }

    @Test
    public void testDifferentClassEquality() {
        // Arrange
        long noteId = 1;
        String oldFileName = "old_name.txt";
        EmbeddedFile file = new EmbeddedFile();
        file.setId(100L);
        file.setName("new_name.txt");

        UndoRenameFile undoAction = new UndoRenameFile(file, oldFileName, noteId);
        Object differentObject = new Object();

        // Act & Assert
        assertNotEquals(undoAction, differentObject);
    }

}
