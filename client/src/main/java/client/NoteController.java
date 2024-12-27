package client;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableListBase;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import commons.Collection;
import commons.EmbeddedFile;
import commons.Note;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;

import java.io.FileOutputStream;
import java.util.*;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.http.MediaType;
import org.commonmark.node.*;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import client.RefreshThread;


public class NoteController {

    @FXML
    private TextArea collectionText;

    @FXML
    private Button arrowDown;

    @FXML
    private Button arrowUp;

    @FXML
    private Button arrowRight;

    @FXML
    private Button clickDelNote;

    @FXML
    private MenuButton collectionMenu;

    @FXML
    private Button newCollectionButton;

    @FXML
    private TableView<Note> noteContainer;

    @FXML
    private TableColumn<Note, String> notesColumn;

    @FXML
    private TextField editTitleField;

    @FXML
    private TextArea descriptionTextBox;

    @FXML
    private Label titleLabel;

    @FXML
    private CheckBox searchInAllCheckbox;

    @FXML
    private TextField editTextField;

    @FXML
    private MenuItem saveNoteButton;

    @FXML
    private TextField searchField;

    @FXML
    private WebView htmlPreview;

    @FXML
    private TableColumn<Note, String> collectionColumn;

    @FXML
    private Button embedFileButton;

    @FXML
    private ListView<HBox> embeddedFilesList;

    private boolean isEditing = false;

    private Note selectedNote = null;
    private Collection currentCollection = null;

    private Collection defaultCollection = null;

    private ObservableList<Note> allNotes = FXCollections.observableArrayList();
    private ObservableList<Note> filteredNotess = FXCollections.observableArrayList();

    //logger for the exception used in the deleteNote method
    static final Logger logger = LoggerFactory.getLogger(NoteController.class);

    private RestTemplate restTemplate;

    private boolean isSearching = false;

    private final NoteService noteService = new NoteService();

    private final String defaultCollectionName = "default";

    private RefreshThread refreshThread;

    private Boolean isEditingTitle = false;
    private boolean isRenamingFile = false; // Flag to track renaming operation
    private boolean isCriticalOperationInProgress = false;


    private Boolean isWaitingForAnswerAfterDeletingCollection = false;


    /**
     * An empty constructor for the NoteController
     */
    public NoteController() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Constructor for testing purposes
     * @param restTemplate RestTemplate database
     */
    public NoteController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * This method moves a note to a different collection.
     * Right after clicking the button, the previously selected note is saved.
     * Afterward, a list of all collections is shown in a pop-up.
     * When the user chooses a collection, the note relation is deleted
     * from the previous collection. The note for a moment does not
     * belong to any collection. Then, a relation with the chosen
     * collection is created.
     */
    @FXML
    public void arrowRight() {
        Note selectedNote = noteContainer.getSelectionModel().getSelectedItem();
        Stage popup = new Stage();
        popup.setTitle("Collections");

        //A ListView used to display all Collections in DB
        ListView<String> listOfCollections = new ListView<>();
        Collection[] collections = getAllCollections();
        //An Observable list is required for the List View, but
        //it is an interface, so FXCollections is used.
        ObservableList<String> collectionsListed = FXCollections.observableArrayList();
        for(Collection collectionInDB : collections){
            collectionsListed.add(collectionInDB.getName());
        }
        listOfCollections.setItems(collectionsListed);

        // 2 Click action
        listOfCollections.setOnMouseClicked((MouseEvent event) -> {
            if (event.getClickCount() == 2) {
                String selectedCollectionName = null;
                Collection selectedCollection = null;
                try {
                    selectedCollectionName = listOfCollections.getSelectionModel().
                            getSelectedItem();
                } catch (Exception e) {
                    popup.close();
                }
                if (selectedCollectionName != null) {
                    for(Collection collectionInDB : collections){
                        if(collectionInDB.getName().equals(selectedCollectionName)){
                            selectedCollection = collectionInDB;
                        }
                    }
                    if (selectedCollection != null && selectedNote != null) {
                        String dataBaseDel = "http://localhost:8080/collections/" +
                                currentCollection.getId() + "/notes/" +
                                selectedNote.getId();
                        String dataBasePost = "http://localhost:8080/collections/" +
                                selectedCollection.getId() + "/notes/" +
                                selectedNote.getId();
                        restTemplate.delete(dataBaseDel);
                        restTemplate.postForObject(dataBasePost, selectedNote,
                                Void.class);
                        refreshNotes();
                    }else{
                        createWarning("Note is not selected!"+
                                "\nPlease, select a note to be " +
                                "moved to the chosen Collection!");
                    }
                    popup.close();
                }
                popup.close();
            }
        });
        //A VBox is used as a base for the pop-up
        VBox listCollection = new VBox(listOfCollections);
        Scene scene = new Scene(listCollection, 300, 350);
        popup.setScene(scene);
        popup.showAndWait();
    }



    @FXML
    public void clickDeleteCollection(){
        if(currentCollection.getId() == defaultCollection.getId()){
            createWarning("Deleting default collection is not possible!");
        }else{
            Note[] notes = getNotesCollection();
            ArrayList<Note> notesToDelete = new ArrayList<>(List.of(notes));
            for(Note note : notesToDelete){
                System.out.println(note.getId());
                deleteNote(note);
            }
            System.out.println("We have an arror here!");
            String dataBase = "http://localhost:8080/collections/" + currentCollection.getId();
            try {
                restTemplate.delete(dataBase);
                System.out.println("Successfully deleted collection with ID: " +currentCollection.getId() );
            } catch (Exception e) {
                logger.error("Failed to delete collection with ID: {}", currentCollection.getId(), e);
            }
            currentCollection = defaultCollection;
            currentCollection.setId(defaultCollection.getId());
            collectionMenu.setText(currentCollection.getName());
            refreshCollections();
            refreshNotes();
        }
    }

