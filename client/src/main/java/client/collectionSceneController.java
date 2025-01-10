package client;

import commons.Collection;
import commons.Note;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import java.util.*;

public class collectionSceneController {

    @FXML
    private Button addButton;

    @FXML
    private TableColumn<Collection, String> collectionColumn;

    @FXML
    private TextField collectionIdBox;

    @FXML
    private TextField collectionNameBox;

    @FXML
    private Button delButton;

    @FXML
    private VBox optionsVbox;

    @FXML
    private Pane selectMessageText;

    @FXML
    private MenuButton serverMenuDropdown;

    @FXML
    private TableView<Collection> collectionTableView;

    @FXML
    private Text serverStatusText;

    @FXML
    private Button saveButton;

    @FXML
    private Text saveStatusText;

    private Collection selectedCollection;

    private NoteController noteController;

    private Boolean hasUnsavedChanges = false;

    private ResourceBundle bundle;
    private Locale currentLocale;



    /**
     * This method creates a warning dialog using localized messages.
     * @param messageKey The key for the message in the resource bundle.
     */
    public void createWarning(String messageKey) {
        // Load the localized message from the resource bundle
        String title = bundle.getString("warning_title");
        String content = bundle.getString(messageKey);

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void setBundleAndLocale(ResourceBundle bundle, Locale currentLocale) {
        this.bundle = bundle;
        this.currentLocale = currentLocale;
    }


    /**
     * Neatly prints the error from try-catches
     * @param e exception which is called
     */
    public void printErrorTrace(Exception e) {
        System.out.println("\033[31m"+"Error: " + e.getClass().getName() + "\033[0m");
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        System.out.println("Called from: " + stackTrace[2].getClassName() + "." + stackTrace[2].getMethodName()
                + " at line: " + stackTrace[2].getLineNumber());
    }

    public void setNoteController(NoteController noteController) {
        this.noteController = noteController;
    }

    /**
     * updates the list of collections by getting all collections from the database
     * @return returns the length of all collections, which can then be used to update the selection model
     */
    public int updateCollectionsList() {
        System.out.println("\033[35m"+"Updated all collections!"+"\033[0m");

        collectionTableView.getItems().clear(); // clear items beforehand
        Collection[] allCollections = noteController.getAllCollections();
        ObservableList<Collection> collectionList = FXCollections.observableArrayList(allCollections);
        collectionColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        collectionTableView.setItems(collectionList);
        noteController.refreshCollections();
        return allCollections.length;
    }

    /**
     * initialise method for setting up listeners that listen for: <br>
     * - changing data test by client  <br>
     * - selecting the correct collection
     * @noinspection checkstyle:LambdaParameterName
     */
    @FXML
    public void initialize() { // automatically invoked when FXML is loaded
        // Load saved language
        collectionTableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                selectedCollection = newValue;
                showSelectedCollectionData();
            }
        });
        collectionNameBox.textProperty().addListener((observable, oldValue, newValue) -> {
            // Call the method whenever the text changes
            updateSaveStatus();
        });
    }

    /**
     * Saves the new options to the database, in order to change Collection names.
     */
    @FXML
    public void saveNewOptions() {
        // save collection name / id, check for duplicate name
        if (hasUnsavedChanges) {
            String newName = collectionNameBox.getText();
            selectedCollection.setName(newName);
            if (selectedCollection == null) {
                printErrorTrace(new IllegalArgumentException("Current collection is null"));
            }
            try {
                String database = "http://localhost:8080/collections";
                noteController.restTemplate.postForObject(database, selectedCollection, Void.class);
            } catch (Exception e) {
                printErrorTrace(e);
            }

            // update and get the number of collections, select the current collection after updating
            int numberOfCollections = updateCollectionsList();
            collectionTableView.getSelectionModel().select(numberOfCollections);
            updateSaveStatus();
        }
    }

    /**
     * Function which is called to show the data (right side) correctly based on the selected Collection from the column.
     */
    public void showSelectedCollectionData() {
        System.out.println("\033[35mShow Selected collection data \033[0m");
        if (selectedCollection != null && !selectedCollection.getName().equals("default")) {
            optionsVbox.setVisible(true);
            selectMessageText.setVisible(false);

            collectionNameBox.setText(selectedCollection.getName());
            collectionIdBox.setText(String.valueOf(selectedCollection.getId()));
            updateSaveStatus();
        } else {
            optionsVbox.setVisible(false);
            selectMessageText.setVisible(true);
        }
    }

    /**
     * Updates the text "save status" which indicated if changes have not been saved yet or if they have.
     * This is depending on whether the text in the boxes has changed.
     */
    private void updateSaveStatus() {
        if (selectedCollection != null) {
            // > check if changes have occurred
            if (!collectionNameBox.getText().equals(selectedCollection.getName()) || !collectionIdBox.getText().equals(String.valueOf(selectedCollection.getId()))) {
                hasUnsavedChanges = true;
                // > set save status text
                saveStatusText.setText(bundle.getString("unsaved_changes"));
                saveStatusText.setFill(Color.RED);
            } else {
                hasUnsavedChanges = false;

                saveStatusText.setText(bundle.getString("saved_changes"));
                saveStatusText.setFill(Color.GREEN);
            }
        }
    }

    /**
     * This method takes the text from
     * the collectionText component and creates
     * new empty collection with the name that was specified
     * in this component.
     */
    @FXML
    void clickCreateCollectionButton() {
        // create new collection and update menu
        String name = "UntitledCollection";
        Collection[] allCollections = noteController.getAllCollections();

        // make a new collection
        Collection c = new Collection();
        c.setName(name);
        List<Note> notes = new ArrayList<>();
        c.setNotes(notes);

        // adding httpHeaders (done before) to stop big errors from happening
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Collection> requestEntity = new HttpEntity<>(c, headers);

        // try posting to check for errors
        String dataBase = "http://localhost:8080/collections";
        try {
            noteController.restTemplate.postForObject(dataBase,requestEntity, Void.class);
        } catch (Exception e) {
            printErrorTrace(e);
        }
        System.out.println("\033[35mAdded collection!\033[0m");
        updateCollectionsList();

        // select the new collection
        collectionTableView.getSelectionModel().select(allCollections.length);
        selectedCollection = c;
    }

    /**
     * Primarily refactored function which was called "clickDeleteCollection" but modified so it can be used within this class
     * Permanently deletes selected collection from database, including all notes that are in it.
     */
    @FXML
    void clickDeleteCollectionButton() {
        if (Objects.equals(selectedCollection.getId(), noteController.defaultCollection.getId())){
            createWarning("delete_default_collection"); // Use the key from the ResourceBundle
        } else {
            noteController.currentCollection = selectedCollection;
            Note[] notes = noteController.getNotesCollection();
            ArrayList<Note> notesToDelete = new ArrayList<>(List.of(notes));
            for(Note note : notesToDelete){
                System.out.println(note.getId());
                noteController.deleteNote(note);
            }

            String dataBase = "http://localhost:8080/collections/" + noteController.currentCollection.getId();
            try {
                noteController.restTemplate.delete(dataBase);
                System.out.println("Successfully deleted collection with ID: " + noteController.currentCollection.getId() );
            } catch (Exception e) {
               printErrorTrace(e);
            }
            noteController.currentCollection = noteController.defaultCollection;
            noteController.currentCollection.setId(noteController.defaultCollection.getId());

            noteController.updatePrivateCollectionname();
            noteController.refreshCollections();
            noteController.refreshNotes();
        }

        System.out.println("\033[35mDeleted current collection! \033[0m");
        // give warning and delete a collection from the list
        collectionTableView.getSelectionModel().select(0); // select default
        updateCollectionsList();
    }





}
