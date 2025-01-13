package commons;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import commons.EmbeddedFile;
import commons.UndoItem;
import commons.undoRenameFile;

class UndoRenameFileTest {

    @Test
    public void testUndoRenameFileConstructor() {
        // Arrange
        long noteId = 1;
        String oldFileName = "old_name.txt";
        EmbeddedFile file = new EmbeddedFile();
        file.setId(100L);
        file.setName("new_name.txt");

        // Act
        undoRenameFile undoAction = new undoRenameFile(file, oldFileName, noteId);

        // Assert
        assertEquals(noteId, undoAction.getId());
        assertEquals("File 100 renamed from old_name.txt", undoAction.getDescription());
        assertEquals(file, undoAction.getFile());
        assertEquals(oldFileName, undoAction.getValue());
    }

    @Test
    public void testUndoRenameFileToString() {
        // Arrange
        long noteId = 1;
        String oldFileName = "old_name.txt";
        EmbeddedFile file = new EmbeddedFile();
        file.setId(100L);
        file.setName("new_name.txt");

        undoRenameFile undoAction = new undoRenameFile(file, oldFileName, noteId);

        // Act
        String toStringResult = undoAction.toString();

        // Assert
        assertTrue(toStringResult.contains("id=1"));
        assertTrue(toStringResult.contains("description=File 100 renamed from old_name.txt"));
        assertTrue(toStringResult.contains("file=new_name.txt"));
    }

    @Test
    public void testUndoRenameFileEquality() {
        // Arrange
        long noteId = 1;
        String oldFileName = "old_name.txt";
        EmbeddedFile file = new EmbeddedFile();
        file.setId(100L);
        file.setName("new_name.txt");

        undoRenameFile undoAction1 = new undoRenameFile(file, oldFileName, noteId);
        undoRenameFile undoAction2 = new undoRenameFile(file, oldFileName, noteId);

        // Act & Assert
        assertEquals(undoAction1, undoAction2);
    }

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

        undoRenameFile undoAction1 = new undoRenameFile(file1, oldFileName1, noteId1);
        undoRenameFile undoAction2 = new undoRenameFile(file2, oldFileName2, noteId2);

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

        undoRenameFile undoAction = new undoRenameFile(file, oldFileName, noteId);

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

        undoRenameFile undoAction = new undoRenameFile(file, oldFileName, noteId);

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

        undoRenameFile undoAction = new undoRenameFile(file, oldFileName, noteId);
        Object differentObject = new Object();

        // Act & Assert
        assertNotEquals(undoAction, differentObject);
    }

}