    /**
     * This method takes the text from
     * the collectionText component and creates
     * new empty collection with the name that was specified
     * in this component.
     */
    @FXML
    public void clickNewCollection() {
        String name = collectionText.getText();

        if(name.trim().equals(defaultCollectionName)) {
            System.out.println("Cant name a collection ALL");
            createWarning("Cant name a collection ALL");
        }
        else{
            Collection c = new Collection();
            c.setName(name);
            List<Note> notes = new ArrayList<>();
            c.setNotes(notes);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Collection> requestEntity = new HttpEntity<>(c, headers);

            String dataBase = "http://localhost:8080/collections";
            restTemplate.postForObject(dataBase,requestEntity, Void.class);
            refreshNotes();
        }
    }

    /**
     * This method moves a note one place down in the collection list
     */
    @FXML
    public void arrowDown() {
        if(isSearching){
            createWarning("You can't move notes down in priority while searching. "+
                    "\nPlease delete everything from the search bar.");
            return;
        }
        ObservableList<Note> notes = noteContainer.getItems();
        Note selectedNote = noteContainer.getSelectionModel().getSelectedItem();
        int notesSize = notes.size();
        if(selectedNote == null){return;}
        int currentSelectionIndex = noteContainer.getSelectionModel().getSelectedIndex();
        if (currentSelectionIndex + 1 < notes.size()) {
            notes.set(currentSelectionIndex, notes.get(currentSelectionIndex + 1));
            notes.set(currentSelectionIndex + 1, selectedNote);
        }
        updatePosition();
        refreshNotes();
        if(currentSelectionIndex == notesSize - 1){
            noteContainer.getSelectionModel().select(currentSelectionIndex);
        }else if(currentSelectionIndex >= 0){
            noteContainer.getSelectionModel().select(currentSelectionIndex + 1);
        }
    }

