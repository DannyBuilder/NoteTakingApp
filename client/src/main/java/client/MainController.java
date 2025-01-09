package client;
import commons.*;
import commons.Collection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.util.*;

public class MainController {

    @FXML
    private VBox rootVBox;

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
    private MenuButton colorButton;

    @FXML
    private Button newCollectionButton;

    @FXML
    private TableView<Note> noteContainer;

    @FXML
    private TableColumn<Note, String> notesColumn;

    @FXML
    private AnchorPane rootPane;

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
    TextField searchField;

    @FXML
    Button newNoteButton;

    @FXML
    private WebView htmlPreview;

    @FXML
    private TableColumn<Note, String> collectionColumn;

    @FXML
    private Button embedFileButton;

    @FXML
    private ListView<HBox> embeddedFilesList;

    @FXML
    private Button collectionSettingsButton;

    private int textFieldCounter;

    private Note selectedNote = null;
    public commons.Collection currentCollection = null;
    private boolean choice = false;
    public Collection defaultCollection = null;

    private ObservableList<Note> filteredNotess = FXCollections.observableArrayList();

    //logger for the exception used in the deleteNote method
    static final Logger logger = LoggerFactory.getLogger(MainController.class);

    public RestTemplate restTemplate;

    private boolean isSearching = false;

    private final NoteService noteService = new NoteService();

    public final String defaultCollectionName = "default";
    public List<UndoItem> undoList = new ArrayList<>();


    private boolean isUpdating = false;
    private RefreshThread refreshThread;

    private boolean isRenamingFile = false; // Flag to track renaming operation
    private boolean isCriticalOperationInProgress = false;


    private Boolean isWaitingForAnswerAfterDeletingCollection = false;

    private String DARK_MODE = "clientCss/darkMode.css";
    private String LIGHT_MODE = "clientCss/lightMode.css";
    private String BLUE_MODE = "clientCss/blueMode.css";
    private String GREEN_DARK_MODE = "clientCss/greenDarkMode.css";
    private String RED_MODE = "clientCss/redMode.css";

    private String CURRENT_MODE = LIGHT_MODE;
    private String cssForMarkdown = "background-color: #ffffff;" +
            "color: #000000";

    private final List<File> generatedHtmlFiles = new ArrayList<>();

    @FXML
    private HBox tagContainer;  // VBox to dynamically add ComboBoxes
    List<ComboBox<String>> tagComboBoxes = new ArrayList<>();
    ObservableList<String> allTags = FXCollections.observableArrayList();

    // Tags Filter
    @FXML
    private Button clearTagsButton;
    Set<String> selectedTags = new HashSet<>();

    private UiUtilities uiUtilities;
    private CollectionUtilities collectionUtilities;
    private GeneralUtilities generalUtilities;
    private NoteUtilities noteUtilities;
    private SearchUtilities searchUtilities;
    private ClientInteractionUtilities clientInteractionUtilities;

    public MainController() {
        this.restTemplate = new RestTemplate();
    }

    public MainController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void setupUiUtilities(UiUtilities uiUtilities) {
        this.uiUtilities = uiUtilities;
    }

    public void setupCollectionUtilities(CollectionUtilities collectionUtilities) {
        this.collectionUtilities = collectionUtilities;
    }

    public void setupGeneralUtilities(GeneralUtilities generalUtilities) {
        this.generalUtilities = generalUtilities;
    }

    public void setupNoteUtilities(NoteUtilities noteUtilities) {
        this.noteUtilities = noteUtilities;
    }

    public void setupSearchUtilities(SearchUtilities searchUtilities) {
        this.searchUtilities = searchUtilities;
    }

    public void setupClientInteractionUtilities(ClientInteractionUtilities clientInteractionUtilities) {
        this.clientInteractionUtilities = clientInteractionUtilities;
    }


    // Instantiating everything:


