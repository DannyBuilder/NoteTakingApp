package commons;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ContentTest {

    @Test
    void getContentID() {
        Content content = new Content();
        content.setContentID(1L);
        assertEquals(1L, content.getContentID());
    }

    @Test
    void setContentID() {
        Content content = new Content();
        content.setContentID(2L);
        assertEquals(2L, content.getContentID());
    }

    @Test
    void getText() {
        Content content = new Content();
        content.setText("Sample Text");
        assertEquals("Sample Text", content.getText());
    }


}
