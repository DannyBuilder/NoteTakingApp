package client;

import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static client.NoteController.allNotes;
import static client.NoteController.handleNumberAssigning;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

public class NoteControllerTests {
    private List<String> titlesWithPrompt;
    private NoteController noteController;

    @BeforeEach
    public void setup(){
        Note note1 = new Note();
        Note note2 = new Note();
        Note note3 = new Note();
        note1.setTitle("Note");
        note2.setTitle("Note");
        note3.setTitle("Note 1");
        noteController = new NoteController(){
            @Override
            public Note[] getNotesCollection(){
                Note[] notes = new Note[3];
                notes[0] = note1;
                notes[1] = note2;
                notes[2] = note3;
                return notes;
            }
            @Override
            public void updateNoteInDatabase(Note note) {
                return;
            }
        };
        String title1 = "Note one";
        String title2 = "Note 1";
        String title4 = "Note 2";
        String title5 = "Note 4";
        String title3 = "Note";
        titlesWithPrompt = new ArrayList<>();
        titlesWithPrompt.add(title1);
        titlesWithPrompt.add(title2);
        titlesWithPrompt.add(title3);
        titlesWithPrompt.add(title4);
        titlesWithPrompt.add(title5);
        note1.setText("[[old]] Note");
        allNotes.add(note1);
    }

    @Test
    public void handleNumberAssigningTest(){
        {
            assertEquals(handleNumberAssigning("Note", titlesWithPrompt), "Note 3");
            assertEquals(handleNumberAssigning("Note two", titlesWithPrompt), "Note two 1");
        }
    }

    @Test
    public void generatingTitlesTest(){
        {
            assertEquals(noteController.generateNewTitle("Note"), "Note 2");
            assertEquals(noteController.generateNewTitle("Note two"), "Note two");
        }
    }

    @Test
    public void updateReferencesTest(){
        {
            String old = "old";
            String newTitle = "new";
            assertEquals(allNotes.getFirst().getText(), "[[old]] Note");
            noteController.updateNoteReferences(old, newTitle);
            assertEquals(allNotes.getFirst().getText(), "[[new]] Note");
        }
    }
}