    public void setupUtilities(){

        // Instantiate UiUtilities
        UiUtilities uiUtilities = new UiUtilities(searchField, collectionColumn, notesColumn, descriptionTextBox,
                editTitleField, titleLabel, htmlPreview, embeddedFilesList, noteContainer);

        // Instantiate CollectionUtilities
        CollectionUtilities collectionUtilities = new CollectionUtilities(searchInAllCheckbox, noteContainer, searchField, collectionMenu);

        // Instantiate NoteUtilities
        NoteUtilities noteUtilities = new NoteUtilities(noteContainer, descriptionTextBox);

        // Instantiate ClientInteractionUtilities
        ClientInteractionUtilities clientInteractionUtilities = new ClientInteractionUtilities(
                noteContainer, searchField, descriptionTextBox, arrowRight, collectionMenu, newNoteButton);

        // Instantiate SearchUtilities
        SearchUtilities searchUtilities = new SearchUtilities(tagContainer, searchField, searchInAllCheckbox,
                collectionColumn, noteContainer, descriptionTextBox);

        // Instantiate GeneralUtilities
        GeneralUtilities generalUtilities = new GeneralUtilities(uiUtilities, this, collectionUtilities,
                noteUtilities, descriptionTextBox, noteContainer);

        System.out.println("Instantiated Utilities... 1/3");

        // Set up dependencies for each utility class
        uiUtilities.setupMainController(this);
        uiUtilities.setupGeneralUtilities(generalUtilities);
        uiUtilities.setupCollectionUtilities(collectionUtilities);
        uiUtilities.setupNoteUtilities(noteUtilities);
        uiUtilities.setupSearchUtilities(searchUtilities);

        collectionUtilities.setupMainController(this);
        collectionUtilities.setupNoteUtilities(noteUtilities);

        noteUtilities.setupMainController(this);
        noteUtilities.setupUiUtilities(uiUtilities);
        noteUtilities.setupSearchUtilities(searchUtilities);
        noteUtilities.setupGeneralUtilities(generalUtilities);

        clientInteractionUtilities.setupMainController(this);

        searchUtilities.setupMainController(this);
        searchUtilities.setupNoteUtilities(noteUtilities);
        searchUtilities.setupUiUtilities(uiUtilities);
        searchUtilities.setupCollectionUtilities(collectionUtilities);

        generalUtilities.setupMainController(this);
        generalUtilities.setupNoteUtilities(noteUtilities);
        generalUtilities.setupUiUtilities(uiUtilities);
        generalUtilities.setupCollectionUtilities(collectionUtilities);

        System.out.println("Setup Controllers... 2/3");

        // Set up the MainController's references to utility classes
        this.setupUiUtilities(uiUtilities);
        this.setupCollectionUtilities(collectionUtilities);
        this.setupGeneralUtilities(generalUtilities);
        this.setupNoteUtilities(noteUtilities);
        this.setupSearchUtilities(searchUtilities);
        this.setupClientInteractionUtilities(clientInteractionUtilities);
        System.out.println("Setup MainController... 3/3");
    }


    // getters and setters

    public Collection getDefaultCollection() {
        return defaultCollection;
    }

    public void setDefaultCollection(Collection defaultCollection) {
        this.defaultCollection = defaultCollection;
    }

    public Note getSelectedNote() {
        return selectedNote;
    }

    public Collection getCurrentCollection() {
        return currentCollection;
    }

    public void setCurrentCollection(Collection currentCollection) {
        this.currentCollection = currentCollection;
    }

    public List<File> getGeneratedHtmlFiles() {
        return generatedHtmlFiles;
    }

    public void setSelectedNote(Note note) {
        this.selectedNote = note;
    }

    public Boolean getIsSearching() {
        return isSearching;
    }