    /**
     * This method moves a note one place up in the collection list
     */
    @FXML
    public void arrowUp() {
        if(isSearching){
            createWarning("You can't prioritize notes while searching."+
                    "\nPlease delete everything from the search bar.");
            return;
        }
        ObservableList<Note> notes = noteContainer.getItems();
        Note selectedNote = noteContainer.getSelectionModel().getSelectedItem();
        if(selectedNote == null){return;}
        int currentSelectionIndex = noteContainer.getSelectionModel().getSelectedIndex();
        if (currentSelectionIndex > 0) {
            notes.set(currentSelectionIndex, notes.get(currentSelectionIndex - 1));
            notes.set(currentSelectionIndex - 1, selectedNote);
        }
        updatePosition();
        refreshNotes();
        if(currentSelectionIndex == 0){
            noteContainer.getSelectionModel().select(0);
        }else if(currentSelectionIndex >= 0){
            noteContainer.getSelectionModel().select(currentSelectionIndex - 1);
        }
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
            restTemplate.put(dataBaseUrl + "/" + notes.get(i).getId(), notes.get(i));
        }
    }



    /**
     * This method creates a warning that stays on the screen with the
     * provided String
     * @param s String text of a warning
     */
    public void createWarning(String s){
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setContentText(s);
        Optional<ButtonType> result = alert.showAndWait();
    }

    /**
     * This method is used to delete a chosen note. It also helps with resetting the selected note index
     * after deletion to the next index (so that a few notes can be deleted in a row easily)
     */
    @FXML
    public void clickDelNote() {
        String temp;
        Boolean tempBoolean = searchInAllCheckbox.isSelected();
        Note selectedNote1 = noteContainer.getSelectionModel().getSelectedItem();
        if(isSearching){
            if(searchInAllCheckbox.isSelected()){
                createWarning("You can't delete when searching in all collections. ");
                return;
            }
            if (noteContainer.getItems().isEmpty()){return;}
            temp = searchField.getText();
            searchField.clear();
            isSearching = true;
        } else {
            temp = "";
            if (noteContainer.getItems().isEmpty()){return;}
            selectedNote = noteContainer.getSelectionModel().getSelectedItem();
        }
        selectedNote = selectedNote1;
        if (selectedNote == null){return;}
        searchField.setText(temp);
        searchInAllCheckbox.setSelected(tempBoolean);
        Stage popupStage = new Stage();
        popupStage.setTitle("Warning");
        Label confirmationText = new Label("Do you want to delete note \"" +
                selectedNote.getTitle() + "\"?");
        Label spaces = new Label("   ");
        Button yesButton = new Button("yes");
        Button noButton = new Button("no");
        yesButton.setOnMouseClicked((MouseEvent event) -> {
            if(event.getClickCount() == 1) {
                int currentSelectionIndex = noteContainer.
                        getSelectionModel().getSelectedIndex();
                if(currentSelectionIndex > 0){
                    noteContainer.getSelectionModel().select(currentSelectionIndex - 1);
                }else if(currentSelectionIndex == 0){
                    noteContainer.getSelectionModel().select(1);
                }
                selectedNote = selectedNote1;
                System.out.println("Selected:\n" + selectedNote.toString() +
                        " ID: " + selectedNote.getId());
                searchField.setText("");
                selectedNote = selectedNote1;
                deleteNote(selectedNote);
                searchField.setText(temp);
                if(currentSelectionIndex > 0){
                    noteContainer.getSelectionModel().select(currentSelectionIndex - 1);
                }else if(currentSelectionIndex == 0){
                    noteContainer.getSelectionModel().select(0);
                }
                if(isSearching){
                    searchField.clear();
                    searchField.setText(temp);
                    searchInAllCheckbox.setSelected(tempBoolean);
                }
            }
            popupStage.close();
        });
        noButton.setOnMouseClicked((MouseEvent event) -> {
            popupStage.close();
        });
        HBox buttonLayout = new HBox();
        buttonLayout.setAlignment(Pos.CENTER);
        buttonLayout.getChildren().addAll(
                yesButton,
                spaces,
                noButton
        );
        VBox confirmationLayout = new VBox(20);
        confirmationLayout.setAlignment(Pos.CENTER);
        confirmationLayout.getChildren().addAll(confirmationText, buttonLayout);
        Scene scene = new Scene(confirmationLayout, 300, 100);
        popupStage.setScene(scene);
        popupStage.showAndWait();
    }

    /**
     * Deletes the specified note from the database and refreshes the notes table.
     * It sends a request to delete only one, specific note.
     * @param note The note to be deleted.
     */
    public void deleteNote(Note note){

        long id = note.getId();

        currentCollection.removeNote(note); // fixes an important problem

        String dataBaseNoteDelete = "http://localhost:8080/collections/" + currentCollection.getId() + "/notes/" + id;
        String database = "http://localhost:8080/notes/" +id;
        try {
            restTemplate.delete(dataBaseNoteDelete);
            restTemplate.delete(database);
            System.out.println("Successfully deleted note with ID: " + id);
        } catch (Exception e) {
            logger.error("Failed to delete note with ID: {}", id, e);
        }
        refreshNotes();
    }

    /**
     *This method sends a request to database and receive all collections
     * @return an arrayList of collections that are in the database
     */
    public Collection[] getAllCollections(){
        String dataBase = "http://localhost:8080/collections";
        return restTemplate.getForObject(dataBase, Collection[].class);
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
        return defaultCollection;
    }

    /**
     * This method refreshes the collections that should
     * be shown in the collectionMenu component,
     * this functionality should still be added to UI
     */
    @FXML
    public void refreshCollections(){
        isWaitingForAnswerAfterDeletingCollection = false;
        if(isSearching){
            String s = "Collections can't be changed while searching.\n"+
                    "Please remove everything from the search bar";
            createWarning(s);
            return;
        }
        collectionMenu.getItems().clear();

        List<Collection> collections = Arrays.stream(getAllCollections()).toList();

        for(Collection c : collections){
            MenuItem item = new MenuItem(c.getName());
            item.setId(c.getId().toString());
            item.setOnAction(event -> selectCollection(item.getId()));
            collectionMenu.getItems().add(item);
        }
        System.out.println(currentCollection.getId());
        refreshNotes();
    }

    @FXML
    public void selectCollection(String id){
        if (id == null){
            throw new NullPointerException("id must be not null");
        }
        String dataBase = "http://localhost:8080/collections/" + id;
        currentCollection = restTemplate.getForObject(dataBase, Collection.class);
        currentCollection.setId((long) Integer.parseInt(id));
        collectionMenu.setText(currentCollection.getName());
        refreshNotes();
        noteContainer.getSelectionModel().select(null);
        setMarkDownTutorial();
    }


    /**
     * This method creates a new Note with the
     * title provided when the New Note button is clicked
     */
    @FXML
    public void clickNewNote() {

        if(isSearching){
            createWarning("You can't add a new note while searching. "+
                    "\nPlease delete everything from the search bar.");
            return;
        }

        String title = "Untitled Note";
        String text = "";

        Note newNote = new Note();
        newNote.setText(text);
        newNote.setTitle(title);
        newNote.setPosition(getNotesDB().length + 1);
        System.out.println("Creating " + newNote.toString());


        //I used a RestTemplate to post (and get) the Note Object https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/client/RestTemplate.html
        //String dataBase2 = "http://localhost:8080/notes";
        //restTemplate.postForObject(dataBase2, newNote, Void.class);

        String database2 = "http://localhost:8080/notes";
        restTemplate.postForObject(database2, newNote, Void.class);

        Note[] notes = getNotesDB();
        int nextId = (int) notes[notes.length-1].getId();
        newNote.setId(nextId);

        String dataBase = "http://localhost:8080/collections/" + currentCollection.getId() + "/notes/" + newNote.getId();
        restTemplate.postForObject(dataBase, newNote, Void.class);

        /*
        if (currentCollection != defaultCollection){
            String dataBase3 = "http://localhost:8080/collections/" + defaultCollection.getId() + "/notes/" + newNote.getId();
            restTemplate.postForObject(dataBase3, newNote, Void.class);
        }*/
        refreshNotes();

        currentCollection.addNote(newNote);

        noteContainer.getSelectionModel().select(currentCollection.getNotes().size() - 1);
        noteContainer.edit(currentCollection.getNotes().size() - 1, notesColumn);

        //System.out.println(currentCollection.getNotes().size());
    }



    public Note[] getNotesFromCollectionsDatabase() {
        String database = "http://localhost:8080/collections" + "/" + currentCollection.getId() + "/notes";
        return restTemplate.getForObject(database, Note[].class);
    }

    /**
     * This method accepts a list of titles and prints them out as
     * labels into the NotesContainer when the refresh button is clicked
     */
    public void refreshNotes() {

        // sets visibility of collectionsColumn based on if the user is typing
        if (searchField.getText().isEmpty()) {
            collectionColumn.setVisible(false);
        }
        else {
            collectionColumn.setVisible(true);
        }

        System.out.println("Notes refreshed");
        allNotes = FXCollections.observableArrayList(getNotesFromCollectionsDatabase());
        //List<Note> currentCollectionNotesList = currentCollection.getNotes();
        //ObservableList<Note> noteList = FXCollections.observableArrayList
        // (currentCollectionNotesList.toArray(new Note[currentCollectionNotesList.size()]));
        List<Note> noteList = allNotes;
        noteList.sort(Comparator.comparingInt(Note::getPosition));
        Note previousSelection = noteContainer.getSelectionModel().getSelectedItem();
        noteContainer.getItems().clear();
        noteContainer.setItems((ObservableList<Note>) noteList);
        if (previousSelection != null) {
            noteContainer.getSelectionModel().select(previousSelection);
        }
        notesColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTitle()));

        /*
        String database = "http://localhost:8080/notes/c/";
        Map<Integer, String> noteToCollectionMapping = new HashMap<>();
        for (Note note : noteList) {
            try {
                Collection collection = restTemplate.getForObject(database + note.getId(), Collection.class);
                assert collection != null;
                noteToCollectionMapping.put((int) note.getId(), collection.getName());
            } catch (Exception e) {
                noteToCollectionMapping.put((int) note.getId(), "Unknown");
                e.printStackTrace();
            }
        }*/
        collectionColumn.setCellValueFactory(cellData -> {
            int id = (int) cellData.getValue().getId();
            return new SimpleStringProperty(getCollectionFromNoteInefficient(id).getName());
        });
    }

    /**
     * This method complements the refreshNotes method and fetches all the titles in DB
     * @return an array of titles of all the notes
     */
    public Note[] getNotesDB(){
        String dataBase = "http://localhost:8080/notes";
        return restTemplate.getForObject(dataBase, Note[].class);
    }

    /**
     * This method fetches all notes of the current collection
     * @return an array of titles of all the notes in the current collection
     */
    public Note[] getNotesCollection(){
        String dataBase = "http://localhost:8080/collections/" + currentCollection.getId() + "/notes";
        return restTemplate.getForObject(dataBase, Note[].class);
    }

    /**
     * This method checks if the user have pressed on a note from the table
     * If he pressed on something set the text of the label to the title of the note.
     * Everytime he presses on a new note it resets the visual effects
     */
    public void getSelectedNote() {
        descriptionTextBox.setVisible(false);
        TableView<Note> tableView = noteContainer;
        tableView.getSelectionModel().selectedItemProperty().
                addListener((observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        selectedNote = newValue;
                        editTitleField.setVisible(false);
                        editTitleField.setText("");
                        // Update titleLabel when a new note is selected
                        titleLabel.setText(newValue.getTitle());
                        titleLabel.setVisible(true);

                        // set the textField to the note's text
                        descriptionTextBox.setText(newValue.getText());
                        descriptionTextBox.setVisible(true);
                        isEditing = false;
                    } else {
                        titleLabel.setVisible(true);
                        titleLabel.setText("Select a note");
                        descriptionTextBox.setVisible(false);
                    }
                });
    }


    /**
     * Saves the selectedNote to database
     * (part of function taken from handleEditTextFieldAction)
     * This function can also be invoked by saving via the MenuBar > File > Save
     */
    public void saveNoteToDatabase(){
        selectedNote.setText(descriptionTextBox.getText());
        String dataBase = "http://localhost:8080/notes";
        restTemplate.postForObject(dataBase, selectedNote, Void.class);
    }

    /**
     * When a person is ready with what he wants to edit he can press enter
     * This sets the title of the current note, saves it to the database
     * resets the table view we can see the new title
     * and selects the note again so label can show up and everything is cleaned
     * @param actionEvent clicking enter
     */
    public void handleEditTextFieldAction(ActionEvent actionEvent) {
        titleLabel.setText(editTitleField.getText());
        selectedNote.setTitle(editTitleField.getText());

        saveNoteToDatabase();
        refreshNotes();
        noteContainer.getSelectionModel().select(selectedNote);
    }


    /**
     * This is ran when the NoteController is innitiliazed.
     * The app is loaded, refreshed and everything is fetched
     */
    @FXML
    public void initialize() {

        createDefaultCollection();

        currentCollection = defaultCollection;

        collectionMenu.setText(currentCollection.getName());

        refreshThread = new RefreshThread(this);
        refreshThread.startThread();

        //setupColletionColumn();
        setupEditableNotesColumn(); // Call the method to setup the editable column
        refreshNotes();
        setMarkDownTutorial();
        setupKeybindListener();
        searchInAllCheckbox.setOnAction(event -> filterNotes());
        // Listen for changes in the search field
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterNotes(); // Filter and highlight notes dynamically
        });


        // Listen for changes on FocusProperty of searchField
        // (true when client is focused on textField and false if it is otherwise)
        searchField.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (searchField.getText().isEmpty()) {
                refreshCollections();
            }
        });

        // Automatically saves the note and updates the preview
        // when the description changes
        descriptionTextBox.textProperty().addListener(
                (observable, oldValue, newValue) -> {
                    updateMarkDown();
                });

        // Add listener to note selection to toggle file UI elements
        noteContainer.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            selectedNote = newValue;
            refreshEmbeddedFiles();

            // Show/Hide file-related UI elements based on whether a note is selected
            boolean noteSelected = (selectedNote != null);
            embedFileButton.setVisible(noteSelected);
            embeddedFilesList.setVisible(noteSelected);
        });

        // Initially hide the file-related UI elements
        embedFileButton.setVisible(false);
        embeddedFilesList.setVisible(false);


        // Intercept hyperlink clicks in the WebView
        htmlPreview.getEngine().locationProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                try {
                    // Open the link in the system's default browser
                    java.awt.Desktop.getDesktop().browse(new java.net.URI(newValue));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

    }

    /**
     * This method updates the markwodn with what it has in the tect boc or with the highlighted
     * version if the person is searching for something
     */
    private void updateMarkDown() {
        saveNoteToDatabase();
        if(searchField.getText().equals("")) {
            if (htmlPreview != null && selectedNote != null) {
                htmlPreview.getEngine().
                        loadContent(markdownToHtml(selectedNote.getText()),
                                "text/html");
            }
        }
        else{
            if (htmlPreview != null && selectedNote != null) {
                htmlPreview.getEngine().
                        loadContent(markdownToHtml(
                                noteService.highlightTextInNotes(selectedNote,
                                        searchField.getText())), "text/html");
            }
        }
    }

    /**
     * This method create the default collection when starting the app
     */
    private void createDefaultCollection() {
        Collection[] collections = getAllCollections();
        if(collections.length == 0){
            defaultCollection = new Collection();
            defaultCollection.setName(defaultCollectionName);

            Note[] notesDB = getNotesDB();
            if (notesDB == null) {
                notesDB = new Note[0];
            }
            List<Note> allNoteList = Arrays.stream(notesDB).toList();
            defaultCollection.setNotes(allNoteList);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Collection> requestEntity = new HttpEntity<>(defaultCollection, headers);

            String database = "http://localhost:8080/collections";
            restTemplate.postForObject(database, requestEntity, Void.class);
            defaultCollection.setId((long) 1);
        }else{
            for(Collection c : collections){
                if(c.getId() == 1){
                    defaultCollection = c;
                }
            }
        }
    }

    private void setMarkDownTutorial() {
        String tutorial = "# Markdown Basics\n" +
                "\n" +
                "All of the notes have markdown. To use the features:\n" +
                "\n" +
                "## Italics\n" +
                "To italicize text, wrap it in single asterisks (`*`)\n" +
                "*This is italicized text.*\n" +
                "\n" +
                "## Bold\n" +
                "To bold text, wrap it in double asterisks (`**`)\n" +
                "**This is bold text.**\n" +
                "\n" +
                "## Headers\n" +
                "Use `#` followed by a space to create headers. \n" +
                "Add more `#` for smaller headers:  \n" +
                "# Header 1  \n" +
                "## Header 2  \n" +
                "### Header 3  \n" +
                "---";
        htmlPreview.getEngine().
                loadContent(markdownToHtml(tutorial),
                        "text/html");
    }


    private boolean checkIfEmpty(){
        if(searchField.getText().isEmpty()){
            searchInAllCheckbox.setSelected(false);
        }
        if(searchInAllCheckbox.isSelected()) {
            allNotes = FXCollections.observableArrayList(getNotesDB());
            // sets visibility of collectionsColumn based on if the user is typing
            if (searchField.getText().isEmpty()) {
                collectionColumn.setVisible(false);
            }
            else {
                collectionColumn.setVisible(true);
            }
        }
        else {
            allNotes = FXCollections.observableArrayList(getNotesCollection());
            collectionColumn.setVisible(false);
        }
        isSearching = true;
        String searchQuery = searchField.getText();
        if(searchQuery.isEmpty()) {
            // below code might be obsolete, please check if it is truely
            searchInAllCheckbox.setVisible(false);
            isSearching = false;
            allNotes.sort(Comparator.comparingInt(Note::getPosition));
            noteContainer.setItems(allNotes);
            if(selectedNote == null) {
                return true;
            }
            else {
                descriptionTextBox.setText(selectedNote.getText() + " ");
                descriptionTextBox.setText(selectedNote.getText());
            }

            refreshCollections(); // refreshing notes
            return true;
        }
        return false;
    }
    /**
     * This method is called everytime a person types something in the searchbar
     * First, it checks if we didn't delete everything from the search bar - if so
     * it updates all notes to show
     * If we typed something new, it sets the noteContainer to the filtered list
     * it selects the note again and refreshes the description box so the html refreshes
     */
    private void filterNotes() {
        if(!checkIfEmpty()){
            searchInAllCheckbox.setVisible(true);
            // Update TableView to display filtered notes
            //highlightTextInNotes(filteredNotes,searchQuery);
            allNotes.sort(Comparator.comparingInt(Note::getPosition));
            filteredNotess = noteService.filtering(allNotes,searchField.getText());
            noteContainer.setItems(filteredNotess);
            noteContainer.getSelectionModel().select(selectedNote);
            if(selectedNote == null) {
                setMarkDownTutorial();
            }
            else {
                descriptionTextBox.setText(selectedNote.getText() + " ");
                descriptionTextBox.setText(selectedNote.getText().substring
                        (0, selectedNote.getText().length()-1));
            }
        }

    }


    /** Markdown to HTML to String
     * Function that takes a String as input (note text) and converts this to HTML,
     * to be able to preview it in JavaFX, as it doesn't support direct Common Markdown
     * @param markdown String input by user, formatted as Common markdown
     * @return returns the HTML markdown
     */
    public String markdownToHtml(String markdown) {
        if (markdown == null) {
            return "";
        }

        // Match references to files like "name"[id]
        StringBuilder updatedMarkdown = new StringBuilder();
        Pattern pattern = Pattern.compile("\"(.*?)\"\\[(\\d+)]"); // Match "name"[id]
        Matcher matcher = pattern.matcher(markdown);

        int lastMatchEnd = 0;
        while (matcher.find()) {
            // Append the text before the current match
            updatedMarkdown.append(markdown, lastMatchEnd, matcher.start());

            String name = matcher.group(1); // Extract the file name
            Long id = Long.parseLong(matcher.group(2)); // Extract the file ID
            EmbeddedFile file = getFileById(id); // Fetch file details by ID

            if (file != null) {
                // Generate a download link for all files
                updatedMarkdown.append("[\"").append(name).append("\"](http://localhost:8080/files/")
                        .append(id).append("/download)");

                // Generate an <img> tag for image files
                if (file.getType().startsWith("image/")) {
                    updatedMarkdown.append("<br><img src=\"http://localhost:8080/files/")
                            .append(id).append("/preview\" alt=\"").append(name).append("\" style=\"max-width: 100%;\" />");
                }
            } else {
                // Handle missing file (optional)
                updatedMarkdown.append("[\"").append(name).append("\"](http://localhost:8080/files/").append(id).append("/download)");
            }

            lastMatchEnd = matcher.end(); // Update the end position of the last match
        }

        // Append the remaining part of the text after the last match
        updatedMarkdown.append(markdown.substring(lastMatchEnd));

        // Parse the markdown and render as HTML
        Parser parser = Parser.builder().build();
        Node document = parser.parse(updatedMarkdown.toString());
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        return renderer.render(document);
    }

    private EmbeddedFile getFileById(Long id) {
        try {
            String url = "http://localhost:8080/files/" + id;
            return restTemplate.getForObject(url, EmbeddedFile.class); // Fetch metadata
        } catch (Exception e) {
            System.err.println("Failed to fetch file with ID: " + id);
            e.printStackTrace();
            return null;
        }
    }




    /**
     * Sets up the delete button in the delete column of the notes table.
     * Each row displays a "Delete" button, which, when clicked,
     * deletes the corresponding note.
     * The button is styled with red text and bold font.
     * It only appears when the row is not empty.
     */
    /*
    public void setupDeleteColumn() {
        collectionColumn.setCellFactory(col -> new TableCell<>() {
            private final Button deleteButton = new Button("Delete");

            {
                // Style the button to make it stand out as a delete action
                deleteButton.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                deleteButton.setOnAction(event -> {
                    // Get the note corresponding to the current row index and delete it
                    Note note = getTableView().getItems().get(getIndex());
                    deleteNote(note);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    // Hide the button if the cell is empty
                    setGraphic(null);
                } else {
                    // Display the delete button if the cell is not empty
                    setGraphic(deleteButton);
                }
            }
        });


    }
    */
   /*
    public void setupColletionColumn(){
        notesColumn.setCellFactory(colulmn -> new TableCell<>());
    }
    */

    private void setupKeybindListener() {
        new KeyBindListener(descriptionTextBox);
    }

    private void setupEditableNotesColumn() {
        // Make the TableView editable
        noteContainer.setEditable(true);

        notesColumn.setCellFactory(column -> new TableCell<>() {
            private final TextField textField = new TextField();

            {
                // Update the database in real time as the user types
                textField.textProperty().addListener((observable, oldValue, newValue) -> {
                    if (isEditing() && getItem() != null) {
                        Note note = getTableView().getItems().get(getIndex());
                        note.setTitle(newValue); // Update the note title
                        updateNoteInDatabase(note); // Save changes to the database

                        // Update the titleLabel if the edited note is selected
                        if (selectedNote != null &&
                                selectedNote.getId() == note.getId()) {
                            titleLabel.setText(newValue);
                        }
                    }
                });

                // Save the updated title when Enter is pressed
                textField.setOnAction(event -> commitEdit(textField.getText()));

                // Commit changes when focus is lost
                textField.focusedProperty().addListener((observable, oldValue, newValue)
                        -> {
                    if (!newValue) { // Lost focus
                        commitEdit(textField.getText());
                        isEditingTitle = false;
                    }
                });

            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setGraphic(null); // Hide TextField for empty cells
                    setText(null);
                } else {
                    if (isEditing()) {
                        // Set TextField content to the current value
                        textField.setText(item);
                        setGraphic(textField); // Show TextField
                        setText(null); // Hide regular text
                    } else {
                        setGraphic(null); // Hide TextField
                        setText(item); // Show regular text
                    }
                }
            }

            @Override
            public void startEdit() {
                super.startEdit();
                isEditingTitle = true;
                // Set TextField content to the current value
                textField.setText(getItem());
                setGraphic(textField); // Show TextField
                setText(null); // Hide regular text
                textField.requestFocus(); // Focus on the TextField
            }

            @Override
            public void cancelEdit() {
                super.cancelEdit();
                setGraphic(null); // Hide TextField
                setText(getItem()); // Restore the regular text
                isEditingTitle = false;
            }

            @Override
            public void commitEdit(String newValue) {
                super.commitEdit(newValue);
                //I sometimes got an index out of bounds exception while testing, so I added this if statement
                if (getIndex() >= 0 && getIndex() < getNotesCollection().length) {
                    // Update the note title and save to the database
                    Note note = getTableView().getItems().get(getIndex());
                    note.setTitle(newValue);
                    updateNoteInDatabase(note);

                    // Update the titleLabel if the edited note is selected
                    if (selectedNote != null && selectedNote.getId() == note.getId()) {
                        titleLabel.setText(newValue);
                    }
                }
            }
        });

        notesColumn.setOnEditCommit(event -> {
            Note note = event.getRowValue();
            note.setTitle(event.getNewValue()); // Update the note's title
            updateNoteInDatabase(note); // Save the updated note to the database

            // Update titleLabel if the current note is selected
            if (selectedNote != null && selectedNote.getId() == note.getId()) {
                titleLabel.setText(note.getTitle());
            }
        });


        notesColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTitle()));
    }


    private void updateNoteInDatabase(Note note) {
        String dataBase = "http://localhost:8080/notes";
        try {
            restTemplate.postForObject(dataBase, note, Void.class);
            System.out.println("Updated note with ID: " + note.getId());
        } catch (Exception e) {
            logger.error("Failed to update note with ID: {}", note.getId(), e);
        }
    }

    /**
     * Handles the embedding of a file into the currently selected note.
     * Displays a file chooser to select a file, uploads it to the backend,
     * updates the UI, and refreshes the embedded files list.
     */
    @FXML
    public void embedFile() {
        if (selectedNote == null) {
            createWarning("Please select a note to embed a file.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        File selectedFile = fileChooser.showOpenDialog(null); // Opens file dialog

        if (selectedFile != null) {
            try {
                // Prepare the URL for the backend API
                String url = "http://localhost:8080/files/" + selectedNote.getId();

                // Create headers and body for the request
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.MULTIPART_FORM_DATA);

                MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
                body.add("file", new FileSystemResource(selectedFile));

                HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

                // Send the request to the backend and get the response
                ResponseEntity<EmbeddedFile> response = restTemplate.exchange(url, HttpMethod.POST,
                        requestEntity, EmbeddedFile.class);

                if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                    EmbeddedFile uploadedFile = response.getBody();

                    // Add the uploaded file to the local embedded files list
                    selectedNote.getEmbeddedFiles().add(uploadedFile);

                    // Append the file name and ID to the descriptionTextBox
                    String newEntry = "\"" + uploadedFile.getName() + "\"[" + uploadedFile.getId() + "]\n";
                    descriptionTextBox.appendText("\n" + newEntry);

                    // Refresh the embedded files list immediately
                    refreshEmbeddedFiles();
                } else {
                    createWarning("Failed to upload file: Response was not OK.");
                }

            } catch (Exception e) {
                createWarning("Failed to upload file: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Refreshes the list of embedded files displayed in the UI for the selected note.
     * Clears the existing list and repopulates it with updated file data.
     */
    private void refreshEmbeddedFiles() {
        if (selectedNote == null || selectedNote.getEmbeddedFiles() == null) {
            embeddedFilesList.getItems().clear();
            return;
        }

        embeddedFilesList.getItems().clear();

        // Loop through all embedded files and display them
        selectedNote.getEmbeddedFiles().forEach(file -> {
            HBox fileItem = new HBox(10); // 10px spacing between elements
            fileItem.setAlignment(Pos.CENTER_LEFT);

            // Label to display the file name
            Label fileNameLabel = new Label(file.getName());
            fileNameLabel.setPrefWidth(200);

            // Rename button
            Button renameButton = new Button("Rename");
            renameButton.setOnAction(event -> renameFile(file));

            // Delete button
            Button deleteButton = new Button("-");
            deleteButton.setStyle("-fx-border-color: red; -fx-border-width: 2px; -fx-text-fill: red;");
            deleteButton.setOnAction(event -> deleteFile(file));

            // Add label and buttons to the HBox
            fileItem.getChildren().addAll(fileNameLabel, renameButton, deleteButton);

            // Add the HBox to the ListView
            embeddedFilesList.getItems().add(fileItem);
        });
    }

    /**
     * Deletes a specified embedded file from the selected note.
     * Sends a DELETE request to the backend, removes the file locally,
     * updates the UI, and removes the file entry from the description text box.
     * @param file The {@link EmbeddedFile} to be deleted.
     */
    @FXML
    private void deleteFile(EmbeddedFile file) {
        if (selectedNote == null) {
            createWarning("No note selected. Please select a note first.");
            return;
        }

        isCriticalOperationInProgress = true; // Flag set to true

        // Create a confirmation dialog
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Delete File Confirmation");
        confirmationAlert.setHeaderText("Are you sure you want to delete this file?");
        confirmationAlert.setContentText("File: " + file.getName());

        // Show the confirmation dialog and wait for user response
        Optional<ButtonType> result = confirmationAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                // Backend API URL for file deletion
                String url = "http://localhost:8080/files/" + file.getId();

                // Send DELETE request
                ResponseEntity<Void> response = restTemplate.exchange(url, HttpMethod.DELETE, null, Void.class);

                if (response.getStatusCode() == HttpStatus.OK) {
                    // Remove the file locally from the note
                    selectedNote.getEmbeddedFiles().remove(file);

                    // Update the description text box to remove the file reference
                    removeEntryFromDescriptionTextBox(file.getId());

                    // Refresh the embedded files list in the UI
                    refreshEmbeddedFiles();
                } else if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
                    createWarning("The file does not exist on the server.");
                } else {
                    createWarning("Failed to delete file: Unexpected server response.");
                }
            } catch (Exception e) {
                createWarning("Failed to delete file: " + e.getMessage());
            }
        } else {
            // If the user cancels, do nothing
            System.out.println("File deletion canceled by user.");
        }

        isCriticalOperationInProgress = false; // Reset flag
    }



    /**
     * Removes a file entry from the description text box by searching for its ID.
     * @param fileId The ID of the file to be removed.
     */
    private void removeEntryFromDescriptionTextBox(Long fileId) {
        String currentText = descriptionTextBox.getText();
        String[] lines = currentText.split("\n"); // Split description into lines
        StringBuilder updatedText = new StringBuilder();

        // Iterate over each line to find and exclude the file entry
        for (String line : lines) {
            if (!line.contains("[" + fileId + "]")) { // Skip the line containing the file ID
                updatedText.append(line).append("\n");
            }
        }

        // Update the descriptionTextBox content
        descriptionTextBox.setText(updatedText.toString().trim());
    }


    /**
     * Renames an embedded file within the selected note.
     * Prompts the user for a new name, sends a PUT request to the backend to rename the file,
     * updates the local file name, and refreshes the embedded files list.
     * @param file The {@link EmbeddedFile} to be renamed.
     */
    @FXML
    private void renameFile(EmbeddedFile file) {
        if (selectedNote == null) return;
        isRenamingFile = true; // Set flag to prevent UI refresh

        // Prompt user for a new file name
        TextInputDialog dialog = new TextInputDialog(file.getName());
        dialog.setTitle("Rename File");
        dialog.setHeaderText("Enter a new name for the file:");
        Optional<String> result = dialog.showAndWait();

        result.ifPresent(newFileName -> {
            try {
                String url = "http://localhost:8080/files/" + file.getId() + "/rename";

                // Prepare request payload
                HttpEntity<String> request = new HttpEntity<>(newFileName);

                // Send PUT request to rename the file
                ResponseEntity<EmbeddedFile> response = restTemplate.exchange(url, HttpMethod.PUT, request, EmbeddedFile.class);

                if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                    file.setName(newFileName); // Update the local file object

                    // Call the updated renameEntryInDescriptionTextBox
                    renameEntryInDescriptionTextBox(file.getId(), newFileName);

                    // Refresh the embedded files list in the UI
                    refreshEmbeddedFiles();
                }

            } catch (Exception e) {
                createWarning("Failed to rename file: " + e.getMessage());
            }
            finally {
                isRenamingFile = false; // Reset flag after renaming is complete
            }
        });
        if (!result.isPresent()) {
            isRenamingFile = false; // Reset flag if the dialog is canceled
        }
    }


    /**
     * Replaces a file entry in the description text box by searching for its ID and updating its name.
     * @param fileId The ID of the file to be renamed.
     * @param newName The new name for the file.
     */
    private void renameEntryInDescriptionTextBox(Long fileId, String newName) {
        String currentText = descriptionTextBox.getText();
        String[] lines = currentText.split("\n"); // Split description into lines
        StringBuilder updatedText = new StringBuilder();

        // Iterate over each line to find and update the file entry
        for (String line : lines) {
            if (line.contains("[" + fileId + "]")) { // Check if the line contains the file ID
                String updatedLine = line.replaceFirst("^\".*\"", "\"" + newName + "\""); // Update the file name
                updatedText.append(updatedLine).append("\n");
            } else {
                updatedText.append(line).append("\n"); // Keep other lines unchanged
            }
        }

        // Update the descriptionTextBox content
        descriptionTextBox.setText(updatedText.toString().trim());
    }

