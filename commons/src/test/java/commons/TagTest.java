package commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Objects;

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
}