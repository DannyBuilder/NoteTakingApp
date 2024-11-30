package server.api;

import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import server.SomeController;
import server.database.NoteRepositoryTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SomeControllerTest {
    public NoteRepositoryTest noteRepositoryTest;
    public Note note;
    public SomeController controllerTest;
 @BeforeEach
 void setUp() {
     note = new Note();
     note.setTitle("sec(2)");
     note.setText("csec(3)");
     noteRepositoryTest = new NoteRepositoryTest();
     controllerTest = new SomeController(noteRepositoryTest);
 }

    @Test
    void fileDB() {
     controllerTest.fileDB(note);
     assertNotNull(noteRepositoryTest.findAll());
    }

    @Test
    void getNotesTest() {
        controllerTest.fileDB(note);
        assertEquals(List.of(note),controllerTest.getNotes());

    }

    @Test
    void deleteAllNotes() {
     controllerTest.fileDB(note);
     controllerTest.deleteAllNotes();
     assertEquals(List.of(),controllerTest.getNotes());
    }
}