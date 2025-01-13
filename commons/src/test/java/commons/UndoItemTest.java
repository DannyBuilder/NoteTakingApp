package commons;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UndoItemTest {

    @Test
    void testConstructorSetsId() {
        UndoItem undoItem = new UndoItem(123L);
        assertEquals(123L, undoItem.getId(), "ID should be set correctly in the constructor");
    }

    @Test
    void testDefaultValues() {
        UndoItem undoItem = new UndoItem(123L);

        assertNull(undoItem.getValue(), "Value should be null by default");
        assertNull(undoItem.getFile(), "File should be null by default");
        assertNull(undoItem.getCollection(), "Collection should be null by default");
        assertEquals(0, undoItem.getPosition(), "Position should be 0 by default");
        assertNull(undoItem.getDescription(), "Description should be null by default");
    }

    @Test
    void testSetAndGetValue() {
        UndoItem undoItem = new UndoItem(123L);
        undoItem.value = "Test Value";
        assertEquals("Test Value", undoItem.getValue(), "Value should match the set value");
    }

    @Test
    void testSetValueNull() {
        UndoItem undoItem = new UndoItem(123L);
        undoItem.value = null;
        assertNull(undoItem.getValue(), "Value should be null when explicitly set to null");
    }

    @Test
    void testSetAndGetFile() {
        UndoItem undoItem = new UndoItem(123L);
        EmbeddedFile file = new EmbeddedFile();
        file.setName("example.txt");
        undoItem.file = file;
        assertSame(file, undoItem.getFile(), "File should match the set EmbeddedFile object");
    }

    @Test
    void testSetFileNull() {
        UndoItem undoItem = new UndoItem(123L);
        undoItem.file = null;
        assertNull(undoItem.getFile(), "File should be null when explicitly set to null");
    }

    @Test
    void testSetAndGetCollection() {
        UndoItem undoItem = new UndoItem(123L);
        Collection collection = new Collection();
        collection.setName("Test Collection");
        undoItem.collection = collection;
        assertSame(collection, undoItem.getCollection(), "Collection should match the set Collection object");
    }

    @Test
    void testSetCollectionNull() {
        UndoItem undoItem = new UndoItem(123L);
        undoItem.collection = null;
        assertNull(undoItem.getCollection(), "Collection should be null when explicitly set to null");
    }

    @Test
    void testSetAndGetPosition() {
        UndoItem undoItem = new UndoItem(123L);
        undoItem.position = 42;
        assertEquals(42, undoItem.getPosition(), "Position should match the set value");
    }

    @Test
    void testSetPositionNegative() {
        UndoItem undoItem = new UndoItem(123L);
        undoItem.position = -1;
        assertEquals(-1, undoItem.getPosition(), "Position should allow negative values");
    }

    @Test
    void testSetAndGetDescription() {
        UndoItem undoItem = new UndoItem(123L);
        undoItem.description = "This is a test description.";
        assertEquals("This is a test description.", undoItem.getDescription(), "Description should match the set value");
    }

    @Test
    void testSetDescriptionNull() {
        UndoItem undoItem = new UndoItem(123L);
        undoItem.description = null;
        assertNull(undoItem.getDescription(), "Description should be null when explicitly set to null");
    }

    @Test
    void testToStringDefaultValues() {
        UndoItem undoItem = new UndoItem(123L);
        String expected = "UndoItem{id=123, description=null, value=null, file=null, collection=null, position=0}";
        assertEquals(expected, undoItem.toString(), "toString should reflect the default state of the UndoItem");
    }

    @Test
    void testToStringWithPopulatedValues() {
        UndoItem undoItem = new UndoItem(123L);
        undoItem.description = "Undo delete note";
        undoItem.value = "Note content";
        undoItem.position = 1;

        EmbeddedFile file = new EmbeddedFile();
        file.setName("file.txt");
        undoItem.file = file;

        Collection collection = new Collection();
        collection.setName("Work Notes");
        undoItem.collection = collection;

        String expected = "UndoItem{id=123, description=Undo delete note, value=Note content, file=file.txt, collection=Work Notes, position=1}";
        assertEquals(expected, undoItem.toString(), "toString should reflect the populated state of the UndoItem");
    }

    @Test
    void testToStringWithPartialValues() {
        UndoItem undoItem = new UndoItem(123L);
        undoItem.description = "Undo move";
        undoItem.position = 3;

        String expected = "UndoItem{id=123, description=Undo move, value=null, file=null, collection=null, position=3}";
        assertEquals(expected, undoItem.toString(), "toString should reflect partial values set on the UndoItem");
    }

    @Test
    void testEqualsAndHashCode() {
        UndoItem undoItem1 = new UndoItem(123L);
        UndoItem undoItem2 = new UndoItem(123L);
        UndoItem undoItem3 = new UndoItem(456L);

        assertEquals(undoItem1, undoItem2, "UndoItems with the same ID should be equal");
        assertNotEquals(undoItem1, undoItem3, "UndoItems with different IDs should not be equal");
        assertEquals(undoItem1.hashCode(), undoItem2.hashCode(), "Equal UndoItems should have the same hashCode");
        assertNotEquals(undoItem1.hashCode(), undoItem3.hashCode(), "Unequal UndoItems should have different hashCodes");
    }

    @Test
    void testEqualsWithNull() {
        UndoItem undoItem = new UndoItem(123L);
        assertNotEquals(null, undoItem, "UndoItem should not be equal to null");
    }

    @Test
    void testEqualsWithDifferentClass() {
        UndoItem undoItem = new UndoItem(123L);
        assertNotEquals(undoItem, new Object(), "UndoItem should not be equal to an object of a different class");
    }
}
