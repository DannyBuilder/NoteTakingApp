package client;

import commons.Note;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NoteServiceTest {

    private NoteService noteService = new NoteService();
    @Test
    void filtering() {
        Note n1 = new Note();
        n1.setTitle("This is test text");
        n1.setText("This is a test title");
        Note n2 = new Note();
        n2.setTitle("Cosine^2");
        n2.setText("Sin^2");

        ArrayList<Note> notess = new ArrayList<>();
        notess.add(n1);
        notess.add(n2);
        ObservableList<Note> notes = FXCollections.observableArrayList(notess);
        ArrayList<Note> expectedNotes = new ArrayList<>();
        expectedNotes.add(n1);
        assertEquals(expectedNotes, noteService.filtering(notes,"Sin"));
    }

    @Test
    void highlightTextInNotes() {
        Note n1 = new Note();
        n1.setTitle("This is test text");
        n1.setText("This is a test title");
        assertEquals(noteService.highlightTextInNotes(n1,"test"),
                "This is a <mark>test</mark> title");
    }

    @Test
    void highlightTextInNotesNoMatch() {
        Note n1 = new Note();
        n1.setTitle("This is test text");
        n1.setText("This is a test title");
        assertEquals(noteService.highlightTextInNotes(n1,"testt"),
                "This is a test title");
    }

    @Test
    void highlightTextInNotesURL() {
        Note n1 = new Note();
        n1.setTitle("This is test text");
        n1.setText("(testURL)");
        assertEquals(noteService.highlightTextInNotes(n1,"test"),
                "(testURL)");
    }
}