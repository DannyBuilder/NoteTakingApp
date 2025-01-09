package client;

import commons.Collection;
import commons.Note;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;
import java.util.regex.Pattern;

public class NoteUtilities {

    //logger for the exception used in the deleteNote method
    static final Logger logger = LoggerFactory.getLogger(NoteUtilities.class);

    private MainController mainController;
    private UiUtilities uiUtilities;
    private GeneralUtilities generalUtilities;
    private SearchUtilities searchUtilities;

    private final TableView<Note> noteContainer;
    private final TextArea descriptionTextBox;


    public NoteUtilities(TableView<Note> noteContainer, TextArea descriptionTextBox) {
        this.noteContainer = noteContainer;
        this.descriptionTextBox = descriptionTextBox;
    }

    public void setupMainController(MainController mainController) {
        this.mainController = mainController;
    }

    public void setupUiUtilities(UiUtilities uiUtilities) {
        this.uiUtilities = uiUtilities;
    }

    public void setupSearchUtilities(SearchUtilities searchUtilities) {
        this.searchUtilities = searchUtilities;
    }

    public void setupGeneralUtilities(GeneralUtilities generalUtilities) {
        this.generalUtilities = generalUtilities;
    }




    /**
     * This method is used to handle moving a note to a different collection
     * @param selectedCollection
     */
    public void handleMovingNote(Collection selectedCollection){
        Note selectedNote = mainController.getSelectedNote();
        Collection currentCollection = mainController.getCurrentCollection();

        String dataBaseDel = "http://localhost:8080/collections/" +
                currentCollection.getId() + "/notes/" +
                selectedNote.getId();
        String dataBasePost = "http://localhost:8080/collections/" +
                selectedCollection.getId() + "/notes/" +
                selectedNote.getId();
        mainController.restTemplate.delete(dataBaseDel);
        mainController.restTemplate.postForObject(dataBasePost, selectedNote,
                Void.class);
        Note temp = selectedNote;
        mainController.selectCollection(selectedCollection.getId().toString());
        temp.setTitle(generalUtilities.generateNewTitle(temp.getTitle()));
        temp.setPosition(selectedCollection.getNotes().size() +  1);
        updateNoteInDatabase(temp);
        uiUtilities.refreshNotes();
    }

    /**
     * this method updates the positions of notes
     * in a collection and pushes them to the database
     */
    public void updatePosition(){
        String dataBaseUrl = "http://localhost:8080/notes";
        ObservableList<Note> notes = noteContainer.getItems();
        for(int i = 0; i < notes.size(); i++){
            notes.get(i).setPosition(i);
            mainController.restTemplate.put(dataBaseUrl + "/" + notes.get(i).getId(), notes.get(i));
        }
    }

    /**
     * Deletes the specified note from the database and refreshes the notes table.
     * It sends a request to delete only one, specific note.
     * @param note The note to be deleted.
     */
    public void deleteNote(Note note){

        Collection currentCollection = mainController.getCurrentCollection();

        long id = note.getId();

        currentCollection.removeNote(note); // fixes an important problem

        String dataBaseNoteDelete = "http://localhost:8080/collections/" + currentCollection.getId() + "/notes/" + id;
        String database = "http://localhost:8080/notes/" +id;
        try {
            mainController.restTemplate.delete(dataBaseNoteDelete);
            mainController.restTemplate.delete(database);
            System.out.println("Successfully deleted note with ID: " + id);
        } catch (Exception e) {
            logger.error("Failed to delete note with ID: {}", id, e);
        }
        uiUtilities.refreshNotes();
    }

    /**
     * This method complements the refreshNotes method and fetches all the titles in DB
     * @return an array of titles of all the notes
     */
    public Note[] getNotesDB(){
        String dataBase = "http://localhost:8080/notes";
        return mainController.restTemplate.getForObject(dataBase, Note[].class);
    }

    /**
     * Saves the selectedNote to database
     * (part of function taken from handleEditTextFieldAction)
     * This function can also be invoked by saving via the MenuBar > File > Save
     */
    public void saveNoteToDatabase(){
        Note selectedNote = mainController.getSelectedNote();
        selectedNote.setText(descriptionTextBox.getText());
        String dataBase = "http://localhost:8080/notes";
        mainController.restTemplate.postForObject(dataBase, selectedNote, Void.class);
    }

    public Note findNoteByTitle(String title) {
        return searchUtilities.getAllNotes().stream()
                .filter(note -> note.getTitle().equalsIgnoreCase(title))
                .findFirst()
                .orElse(null);
    }

    /**
     * Updates the specified note in the database.
     * Sends a POST request to the server with the updated note data.
     * @param oldTitle change from oldTitle
     * @param newTitle change to newTitle
     */
    void updateNoteReferences(String oldTitle, String newTitle) {
        for (Note note : searchUtilities.getAllNotes()) {
            String updatedText = note.getText().replaceAll(
                    "\\[\\[" + Pattern.quote(oldTitle) + "\\]\\]",
                    "[[" + newTitle + "]]"
            );
            if (!updatedText.equals(note.getText())) {
                note.setText(updatedText);
                updateNoteInDatabase(note);
            }
        }
    }

    public void updateNoteInDatabase(Note note) {
        String dataBase = "http://localhost:8080/notes";
        try {
            mainController.restTemplate.postForObject(dataBase, note, Void.class);
            System.out.println("Updated note with ID: " + note.getId());

        } catch (Exception e) {
            logger.error("Failed to update note with ID: {}", note.getId(), e);
        }
    }


    /**
     * Fetches note from DB by Id
     * @param id the unique ID of the note
     * @return the Note fetched
     */
    public Note getNoteById(Long id) {
        try {
            String url = "http://localhost:8080/notes/" + id;
            return mainController.restTemplate.getForObject(url, Note.class);
        } catch (Exception e) {
            System.err.println("Failed to fetch note with ID: " + id);
            return null;
        }
    }



}
