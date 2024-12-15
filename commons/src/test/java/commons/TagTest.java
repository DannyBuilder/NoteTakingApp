package commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TagTest {

    private static Tag tag1;
    private static Tag tag2;
    private static Tag tag3;

    private static Tag tag4;

    @BeforeEach
    void setUp() {
        tag1 = new Tag();
        tag2 = new Tag("Note", "Red");
        tag3 = new Tag("Note-3", "Yellow");
        tag4 = new Tag(tag2); // Copy constructor

    }
    @Test
    void testIDGenerator() {
        assertNull(tag1.getId());
    }

    @Test
    void testConstructorAndGetName() {
        assertEquals(tag2.getName(), "Note");
    }

    @Test
    void testSettersAndGetters() {
        tag1.setName("Note-2");
        tag1.setColor("Blue");
        assertEquals(tag1.getColor() + " " + tag1.getName(), "Blue Note-2");
    }

    @Test
    void testEquals() {
        tag2.setName("Note-3");
        tag2.setColor("Yellow");
        assertEquals(tag2, tag3);
    }

    @Test
    void testNotEquals() {
        tag2.setColor("Green");
        assertNotEquals(tag2, tag3);
    }

    @Test
    void testHashCode() {
        assertEquals(tag2.hashCode(), tag4.hashCode());
    }

    @Test
    void testHashCodeV2() {
        tag2.setColor("Blue");
        assertNotEquals(tag2.hashCode(), tag3.hashCode());
    }

    @Test
    void testToString() {
        String expected = "Tag{id=null, name='Note', color='Red'}";
        assertEquals(expected, tag2.toString());
    }

    @Test
    void testCopyConstructor() {
        assertEquals(tag2.getName(), tag4.getName());
        assertEquals(tag2.getColor(), tag4.getColor());
    }

    @Test
    void testSetAndGetId() {
        tag1.setId(100L);
        assertEquals(100L, tag1.getId());
    }

    @Test
    void testEqualsWithNull() {
        Tag tagWithNulls = new Tag();
        assertNotEquals(tagWithNulls, tag2);
    }

    @Test
    void testHashCodeWithNullValues() {
        Tag tagWithNulls = new Tag();
        assertEquals(Objects.hash(null, null, null), tagWithNulls.hashCode());
    }

    @Test
    void testAddContentToTag() {
        Content content = new Content();
        content.setText("Sample Content");

        Set<Content> contents = new HashSet<>();
        contents.add(content);

        tag1.setContents(contents);

        assertTrue(tag1.getContents().contains(content));
        assertEquals(1, tag1.getContents().size());
    }

    @Test
    void testAddMultipleContentsToTag() {
        Content content1 = new Content();
        content1.setText("Content 1");

        Content content2 = new Content();
        content2.setText("Content 2");

        Set<Content> contents = new HashSet<>();
        contents.add(content1);
        contents.add(content2);

        tag1.setContents(contents);

        assertTrue(tag1.getContents().contains(content1));
        assertTrue(tag1.getContents().contains(content2));
    }

    @Test
    void testRemoveContentFromTag() {
        Content content = new Content();
        content.setText("Sample Content");

        tag1.getContents().add(content);
        assertTrue(tag1.getContents().contains(content));

        tag1.getContents().remove(content);
        assertFalse(tag1.getContents().contains(content));
    }

    @Test
    void testContents() {
        Content content = new Content();
        content.setText("Sample Content");

        tag1.getContents().add(content);
        content.getTags().add(tag1);

        assertTrue(tag1.getContents().contains(content));
        assertTrue(content.getTags().contains(tag1));
    }

    @Test
    void testNullNameOrColor() {
        tag1.setName(null);
        tag1.setColor(null);
        assertNull(tag1.getName());
        assertNull(tag1.getColor());
    }


    @Test
    void testAddNoteToTag() {
        Note note = new Note();
        note.setTitle("Sample Note");

        Set<Note> notes = new HashSet<>();
        notes.add(note);

        tag1.setNotes(notes);

        assertTrue(tag1.getNotes().contains(note));
        assertEquals(1, tag1.getNotes().size());
    }

    @Test
    void testAddMultipleNotesToTag() {
        Note note1 = new Note();
        note1.setTitle("Note 1");

        Note note2 = new Note();
        note2.setTitle("Note 2");

        Set<Note> notes = new HashSet<>();
        notes.add(note1);
        notes.add(note2);

        tag1.setNotes(notes);

        assertTrue(tag1.getNotes().contains(note1));
        assertTrue(tag1.getNotes().contains(note2));
    }

    @Test
    void testRemoveNoteFromTag() {
        Note note = new Note();
        note.setTitle("Sample Note");

        tag1.getNotes().add(note);
        assertTrue(tag1.getNotes().contains(note));

        tag1.getNotes().remove(note);
        assertFalse(tag1.getNotes().contains(note));
    }

    @Test
    void testRelateNoteAndTagBidirectionally() {
        Note note = new Note();
        note.setTitle("Bidirectional Note");

        tag1.getNotes().add(note);
        note.getTags().add(tag1);

        assertTrue(tag1.getNotes().contains(note));
        assertTrue(note.getTags().contains(tag1));
    }

    @Test
    void testNullNotesInTag() {
        tag1.setNotes(null);
        assertNull(tag1.getNotes());
    }

    @Test
    void testEmptyNotesInTag() {
        tag1.setNotes(new HashSet<>());
        assertTrue(tag1.getNotes().isEmpty());
    }




}