//    @FXML
//    private void downloadFile(EmbeddedFile file) {
//        if (file == null) {
//            createWarning("No file selected. Please select a file to download.");
//            return;
//        }
//
//        try {
//            // URL to download the file
//            String url = "http://localhost:8080/files/" + file.getId() + "/download";
//
//            // Request the file data as a byte array
//            byte[] fileData = restTemplate.getForObject(url, byte[].class);
//
//            // Use a FileChooser to let the user choose the save location
//            FileChooser fileChooser = new FileChooser();
//            fileChooser.setInitialFileName(file.getName()); // Default filename
//            File targetFile = fileChooser.showSaveDialog(null); // Open save dialog
//
//            // If the user chooses a location, save the file
//            if (targetFile != null) {
//                try (FileOutputStream fos = new FileOutputStream(targetFile)) {
//                    fos.write(fileData);
//                }
//            }
//        } catch (Exception e) {
//            createWarning("Failed to download file: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//
//    private void handleFileDownload(String fileUrl) {
//        try {
//            // Extract the file name from the URL (assuming the backend provides it in the headers)
//            String fileName = fileUrl.substring(fileUrl.lastIndexOf('/') + 1);
//
//            // Open a FileChooser to let the user select a save location
//            FileChooser fileChooser = new FileChooser();
//            fileChooser.setInitialFileName(fileName); // Suggest the original file name
//            File saveFile = fileChooser.showSaveDialog(null); // Open the save dialog
//
//            if (saveFile != null) {
//                // Download the file data from the URL
//                byte[] fileData = restTemplate.getForObject(fileUrl, byte[].class);
//
//                // Write the downloaded data to the selected file
//                try (FileOutputStream fos = new FileOutputStream(saveFile)) {
//                    fos.write(fileData);
//                }
//
//                System.out.println("File downloaded successfully to " + saveFile.getAbsolutePath());
//            }
//        } catch (Exception e) {
//            createWarning("Failed to download the file: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }


    /**
     * This method is called every 5 seconds by another thread.
     * It refreshes the note lists. Clicks on the note you are currently on
     * and refreshes the markdown
     * @param notes
     */
    public void setNotes(ObservableList<Note> notes){
        Platform.runLater(() -> {
            try {

                if (isEditingTitle || isRenamingFile || isCriticalOperationInProgress) {
                    System.out.println("You are editing or renaming a file, no changes synced.");
                    return;
                }

                int selected = noteContainer.getSelectionModel().getSelectedIndex();
                int caret = descriptionTextBox.getCaretPosition();
                String temp = searchField.getText();
                searchField.setText("");
                try {
                    refreshCollections();
                    refreshNotes();
                }
                catch (Exception e){
                    System.out.println("There was a problem with refresh collections. Nothing is synced");
                }
                allNotes = FXCollections.observableArrayList(getNotesCollection());
                allNotes.sort(Comparator.comparingInt(Note::getPosition));
                noteContainer.getItems().clear();
                noteContainer.setItems(allNotes);
                noteContainer.refresh();
                searchField.setText(temp);
                noteContainer.getSelectionModel().select(selected);
                String text = descriptionTextBox.getText();
                if (selectedNote != null) {
                    descriptionTextBox.setText("");
                    descriptionTextBox.setText(text);
                    descriptionTextBox.positionCaret(caret);
                }
                descriptionTextBox.positionCaret(caret);
            }
            catch (IndexOutOfBoundsException e) {
                createWarning("Failed to update note: " + e.getMessage());
            }
        });
    }

}