    /**
     * This is run when the NoteController is initialised.
     * The app is loaded, refreshed and everything is fetched
     */
    @FXML
    public void initialize() {

        setupUtilities();

        this.restTemplate = new RestTemplate();

        htmlPreview.getEngine().setJavaScriptEnabled(true);

        defaultCollection = collectionUtilities.createDefaultCollection();

        currentCollection = defaultCollection;

        collectionMenu.setText(currentCollection.getName());

        refreshThread = new RefreshThread(uiUtilities, searchUtilities);
        refreshThread.startThread();

        //setupColletionColumn();
        uiUtilities.setupEditableNotesColumn(); // Call the method to set up the editable column
        uiUtilities.refreshNotes();
        uiUtilities.setMarkDownTutorial();
        generalUtilities.setupKeybindListener();
        searchInAllCheckbox.setOnAction(event -> searchUtilities.filterNotes());
        // Listen for changes in the search field
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            searchUtilities.filterNotes(); // Filter and highlight notes dynamically
        });


        // Listen for changes on FocusProperty of searchField
        // (true when client is focused on textField and false if it is otherwise)
        searchField.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (searchField.getText().isEmpty()) {
                refreshCollections();
            }
        });

        // Deleting temporary HTML files when the app closes
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            for (File file : generatedHtmlFiles) {
                // Ensure the file is not already deleted
                if (file.exists()) {
                    if (file.delete()) {
                        System.out.println("Deleted temporary file: " + file.getAbsolutePath());
                    } else {
                        System.err.println("Failed to delete file: " + file.getAbsolutePath());
                    }
                } else {
                    System.out.println("File already deleted: " + file.getAbsolutePath());
                }
            }
        }));
        rootVBox.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            clientInteractionUtilities.keyBoardShortcuts(event);
        });


        // Automatically saves the note and updates the preview
        // when the description changes
        descriptionTextBox.textProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if(selectedNote != null && Objects.equals(selectedNote.getText(), oldValue) && !Objects.equals(oldValue, newValue)){
                        textFieldCounter += 1;
                        if(textFieldCounter % 2 == 0) {
                            UndoItem undoAction = new undoTyping(selectedNote.getText(), selectedNote.getId(), 2);
                            undoList.add(undoAction);
                        }
                        selectedNote.setText(newValue);  // Update note text immediately in memory
                        noteUtilities.saveNoteToDatabase();            // Save to database
                        uiUtilities.refreshTagsAndPreview();         // Update tags dynamically and refresh WebView
                        if(textFieldCounter >= 10){
                            int x = 0;
                            while(x < 5 && undoList.size() >= 2 && undoList.getLast() instanceof undoTyping
                                    && undoList.get(undoList.size() - 2) instanceof undoTyping){
                                undoList.removeLast();
                                x ++;
                            }
                            UndoItem undoMore = new undoTyping(undoList.getLast().getValue(), selectedNote.getId(), x*2);
                            undoList.add(undoMore);
                            textFieldCounter = 0;
                        }
                    }
                });

        // Add listener to note selection to toggle file UI elements
        noteContainer.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            selectedNote = newValue;
            uiUtilities.refreshEmbeddedFiles();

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
                } catch (Exception _) {
                }
            }
        });

        // Setup the tag filter
        searchUtilities.initializeTags();
        searchUtilities.addTagComboBox();  // Add the first tag selection box


        // Add a listener or onAction in FXML for the clear button
        clearTagsButton.setOnAction(event -> clearAllTags());

        initializeColors();
        generalUtilities.readSavedColor();
        searchField.requestFocus();
    }

    public void refreshNotes(){
        uiUtilities.refreshNotes();
    }

    @FXML
    public void undoClick() {
        Stage popup = new Stage();
        popup.setTitle("Undo Actions");
        popup.initModality(Modality.APPLICATION_MODAL);

        ListView<String> listOfUndoItems = new ListView<>();
        //Collection[] collections = getAllCollections();

        ObservableList<String> UndoItemsListed = FXCollections.observableArrayList();
        for(UndoItem undo : undoList){
            UndoItemsListed.add(undo.getDescription());
        }
        ObservableList<UndoItem> reversedList = FXCollections.observableArrayList(undoList);
        java.util.Collections.reverse(reversedList);
        UndoItemsListed.clear();
        for (UndoItem undo : reversedList) {
            UndoItemsListed.add(undo.getDescription());
        }
        listOfUndoItems.setItems(UndoItemsListed);

        // 2 Click action
        listOfUndoItems.setOnMouseClicked((MouseEvent event) -> {
            if (event.getClickCount() == 2) {
                String selectedUndoItem = null;
                try {
                    int selectedIndex = listOfUndoItems.getSelectionModel().getSelectedIndex();
                    boolean check = true;
                    while(check && selectedIndex > 0){
                        check = generalUtilities.resolve();
                        selectedIndex -= 1;
                    }
                } catch (Exception e) {
                    popup.close();
                }
                generalUtilities.resolve();
                popup.close();
            }
        });
        VBox listUndoItems = new VBox(listOfUndoItems);
        Scene scene = new Scene(listUndoItems, 400, 300);
        scene.getStylesheets().add(CURRENT_MODE);
        popup.setScene(scene);
        popup.showAndWait();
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
        popup.initModality(Modality.APPLICATION_MODAL);

        //A ListView used to display all Collections in DB
        ListView<String> listOfCollections = new ListView<>();
        Collection[] collections = collectionUtilities.getAllCollections();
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
                        List<Note> notesList = selectedCollection.getNotes();
                        long repeats =  notesList.stream().map(Note::getTitle)
                                .filter(note -> note.equals(selectedNote.getTitle())).count();
                        generalUtilities.handleRepeatingTitles(repeats, popup);
                        popup.close();
                        UndoItem undoAction = new undoMoveFromCollection(currentCollection, selectedNote.getId());
                        undoList.add(undoAction);
                        noteUtilities.handleMovingNote(selectedCollection);


                    }else{
                        uiUtilities.createWarning("Note is not selected!"+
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
        scene.getStylesheets().add(CURRENT_MODE);
        popup.setScene(scene);
        popup.showAndWait();
    }

    @FXML
    public void clickDeleteCollection(){
        if(currentCollection.getId() == defaultCollection.getId()){
            uiUtilities.createWarning("Deleting default collection is not possible!");
        }else{
            boolean choice = uiUtilities.createPopup("Do you want to delete collection" + "\n\"" +
                    currentCollection.getName() + "\"?");
            if (choice){
                Note[] notes = collectionUtilities.getNotesCollection();
                ArrayList<Note> notesToDelete = new ArrayList<>(List.of(notes));
                for(Note note : notesToDelete){
                    System.out.println(note.getId());
                    noteUtilities.deleteNote(note);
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
                uiUtilities.refreshNotes();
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
    public void clickNewCollection() {
        String name = generalUtilities.generateNewName(collectionText.getText());

        if(name.trim().equals(defaultCollectionName)) {
            System.out.println("Cant name a collection ALL");
            uiUtilities.createWarning("Cant name a collection ALL");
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
            uiUtilities.refreshNotes();
        }
    }


    /**
     * This method moves a note one place down in the collection list
     */
    @FXML
    public void arrowDown() {
        if(isSearching){
            uiUtilities.createWarning("You can't move notes down in priority while searching. "+
                    "\nPlease delete everything from the search bar.");
            return;
        }
        ObservableList<Note> notes = noteContainer.getItems();
        Note selectedNote = noteContainer.getSelectionModel().getSelectedItem();
        UndoItem undoAction = new undoMove(selectedNote.getPosition(), selectedNote.getId());
        undoList.add(undoAction);
        int notesSize = notes.size();
        if(selectedNote == null){return;}
        int currentSelectionIndex = noteContainer.getSelectionModel().getSelectedIndex();
        if (currentSelectionIndex + 1 < notes.size()) {
            notes.set(currentSelectionIndex, notes.get(currentSelectionIndex + 1));
            notes.set(currentSelectionIndex + 1, selectedNote);
        }
        noteUtilities.updatePosition();
        uiUtilities.refreshNotes();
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
            uiUtilities.createWarning("You can't prioritize notes while searching."+
                    "\nPlease delete everything from the search bar.");
            return;
        }
        ObservableList<Note> notes = noteContainer.getItems();
        Note selectedNote = noteContainer.getSelectionModel().getSelectedItem();
        UndoItem undoAction = new undoMove(selectedNote.getPosition(), selectedNote.getId());
        undoList.add(undoAction);
        if(selectedNote == null){return;}
        int currentSelectionIndex = noteContainer.getSelectionModel().getSelectedIndex();
        if (currentSelectionIndex > 0) {
            notes.set(currentSelectionIndex, notes.get(currentSelectionIndex - 1));
            notes.set(currentSelectionIndex - 1, selectedNote);
        }
        noteUtilities.updatePosition();
        uiUtilities.refreshNotes();
        if(currentSelectionIndex == 0){
            noteContainer.getSelectionModel().select(0);
        }else if(currentSelectionIndex >= 0){
            noteContainer.getSelectionModel().select(currentSelectionIndex - 1);
        }
    }

    @FXML
    public void clickCollectionSettings() {
        System.out.println("ccs");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("scenes/newScene.fxml"));
            Parent root = loader.load();
            collectionSettingsButton.setDisable(true);

            collectionSceneController csc = loader.getController();

            csc.setupCollectionUtilities(collectionUtilities);
            csc.setupMainController(this);
            csc.setupNoteUtilities(noteUtilities);
            csc.setupUiUtilities(uiUtilities);

            Stage newStage = new Stage();
            newStage.setTitle("New Scene");
            newStage.setScene(new Scene(root));
            newStage.initModality(Modality.APPLICATION_MODAL);

            newStage.setResizable(false);

            newStage.show();

            newStage.setOnCloseRequest(event -> {
                System.out.println("Second scene is closed.");
                collectionSettingsButton.setDisable(false);
            });

            csc.updateCollectionsList(); // show all collections in menu before launch.
        } catch (Exception e) {
            e.printStackTrace();
        }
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
                uiUtilities.createWarning("You can't delete when searching in all collections. ");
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
        boolean choice = uiUtilities.createPopup("Do you want to delete note" + "\n\"" +
                selectedNote.getTitle() + "\"?");
        if(choice){
            collectionUtilities.handleDeletionOfCollection(selectedNote1, temp, tempBoolean);
        }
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
            uiUtilities.createWarning(s);
            return;
        }
        collectionMenu.getItems().clear();

        List<Collection> collections = Arrays.stream(collectionUtilities.getAllCollections()).toList();

        for(Collection c : collections){
            MenuItem item = new MenuItem(c.getName());
            item.setId(c.getId().toString());
            item.setOnAction(event -> selectCollection(item.getId()));
            collectionMenu.getItems().add(item);
        }
        System.out.println(currentCollection.getId());
        uiUtilities.refreshNotes();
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
        uiUtilities.refreshNotes();
        noteContainer.getSelectionModel().select(null);
        uiUtilities.setMarkDownTutorial();
    }


    /**
     * This method creates a new Note with the
     * title provided when the New Note button is clicked
     */
    @FXML
    public void clickNewNote() {

        if(isSearching){
            uiUtilities.createWarning("You can't add a new note while searching. "+
                    "\nPlease delete everything from the search bar.");
            return;
        }

        String title = generalUtilities.generateNewTitle("Untitled Note");
        String text = "";

        Note newNote = new Note();
        newNote.setText(text);
        newNote.setTitle(title);
        newNote.setPosition(noteUtilities.getNotesDB().length + 1);
        System.out.println("Creating " + newNote.toString());


        //I used a RestTemplate to post (and get) the Note Object https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/client/RestTemplate.html
        //String dataBase2 = "http://localhost:8080/notes";
        //restTemplate.postForObject(dataBase2, newNote, Void.class);

        String database2 = "http://localhost:8080/notes";
        restTemplate.postForObject(database2, newNote, Void.class);

        Note[] notes = noteUtilities.getNotesDB();
        int nextId = (int) notes[notes.length-1].getId();
        newNote.setId(nextId);

        String dataBase = "http://localhost:8080/collections/" + currentCollection.getId() + "/notes/" + newNote.getId();
        restTemplate.postForObject(dataBase, newNote, Void.class);

        /*
        if (currentCollection != defaultCollection){
            String dataBase3 = "http://localhost:8080/collections/" + defaultCollection.getId() + "/notes/" + newNote.getId();
            restTemplate.postForObject(dataBase3, newNote, Void.class);
        }*/
        uiUtilities.refreshNotes();

        currentCollection.addNote(newNote);

        noteContainer.getSelectionModel().select(collectionUtilities.getNotesCollection().length - 1);
        noteContainer.edit(collectionUtilities.getNotesCollection().length - 1, notesColumn);

        //System.out.println(currentCollection.getNotes().size());
    }

    @FXML
    private void clearAllTags() {
        if (selectedTags.isEmpty()) {
            uiUtilities.showNonBlockingWarning("No tags to clear.");
            return;
        }

        // Clear the selected tags and reset the UI
        selectedTags.clear();
        tagContainer.getChildren().clear();
        tagComboBoxes.clear();
        searchUtilities.addTagComboBox();

        // Apply search query without resetting the search field
        ObservableList<Note> filteredNotes = searchUtilities.getAllNotes().filtered(note ->
                note.getTitle().toLowerCase().contains(searchField.getText().toLowerCase()) ||
                        note.getText().toLowerCase().contains(searchField.getText().toLowerCase())
        );

        // Update the notes in the TableView while maintaining search results
        noteContainer.setItems(filteredNotes);
        noteContainer.refresh();
    }

    /**
     * Handles the embedding of a file into the currently selected note.
     * Displays a file chooser to select a file, uploads it to the backend,
     * updates the UI, and refreshes the embedded files list.
     */
    @FXML
    public void embedFile() {
        if (selectedNote == null) {
            uiUtilities.createWarning("Please select a note to embed a file.");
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
                    uiUtilities.refreshEmbeddedFiles();
                    UndoItem undoAction = new undoAddFile(uploadedFile, selectedNote.getId());
                    undoList.add(undoAction);
                } else {
                    uiUtilities.createWarning("Failed to upload file: Response was not OK.");
                }
            } catch (Exception e) {
                uiUtilities.createWarning("Failed to upload file: " + e.getMessage());
            }
        }
    }

    /**
     * Deletes a specified embedded file from the selected note.
     * Sends a DELETE request to the backend, removes the file locally,
     * updates the UI, and removes the file entry from the description text box.
     * @param file The EmbeddedFile to be deleted.
     */
    @FXML
    public void deleteFile(EmbeddedFile file) {
        if (selectedNote == null) {
            uiUtilities.createWarning("No note selected. Please select a note first.");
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
                    uiUtilities.removeEntryFromDescriptionTextBox(file.getId());

                    // Refresh the embedded files list in the UI
                    uiUtilities.refreshEmbeddedFiles();
                    UndoItem undoAction = new undoDelFile(file, selectedNote.getId());
                    undoList.add(undoAction);
                } else if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
                    uiUtilities.createWarning("The file does not exist on the server.");
                } else {
                    uiUtilities.createWarning("Failed to delete file: Unexpected server response.");
                }
            } catch (Exception e) {
                uiUtilities.createWarning("Failed to delete file: " + e.getMessage());
            }
        } else {
            // If the user cancels, do nothing
            System.out.println("File deletion canceled by user.");
        }

        isCriticalOperationInProgress = false; // Reset flag
    }


    /**
     * Renames an embedded file within the selected note.
     * Prompts the user for a new name, sends a PUT request to the backend to rename the file,
     * updates the local file name, and refreshes the embedded files list.
     * @param file The EmbeddedFile to be renamed.
     */
    @FXML
    public void renameFile(EmbeddedFile file) {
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
                    String oldName = file.getName();
                    file.setName(newFileName); // Update the local file object

                    // Call the updated renameEntryInDescriptionTextBox
                    uiUtilities.renameEntryInDescriptionTextBox(file.getId(), newFileName);

                    // Refresh the embedded files list in the UI
                    uiUtilities.refreshEmbeddedFiles();
                    UndoItem undoAction = new undoRenameFile(file, oldName, selectedNote.getId());
                    undoList.add(undoAction);
                }

            } catch (Exception e) {
                uiUtilities.createWarning("Failed to rename file: " + e.getMessage());
            }
            finally {
                isRenamingFile = false; // Reset flag after renaming is complete
            }
        });
        if (result.isEmpty()) {
            isRenamingFile = false; // Reset flag if the dialog is canceled
        }
    }

    /**
     * This method initialize the DropDown Menu with available color versions
     * It adds new Items to the colorButton and sets the onAction function for the items
     */
    @FXML
    public void initializeColors(){

        colorButton.getItems().clear();

        MenuItem lightMode = new MenuItem("Light Mode");
        lightMode.setStyle(
                "-fx-background-color: #e0e0e0;"
        );
        colorButton.getItems().add(lightMode);
        MenuItem darkMode = new MenuItem("Dark Mode");
        darkMode.setStyle(
                "-fx-background-color: #3c3f41;" +
                        "-fx-border-color: #e0e0e0;"
        );
        colorButton.getItems().add(darkMode);
        MenuItem blueMode = new MenuItem("Blue Mode");
        blueMode.setStyle(
                "-fx-background-color: #3b87e3;" +
                        "-fx-border-color: silver;"
        );
        colorButton.getItems().add(blueMode);
        MenuItem greenMode = new MenuItem("Green Mode");
        greenMode.setStyle(
                "-fx-background-color: #51ff43;" +
                        "-fx-border-color: black;"
        );
        colorButton.getItems().add(greenMode);
        MenuItem redMode = new MenuItem("Red Mode");
        redMode.setStyle(
                "-fx-background-color: #ef0606;" +
                        "-fx-border-color: black;"
        );
        colorButton.getItems().add(redMode);


        lightMode.setOnAction(e -> uiUtilities.changeColor("light"));
        darkMode.setOnAction(e -> uiUtilities.changeColor("dark"));
        blueMode.setOnAction(e -> uiUtilities.changeColor("blue"));
        greenMode.setOnAction(e -> uiUtilities.changeColor("green"));
        redMode.setOnAction(e -> uiUtilities.changeColor("red"));
    }

    @FXML
    public void escapeButtonSearch(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            searchField.requestFocus();
        }
    }

    /**
     * When a person is ready with what he wants to edit he can press enter
     * This sets the title of the current note, saves it to the database
     * resets the table view we can see the new title
     * and selects the note again so label can show up and everything is cleaned
     * @param actionEvent clicking enter
     */
    @FXML
    public void handleEditTextFieldAction(ActionEvent actionEvent) {
        titleLabel.setText(editTitleField.getText());
        selectedNote.setTitle(editTitleField.getText());

        noteUtilities.saveNoteToDatabase();
        refreshNotes();
        noteContainer.getSelectionModel().select(selectedNote);
    }


}
