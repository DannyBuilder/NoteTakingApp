package client;

import commons.Collection;
import commons.Note;
import javafx.scene.control.*;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;
import java.util.*;

public class CollectionUtilities {


    public final String defaultCollectionName = "default";

    private NoteUtilities noteUtilities;
    private MainController mainController;

    private final CheckBox searchInAllCheckbox;
    private final TableView<Note> noteContainer;
    private final TextField searchField;
    private final MenuButton collectionMenu;

    public CollectionUtilities(CheckBox searchInAllCheckbox, TableView<Note> noteContainer, TextField searchField, MenuButton collectionMenu) {
        this.searchInAllCheckbox = searchInAllCheckbox;
        this.noteContainer = noteContainer;
        this.searchField = searchField;
        this.collectionMenu = collectionMenu;
    }

    public void setupNoteUtilities(NoteUtilities noteUtilities){
        this.noteUtilities = noteUtilities;
    }

    public void setupMainController(MainController mainController){
        this.mainController = mainController;
    }


    /** Called by collectionSceneController, in order to minimise having to make variable public
     * Deletes the current collection iff the current collection is not default. Warns the client of deleting a collection.
     * By deleting a collection all notes within that collection are lost.
     */
    public void updatePrivateCollectionname() {
        collectionMenu.setText(mainController.getCurrentCollection().getName());
    }

    /**
     * This method is used to delete a collection
     * @param selectedNote1 first Selected note
     * @param temp temporary name
     * @param tempBoolean temporary boolean
     */
    void handleDeletionOfCollection(Note selectedNote1, String temp, boolean tempBoolean){
        int currentSelectionIndex = noteContainer.
                getSelectionModel().getSelectedIndex();
        if(currentSelectionIndex > 0){
            noteContainer.getSelectionModel().select(currentSelectionIndex - 1);
        }else if(currentSelectionIndex == 0){
            noteContainer.getSelectionModel().select(1);
        }
        mainController.setSelectedNote(selectedNote1);
        System.out.println("Selected:\n" + mainController.getSelectedNote() +
                " ID: " + mainController.getSelectedNote().getId());
        searchField.setText("");
        mainController.setSelectedNote(selectedNote1);
        noteUtilities.deleteNote(mainController.getSelectedNote());
        searchField.setText(temp);
        if(currentSelectionIndex > 0){
            noteContainer.getSelectionModel().select(currentSelectionIndex - 1);
        }else if(currentSelectionIndex == 0){
            noteContainer.getSelectionModel().select(0);
        }
        if(mainController.getIsSearching()){
            searchField.clear();
            searchField.setText(temp);
            searchInAllCheckbox.setSelected(tempBoolean);
        }
    }

    /**
     *This method sends a request to database and receive all collections
     * @return an arrayList of collections that are in the database
     */
    public Collection[] getAllCollections(){
        String dataBase = "http://localhost:8080/collections";
        return mainController.restTemplate.getForObject(dataBase, Collection[].class);
    }

    /**
     * Function that gets the collection which contains a given note
     * @param noteId ID of the note for which the collection should be found
     * @return returns the Collection object which is parent to the note
     */
    public Collection getCollectionFromNoteInefficient(int noteId){
        Collection[] allCollt = getAllCollections();
        for (int i = 0; i < allCollt.length; i++) {
            if (allCollt[i].contains(noteId)){
                return allCollt[i];
            }
        }
        return mainController.getDefaultCollection();
    }

    public Note[] getNotesFromCollectionsDatabase() {
        String database = "http://localhost:8080/collections" + "/" + mainController.getCurrentCollection().getId() + "/notes";
        return mainController.restTemplate.getForObject(database, Note[].class);
    }

    /**
     * This method create the default collection when starting the app
     * @return Collection - the default collection which is returned
     */
    public Collection createDefaultCollection() {
        Collection[] collections = getAllCollections();
        Collection defaultCollection = new Collection();
        if(collections.length == 0){
            defaultCollection = new Collection();
            defaultCollection.setName(defaultCollectionName);

            Note[] notesDB = noteUtilities.getNotesDB();
            if (notesDB == null) {
                notesDB = new Note[0];
            }
            List<Note> allNoteList = Arrays.stream(notesDB).toList();
            defaultCollection.setNotes(allNoteList);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Collection> requestEntity = new HttpEntity<>(defaultCollection, headers);

            String database = "http://localhost:8080/collections";
            mainController.restTemplate.postForObject(database, requestEntity, Void.class);
            defaultCollection.setId((long) 1);
        }else{
            for(Collection c : collections){
                if(c.getId() == 1){
                    defaultCollection = c;
                }
            }
        }
        return defaultCollection;
    }

    /**
     * This method fetches all notes of the current collection
     * @return an array of titles of all the notes in the current collection
     */
    public Note[] getNotesCollection(){
        String dataBase = "http://localhost:8080/collections/" + mainController.getCurrentCollection().getId() + "/notes";
        return mainController.restTemplate.getForObject(dataBase, Note[].class);
    }
}
