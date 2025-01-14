package client;

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.*;
import commons.Collection;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.concurrent.Worker;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import netscape.javascript.JSObject;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;

import java.io.*;
import java.util.*;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.http.MediaType;
import org.commonmark.node.*;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;


public class NoteController {

    public MenuButton languageMenu;
    public Label filterText;
    @FXML
    private VBox rootVBox;

    @FXML
    private Button arrowDown;

    @FXML
    private Button arrowUp;

    @FXML
    private Label statusBar;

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
    private Button embedFileButton;

    @FXML
    private ListView<HBox> embeddedFilesList;

    @FXML
    private Button collectionSettingsButton;

    protected String currentPortNumber = "8080";

    private int textFieldCounter;
    private boolean isEditing = false;

    private Note selectedNote = null;
    public Collection currentCollection = null;
    private boolean choice = false;
    public Collection defaultCollection = null;

    private static ObservableList<Note> allNotes = FXCollections.observableArrayList();
    private ObservableList<Note> filteredNotess = FXCollections.observableArrayList();

    //logger for the exception used in the deleteNote method
    static final Logger logger = LoggerFactory.getLogger(NoteController.class);

    public RestTemplate restTemplate;

    private boolean isSearching = false;

    private final NoteService noteService = new NoteService();

    public final String defaultCollectionName = "default";
    public List<UndoItem> undoList = new ArrayList<>();


    private boolean isUpdating = false;
    private RefreshThread refreshThread;

    private Boolean isEditingTitle = false;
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

    @FXML
    private HBox tagContainer;  // VBox to dynamically add ComboBoxes
    List<ComboBox<String>> tagComboBoxes = new ArrayList<>();
    ObservableList<String> allTags = FXCollections.observableArrayList();



    // Tags Filter
    @FXML
    private Button clearTagsButton;
    Set<String> selectedTags = new HashSet<>();


    // Language
    private ResourceBundle bundle;
    private Locale currentLocale;

    /**
     * A getter of allNotes used for testing
     * @return allNotes
     */
    public static ObservableList<Note> getAllNotes() {
        return allNotes;
    }

    /**
     * This method adds a note to allNotes for testing purposes
     * @param note
     */
    public static void allNotesAdd(Note note){
        allNotes.add(note);
    }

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
     * This method creates a popup with a given text and yes / no choice options
     * @param text text which should be included in the popup
     * @return choice - boolean choice
     */
    public boolean createPopup(String text){
        choice = false;
        Stage popupStage = new Stage();
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.setTitle("Warning");
        Label confirmationText = new Label(text);
        Label spaces = new Label("   ");
        Button yesButton = new Button("yes");
        Button noButton = new Button("no");
        yesButton.setOnMouseClicked((MouseEvent event) -> {
            popupStage.close();
            choice = true;
        });
        yesButton.setOnKeyPressed(event -> {
            if(event.getCode() == KeyCode.ENTER){
                popupStage.close();
                choice = true;
            }
        });
        noButton.setOnMouseClicked((MouseEvent event) -> {
            popupStage.close();
            choice = false;
        });
        noButton.setOnKeyPressed(event -> {
            if(event.getCode() == KeyCode.ENTER){
                popupStage.close();
                choice = false;
            }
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
        return choice;
    }

    /**
     * This method is yet to be implemented
     */
    @FXML
    public void undoClick() {
        Stage popup = new Stage();
        popup.setTitle("Undo Actions");
        popup.initModality(Modality.APPLICATION_MODAL);

        ListView<String> listOfUndoItems = new ListView<>();
        //Collection[] collections = getAllCollections();

        ObservableList<String> UndoItemsListed = FXCollections.observableArrayList();
        String dataBase = "http://localhost:"+currentPortNumber+"/undo";
        UndoItem[] undoActions = (restTemplate.getForObject(dataBase, UndoItem[].class));
        if(undoActions == null){
            createWarning("No Undo Actions created yet!");
            return;
        }
        undoList = (List.of(undoActions));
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
                        check = resolve();
                        selectedIndex -= 1;
                    }
                } catch (Exception e) {
                    popup.close();
                }
                resolve();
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
     * This method resolves and deletes the last (most recent) undoItem
     * Will be mapped to ctrl + z
     * @return check for whether the method was resolved as expected
     */
    public boolean resolve(){
        String dataBase = "http://localhost:"+currentPortNumber+"/undo";
        UndoItem[] undoActions = (restTemplate.getForObject(dataBase, UndoItem[].class));
        if(undoActions == null || undoActions.length == 0){
            return false;
        }
        undoList = (List.of(undoActions));
        UndoItem undoItem = undoList.getLast();
        Note selected = getNoteById(undoItem.getNote());
        if(undoItem.getType().equals("move")){
            refreshNotes();
            int currentPosition = selected.getPosition();
            ObservableList<Note> notes = noteContainer.getItems();
            try {
                if(currentPosition > undoItem.getPosition() && currentPosition - 1 >= 0) {
                    notes.set(currentPosition, notes.get(currentPosition - 1));
                    notes.set(currentPosition - 1, selected);
                }
                if(currentPosition < undoItem.getPosition() && currentPosition + 1 < notes.size()) {
                    notes.set(currentPosition, notes.get(currentPosition + 1));
                    notes.set(currentPosition + 1, selected);
                }
                updatePosition();
            }catch(Exception e){
                createWarning("Request was not resolved");
                return false;
            }
        }
        else if(undoItem.getType().equals("typing")){
            selected.setText(undoItem.getOldName());
            updateNoteInDatabase(selected);
        }
        refreshNotes();
        noteContainer.getSelectionModel().select(selected.getPosition());
        String database2 = "http://localhost:"+currentPortNumber+"/undo";
        restTemplate.delete(database2, Void.class);
        return true;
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

                        boolean choice = createPopup("Do you want to move " + selectedNote.getTitle() +
                                " to\n " + selectedCollection.getName());
                        if(choice) {
                            List<Note> notesList = selectedCollection.getNotes();
                            long repeats = notesList.stream().map(Note::getTitle)
                                    .filter(note -> note.equals(selectedNote.getTitle())).count();
                            handleRepeatingTitles(repeats, popup);
                            popup.close();
                            UndoItem undoAction = new undoMoveFromCollection(currentCollection, selectedNote.getId()).getUndo();
                            handleMovingNote(selectedCollection);
                            statusBar.setStyle("-fx-text-fill: #17a2b8;");
                            statusBar.setText("Moved " + selectedNote.getTitle() + " to " + selectedCollection.getName() + " →");
                        }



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
        scene.getStylesheets().add(CURRENT_MODE);
        popup.setScene(scene);
        popup.showAndWait();
    }

    /**
     * This method is used to handle repeating titles logic
     * @param repeats
     */
    private void handleRepeatingTitles(long repeats, Stage popup){
        if(repeats >= 1){
            boolean choice = createPopup("This collection already contains " +
                    "a note with this title!\nDo you want to proceed with an indexed title?");
            if(!choice){
                popup.close();
                return;
            }
        }
    }

    /**
     * This method is used to handle moving a note to a different collection
     * @param selectedCollection collection that was selected
     */
    private void handleMovingNote(Collection selectedCollection){
        String dataBaseDel = "http://localhost:"+currentPortNumber+"/collections/" +
                currentCollection.getId() + "/notes/" +
                selectedNote.getId();
        String dataBasePost = "http://localhost:"+currentPortNumber+"/collections/" +
                selectedCollection.getId() + "/notes/" +
                selectedNote.getId();
        restTemplate.delete(dataBaseDel);
        restTemplate.postForObject(dataBasePost, selectedNote,
                Void.class);
        Note temp = selectedNote;
        selectCollection(selectedCollection.getId().toString());
        temp.setTitle(generateNewTitle(temp.getTitle()));
        temp.setPosition(selectedCollection.getNotes().size() +  1);
        updateNoteInDatabase(temp);
        refreshNotes();
    }

    /** Called by collectionSceneController, in order to minimise having to make variable public
     * Deletes the current collection iff the current collection is not default. Warns the client of deleting a collection.
     * By deleting a collection all notes within that collection are lost.
     */
    public void updatePrivateCollectionname() {
        collectionMenu.setText(currentCollection.getName());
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
        UndoItem undoAction = new undoMove(selectedNote.getPosition(), selectedNote.getId()).getUndo();
        int notesSize = notes.size();
        if(selectedNote == null){return;}
        int currentSelectionIndex = noteContainer.getSelectionModel().getSelectedIndex();
        if (currentSelectionIndex + 1 < notes.size()) {
            notes.set(currentSelectionIndex, notes.get(currentSelectionIndex + 1));
            notes.set(currentSelectionIndex + 1, selectedNote);
        }
        updatePosition();
        refreshNotes();
        statusBar.setStyle("-fx-text-fill: blue;");
        statusBar.setText("Moved note " + selectedNote.getTitle() + " down ↓");
        if(currentSelectionIndex == notesSize - 1){
            noteContainer.getSelectionModel().select(currentSelectionIndex);
        }else if(currentSelectionIndex >= 0){
            noteContainer.getSelectionModel().select(currentSelectionIndex + 1);
        }
        String database2 = "http://localhost:"+currentPortNumber+"/undo";
        restTemplate.postForObject(database2, undoAction, Void.class);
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
        UndoItem undoAction = new undoMove(selectedNote.getPosition(), selectedNote.getId()).getUndo();
        if(selectedNote == null){return;}
        int currentSelectionIndex = noteContainer.getSelectionModel().getSelectedIndex();
        if (currentSelectionIndex > 0) {
            notes.set(currentSelectionIndex, notes.get(currentSelectionIndex - 1));
            notes.set(currentSelectionIndex - 1, selectedNote);
        }
        updatePosition();
        refreshNotes();
        statusBar.setStyle("-fx-text-fill: blue;");
        statusBar.setText("Moved note " + selectedNote.getTitle() + " up ↑");
        if(currentSelectionIndex == 0){
            noteContainer.getSelectionModel().select(0);
        }else if(currentSelectionIndex >= 0){
            noteContainer.getSelectionModel().select(currentSelectionIndex - 1);
        }
        String database2 = "http://localhost:"+currentPortNumber+"/undo";
        restTemplate.postForObject(database2, undoAction, Void.class);
    }

    /**
     * this method updates the positions of notes
     * in a collection and pushes them to the database
     */
    public void updatePosition(){
        String dataBaseUrl = "http://localhost:"+currentPortNumber+"/notes";
        ObservableList<Note> notes = noteContainer.getItems();
        for(int i = 0; i < notes.size(); i++){
            notes.get(i).setPosition(i);
            restTemplate.put(dataBaseUrl + "/" + notes.get(i).getId(), notes.get(i));
        }
    }

    @FXML
    public void clickCollectionSettings() {
        System.out.println("ccs");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("scenes/newScene.fxml"), bundle);

            Parent root = loader.load();
            collectionSettingsButton.setDisable(true);

            collectionSceneController csc = loader.getController();
            csc.setBundleAndLocale(bundle, currentLocale);
            csc.setNoteController(this);


            Stage newStage = new Stage();
            newStage.setTitle("New Scene");
            newStage.setScene(new Scene(root));
            newStage.initModality(Modality.APPLICATION_MODAL);

            newStage.setResizable(false);

            newStage.show();

            newStage.setOnCloseRequest(event -> {
                System.out.println("Second scene is closed.");
                collectionSettingsButton.setDisable(false);
                System.out.println(currentPortNumber);
                refreshCollections();
            });

            csc.updateCollectionsList(); // show all collections in menu before launch.
        } catch (Exception e) {
            e.printStackTrace();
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
        alert.initModality(Modality.APPLICATION_MODAL);
        Optional<ButtonType> result = alert.showAndWait();
    }

    /**
     * This method is used to delete a chosen note. It also helps with resetting the selected note index
     * after deletion to the next index (so that a few notes can be deleted in a row easily)
     */
    @FXML
    public void clickDelNote() {
        if (!selectedTags.isEmpty()) {
            createWarning("Cannot delete a note while filtering by tags. " +
                    "\nPlease clear the tags first.");
            return;
        }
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
        boolean choice = createPopup("Do you want to delete note" + "\n\"" +
                                selectedNote.getTitle() + "\"?");
        if(choice){
            statusBar.setStyle("-fx-text-fill: red;");
            statusBar.setText("Deleted note " + selectedNote1.getTitle() + "\uD83D\uDDD1");
            handleDeletionOfCollection(selectedNote1, temp, tempBoolean);
        }
    }

    /**
     * This method is used to delete a collection
     */
    private void handleDeletionOfCollection(Note selectedNote1, String temp, boolean tempBoolean){
        int currentSelectionIndex = noteContainer.
                getSelectionModel().getSelectedIndex();
        if(currentSelectionIndex > 0){
            noteContainer.getSelectionModel().select(currentSelectionIndex - 1);
        }else if(currentSelectionIndex == 0){
            noteContainer.getSelectionModel().select(1);
        }
        selectedNote = selectedNote1;
        System.out.println("Selected:\n" + selectedNote +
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

    /**
     * Deletes the specified note from the database and refreshes the notes table.
     * It sends a request to delete only one, specific note.
     * @param note The note to be deleted.
     */
    public void deleteNote(Note note){

        if (!selectedTags.isEmpty()) {
            createWarning("Cannot delete a note while filtering by tags. " +
                    "\nPlease clear the tags first.");
            return;
        }

        long id = note.getId();

        currentCollection.removeNote(note); // fixes an important problem

        String dataBaseNoteDelete = "http://localhost:"+currentPortNumber+"/collections/" + currentCollection.getId() + "/notes/" + id;
        String database = "http://localhost:"+currentPortNumber+"/notes/" +id;
        try {
            restTemplate.delete(dataBaseNoteDelete);
            restTemplate.delete(database);
            System.out.println("Successfully deleted note with ID: " + id);
            String database2 = "http://localhost:"+currentPortNumber+"/undo/note/" + id;
            restTemplate.delete(database2, Void.class);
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
        if (currentPortNumber != null){
            String dataBase = "http://localhost:"+currentPortNumber+"/collections";
            return restTemplate.getForObject(dataBase, Collection[].class);
        } else {
            String dataBase = "http://localhost:8080/collections";
            return restTemplate.getForObject(dataBase, Collection[].class);
        }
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
        String dataBase = "http://localhost:"+currentPortNumber+"/collections/" + id;
        currentCollection = restTemplate.getForObject(dataBase, Collection.class);
        currentCollection.setId((long) Integer.parseInt(id));
        collectionMenu.setText(currentCollection.getName());

        // Reinitialize tags for the newly selected collection
        initializeTags();


        refreshNotes();
        noteContainer.getSelectionModel().select(null);
        setMarkDownTutorial();
        statusBar.setStyle("-fx-text-fill: purple;");
        statusBar.setText("Switched to " + currentCollection.getName());
    }

    /**
     * This method returns a unique name for a collection.
     * @return title
     * @param prompt (requested title)
     */
    public String generateNewName(String prompt){
        List<Collection> collectionList = List.of(getAllCollections());
        List<String> titlesWithPrompt = new ArrayList<>(collectionList.stream().map(Collection::getName)
                .filter(collection -> collection.contains(prompt)).toList());
        List<String> titlesBeingPrompt = new ArrayList<>(collectionList.stream().map(Collection::getName)
                .filter(collection -> collection.equals(prompt)).toList());
        // If the prompt is already taken (exact match exists), handle the numbering
        if (titlesBeingPrompt.size() > 0) {
            return handleNumberAssigning(prompt, titlesWithPrompt);
        }

        // If the prompt isn't taken or if no collection contains it, return the prompt as is
        return prompt;
    }

    public static String handleNumberAssigning(String prompt, List<String> titlesWithPrompt){
        int i = 1;
        boolean checkContains = false;

        for(String titles : titlesWithPrompt){
            checkContains = false;
            for(String titlesCheck : titlesWithPrompt) {
                if (titlesCheck.equals(prompt + " " + i)) {
                    checkContains = true;
                    break;
                }
            }
            if(!checkContains){
                return prompt + " " + (i);
            }
            i++;
        }
        return prompt + " " + (i + 1);
    }

    /**
     * This method returns a unique title.
     * @return title
     * @param prompt (requested title)
     */
    public String generateNewTitle(String prompt){
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        List<Note> notesList = List.of(getNotesCollection());
        List<String> titlesWithPrompt = new ArrayList<>(notesList.stream().map(Note::getTitle)
                .filter(note -> note.contains(prompt)).toList());
        List<String> titlesBeingPrompt = new ArrayList<>(notesList.stream().map(Note::getTitle)
                .filter(note -> note.equals(prompt)).toList());
        if(titlesBeingPrompt.size() <= 1){
            return prompt;
        }
        return handleNumberAssigning(prompt, titlesWithPrompt);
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
        if (!selectedTags.isEmpty()) {
            createWarning("Cannot add a new note while filtering by tags. " +
                    "\nPlease clear the tags first");
            return;
        }

        String title = generateNewTitle("Untitled Note");
        String text = "";

        Note newNote = new Note();
        newNote.setText(text);
        newNote.setTitle(title);
        newNote.setPosition(getNotesDB().length + 1);
        System.out.println("Creating " + newNote.toString());


        //I used a RestTemplate to post (and get) the Note Object https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/client/RestTemplate.html
        //String dataBase2 = "http://localhost:"+currentPortNumber+"/notes";
        //restTemplate.postForObject(dataBase2, newNote, Void.class);

        String database2 = "http://localhost:"+currentPortNumber+"/notes";
        restTemplate.postForObject(database2, newNote, Void.class);

        Note[] notes = getNotesDB();
        int nextId = (int) notes[notes.length-1].getId();
        newNote.setId(nextId);

        String dataBase = "http://localhost:"+currentPortNumber+"/collections/" + currentCollection.getId() + "/notes/" + newNote.getId();
        restTemplate.postForObject(dataBase, newNote, Void.class);

        /*
        if (currentCollection != defaultCollection){
            String dataBase3 = "http://localhost:"+currentPortNumber+"/collections/" + defaultCollection.getId() + "/notes/" + newNote.getId();
            restTemplate.postForObject(dataBase3, newNote, Void.class);
        }*/
        refreshNotes();

        currentCollection.addNote(newNote);

        noteContainer.getSelectionModel().select(getNotesCollection().length - 1);
        noteContainer.edit(getNotesCollection().length - 1, notesColumn);
        statusBar.setStyle("-fx-text-fill: green;");
        statusBar.setText("Added a new note ✎");

        //System.out.println(currentCollection.getNotes().size());
    }



    public Note[] getNotesFromCollectionsDatabase() {
        String database = "http://localhost:"+currentPortNumber+"/collections" + "/" + currentCollection.getId() + "/notes";
        return restTemplate.getForObject(database, Note[].class);
    }

    /**
     * This method accepts a list of titles and prints them out as
     * labels into the NotesContainer when the refresh button is clicked
     */
    @FXML
    public void refreshNotes() {
        if (searchField.getText().isEmpty()) {
        } else {
           // collectionColumn.setVisible(true);
        }
        //System.out.println("Notes refreshed");
        allNotes = FXCollections.observableArrayList(getNotesFromCollectionsDatabase());

        List<Note> noteList;
        if (!selectedTags.isEmpty()) {
            noteList = allNotes.filtered(note ->
                    selectedTags.stream().allMatch(tag -> note.getText().contains("#" + tag))
            );
        } else {
            noteList = allNotes;
        }

        String database2 = "http://localhost:"+currentPortNumber+"/undo/update";
        restTemplate.delete(database2, Void.class);

        // Create a mutable list to avoid UnsupportedOperationException
        List<Note> modifiableNoteList = new ArrayList<>(noteList);

        modifiableNoteList.sort(Comparator.comparingInt(Note::getPosition));

        Note previousSelection = null;
        if(noteContainer.isFocused()) {
             previousSelection = noteContainer.getSelectionModel().getSelectedItem();
        }
        noteContainer.setItems(FXCollections.observableArrayList(modifiableNoteList));

        if (previousSelection != null) {
            noteContainer.getSelectionModel().select(previousSelection);
            refreshTagsAndPreview();  // Refresh markdown after selection
        } else if (!modifiableNoteList.isEmpty()) {
            //noteContainer.getSelectionModel().select(0);
            refreshTagsAndPreview();
        } else {
            setMarkDownTutorial();
        }


        notesColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTitle()));

        initializeTags();

/*        collectionColumn.setCellValueFactory(cellData -> {
            int id = (int) cellData.getValue().getId();
            return new SimpleStringProperty(getCollectionFromNoteInefficient(id).getName());
        });*/
    }



    /**
     * This method complements the refreshNotes method and fetches all the titles in DB
     * @return an array of titles of all the notes
     */
    public Note[] getNotesDB(){
        String dataBase = "http://localhost:"+currentPortNumber+"/notes";
        return restTemplate.getForObject(dataBase, Note[].class);
    }

    /**
     * This method fetches all notes of the current collection
     * @return an array of titles of all the notes in the current collection
     */
    public Note[] getNotesCollection(){
        String dataBase = "http://localhost:"+currentPortNumber+"/collections/" + currentCollection.getId() + "/notes";
        if (currentCollection != null && currentCollection.getId() != 0){
            return restTemplate.getForObject(dataBase, Note[].class);
        }
        System.out.println("NAME: " + currentCollection.getName());
        return restTemplate.getForObject("http://localhost:"+currentPortNumber+"/collections/1/notes", Note[].class);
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
                        setMarkDownTutorial();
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
        String dataBase = "http://localhost:"+currentPortNumber+"/notes";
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
     * Apply localized text to all FXML elements dynamically.
     */
    private void applyLocalizedText() {
        // Update all dynamically added ComboBoxes
        for (ComboBox<String> comboBox : tagComboBoxes) {
            comboBox.setPromptText(bundle.getString("combo.tag.prompt"));
        }

    }

    /**
     * Load FXML with the selected resource bundle for localization.
     */
    private void loadFXMLWithBundle(Locale locale) {
        try {
            // Load the new bundle and FXML
            bundle = ResourceBundle.getBundle("languages", locale);
            currentLocale = locale;

            FXMLLoader loader = new FXMLLoader(getClass().getResource("scenes/note.fxml"), bundle);
            Parent loadedRoot = loader.load();

            // Replace current scene with the localized one
            Stage stage = (Stage) rootVBox.getScene().getWindow();
            stage.getScene().setRoot(loadedRoot);

            // Get the controller of the newly loaded FXML
            NoteController newController = loader.getController();

            // Transfer necessary state to the new controller
            newController.setStateFromOldController(this);

            // Save language preference
            saveLanguagePreference(locale);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setStateFromOldController(NoteController oldController) {
        this.selectedNote = oldController.selectedNote;
        this.currentCollection = oldController.currentCollection;
        this.allNotes = oldController.allNotes;
        this.defaultCollection = oldController.defaultCollection;
        this.currentLocale = oldController.currentLocale;
        this.bundle = oldController.bundle;
        this.restTemplate = oldController.restTemplate;

        // Restore the selected note in the UI
        if (selectedNote != null) {
            noteContainer.getSelectionModel().select(selectedNote);
            titleLabel.setText(selectedNote.getTitle());
            descriptionTextBox.setText(selectedNote.getText());
            refreshTagsAndPreview();
        }
    }


    /**
     * Switch to English language.
     */
    @FXML
    public void switchToEnglish() {
        Locale englishLocale = new Locale("en", "US");
        switchLanguage(englishLocale);
    }


    /**
     * Switch to Dutch language.
     */
    @FXML
    public void switchToDutch() {
        Locale dutchLocale = new Locale("nl", "NL");
        switchLanguage(dutchLocale);
    }

    /**
     * Switch to German language.
     */
    @FXML
    public void switchToGerman() {
        Locale germanLocale = new Locale("de", "DE");
        switchLanguage(germanLocale);
    }

    /**
     * @param newLocale The new locale to switch to.
     * Switch language dynamically and apply new localization to UI.
     */

    public void switchLanguage(Locale newLocale) {
        if (currentLocale != null && currentLocale.equals(newLocale)) {
            System.out.println("Language is already set to " + newLocale);
            return;
        }

        // Save the currently selected note
        Note previouslySelectedNote = selectedNote;

        currentLocale = newLocale; // Update the current locale
        saveLanguagePreference(newLocale); // Save new locale preference

        // Reload the FXML with the new language
        loadFXMLWithBundle(newLocale);

        // Restore the selected note after reloading the UI
        if (previouslySelectedNote != null) {
            selectedNote = previouslySelectedNote;

            // Ensure UI elements are updated with the selected note
            noteContainer.getSelectionModel().select(selectedNote); // Re-select the note in the table
            titleLabel.setText(selectedNote.getTitle()); // Update the title label
            descriptionTextBox.setText(selectedNote.getText()); // Update the description text area

            // Refresh tags and WebView content for the selected note
            refreshTagsAndPreview();
        }
    }



    /**
     * Save the selected language in a config file.
     */
    private void saveLanguagePreference(Locale locale) {
        try (FileWriter writer = new FileWriter("config.properties")) {
            Properties props = new Properties();
            props.setProperty("language", locale.toString());
            props.store(writer, null);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    /**
     * Load the previously selected language from the config file.
     */
    private Locale loadSavedLanguage() {
        try (InputStream input = new FileInputStream("config.properties")) {
            Properties props = new Properties();
            props.load(input);
            String lang = props.getProperty("language");
            return Locale.forLanguageTag(lang.replace('_', '-'));
        } catch (IOException e) {
            return Locale.ENGLISH; // Fallback to English
        }
    }

    /**
     * This is ran when the NoteController is initialised.
     * The app is loaded, refreshed and everything is fetched
     */
    @FXML
    public void initialize() {// Load the saved language for the initial state
        Locale savedLocale = loadSavedLanguage();
        bundle = ResourceBundle.getBundle("languages", savedLocale);
        currentLocale = savedLocale;
//        Locale savedLocale = loadSavedLanguage();
//        loadResourceBundle(savedLocale);
        applyLocalizedText();

        htmlPreview.getEngine().setJavaScriptEnabled(true);

        createDefaultCollection();

        currentCollection = defaultCollection;

        collectionMenu.setText(currentCollection.getName());

        refreshThread = new RefreshThread(this);
        refreshThread.startThread();

        //setupColletionColumn();
        setupEditableNotesColumn(); // Call the method to set up the editable column
        refreshNotes();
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
            keyBoardShortcuts(event);
        });


        // Automatically saves the note and updates the preview
        // when the description changes
        descriptionTextBox.textProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if(selectedNote != null && Objects.equals(selectedNote.getText(), oldValue) && !Objects.equals(oldValue, newValue)){
                        String database2 = "http://localhost:"+currentPortNumber+"/undo";
                        textFieldCounter += 1;
                        if(textFieldCounter % 2 == 0) {
                            UndoItem undoAction = new undoTyping(selectedNote.getText(), selectedNote.getId(), 2).getUndo();
                            restTemplate.postForEntity(database2, undoAction, Void.class);
                        }
                        if(textFieldCounter >= 10){
                            UndoItem[] undoActions = (restTemplate.getForObject("http://localhost:8080/undo", UndoItem[].class));
                            undoList = (List.of(undoActions));
                            int x = 0;
                            while(x < 4 && undoList.size() >= 3 && undoList.getLast().getType().equals("typing")
                                    && undoList.get(undoList.size() - 2).getType().equals("typing")){
                                database2 = "http://localhost:"+currentPortNumber+"/undo";
                                restTemplate.delete(database2, Void.class);
                                undoActions = (restTemplate.getForObject("http://localhost:8080/undo", UndoItem[].class));
                                undoList = (List.of(undoActions));
                                x ++;
                            }
                            x ++;
                            UndoItem undoMore = new undoTyping(undoList.getLast().getOldName(), selectedNote.getId(), x*2).getUndo();
                            database2 = "http://localhost:"+currentPortNumber+"/undo";
                            restTemplate.delete(database2, Void.class);
                            restTemplate.postForObject(database2, undoMore, Void.class);
                            textFieldCounter = 0;
                        }
                    }
                    assert selectedNote != null;
                    if(selectedNote != null) {
                        selectedNote.setText(newValue);
                    }// Update note text immediately in memory
                    saveNoteToDatabase();            // Save to database
                    refreshTagsAndPreview();         // Update tags dynamically and refresh WebView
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

        noteContainer.getSelectionModel().selectedItemProperty().addListener((observable, oldNote, newNote) -> {
            if (newNote != null) {
                selectedNote = newNote;
                titleLabel.setText(newNote.getTitle()); // Load selected note's title
                descriptionTextBox.setText(newNote.getText()); // Load selected note's text
                refreshEmbeddedFiles();
            }
            else {
                titleLabel.setText("Select a note");
            }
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
                }
            }
        });

        titleLabel.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                if (newValue.equals("Select a note")) {
                    setMarkDownTutorial();
                    descriptionTextBox.setVisible(false);
                }
            }
        });

        // Setup the tag filter
        initializeTags();
        addTagComboBox();  // Add the first tag selection box


        // Add a listener or onAction in FXML for the clear button
        clearTagsButton.setOnAction(event -> clearAllTags());

        initializeColors();
        readSavedColor();
        searchField.requestFocus();
        noteContainer.getSelectionModel().clearSelection();
        setMarkDownTutorial();
        titleLabel.setText("Select a note");
    }

    /**
     * This method handles some of the keyboard shortcuts such as moving from the search bar to
     * the notes, from the  notes to add button.
     * @param event A button clicked on the keyboard
     */
    private void keyBoardShortcuts(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            searchField.requestFocus();
            event.consume();
        }
        else if(event.getCode() == KeyCode.RIGHT && searchField.isFocused()){
            tagComboBoxes.get(0).requestFocus();
        }
        else if(tagComboBoxes.getFirst().isFocused()){
            tagsKeyboardShortcuts(event);
        }
        else if(event.getCode() == KeyCode.PLUS || event.getCode() == KeyCode.EQUALS){
            clickNewNote();
        }
        else if(event.getCode() == KeyCode.C && !descriptionTextBox.isFocused()){
            collectionMenu.requestFocus();
        }
        else if(event.getCode() == KeyCode.RIGHT &&
                collectionSettingsButton.isFocused()){
            tagComboBoxes.getFirst().requestFocus();
            event.consume();
        }
        else if (event.getCode() == KeyCode.UP &&
            searchField.isFocused()) {
            collectionMenu.requestFocus();
        }
        else if(event.getCode() == KeyCode.RIGHT &&
                collectionMenu.isFocused()){
            collectionSettingsButton.requestFocus();
            event.consume();
        }
        else if (event.getCode() == KeyCode.DOWN &&
                searchField.isFocused()) {
            if(noteContainer.getItems() != null) {
                noteContainer.getSelectionModel().select(0);
                noteContainer.requestFocus();
            }
        }
        else if (event.getCode() == KeyCode.DOWN &&
                noteContainer.getItems() != null &&
                noteContainer.getSelectionModel().getSelectedIndex() ==
                        noteContainer.getItems().size() - 1) {
            newNoteButton.requestFocus();
        }
        else{
            keyBoardShortcutsBugs(event);
        }

    }

    private void tagsKeyboardShortcuts(KeyEvent event) {
        if(event.getCode() == KeyCode.DOWN){
            descriptionTextBox.requestFocus();
            event.consume();
        }
        else if(event.getCode() == KeyCode.RIGHT){
            clearTagsButton.requestFocus();
        }
        else if(event.getCode() == KeyCode.ENTER){
            tagComboBoxes.getFirst().show();
        }
        else if(event.getCode() == KeyCode.LEFT){
            searchField.requestFocus();
        }
        else{
            keyBoardShortcutsBugs(event);
        }
    }

    /**
     * This method handles different keyboardShortcuts and ways the user can try to bug them
     * It handles cycling through collections and being able to type and go back to notes.
     * @param event
     */
    private void keyBoardShortcutsBugs(KeyEvent event) {
        if(event.getCode() == KeyCode.DOWN &&
        collectionMenu.isFocused()) {
            searchField.requestFocus();
            event.consume();
        }
        else if ((event.getCode() == KeyCode.DELETE) &&
                noteContainer.getItems() != null &&
                noteContainer.getSelectionModel().getSelectedIndex()<
                        noteContainer.getItems().size()){
            clickDelNote();
            if(noteContainer.getItems().isEmpty()) {
                titleLabel.setText("Select a note");
                descriptionTextBox.setVisible(false);
            }
        }
        else if (event.getCode() == KeyCode.UP &&
                descriptionTextBox.isFocused() &&
                descriptionTextBox.getCaretPosition() == 0) {
            tagComboBoxes.getFirst().requestFocus();
        }
        else if (event.getCode() == KeyCode.UP &&
                noteContainer.getItems() != null &&
                noteContainer.getSelectionModel().getSelectedIndex() == 0){
            searchField.requestFocus();
        }
        else if(event.getCode() == KeyCode.RIGHT &&
                noteContainer.getItems() != null &&
                noteContainer.getSelectionModel().getSelectedIndex()<
                        noteContainer.getItems().size()) {
            descriptionTextBox.requestFocus();
            selectedNote = noteContainer.getSelectionModel().getSelectedItem();
        }
        else if(noteContainer.isFocused() && event.getCode() == KeyCode.UP
        && noteContainer.getItems().isEmpty()){
            searchField.requestFocus();
        }
        else if(event.getCode() == KeyCode.LEFT &&
            descriptionTextBox.isFocused() &&
                descriptionTextBox.getCaretPosition() == 0){
            if(noteContainer.getItems() != null &&
                    noteContainer.getSelectionModel().getSelectedIndex()<
                    noteContainer.getItems().size()){
                noteContainer.getSelectionModel().select(selectedNote);
                noteContainer.requestFocus();
            }
            else{
                arrowRight.requestFocus();
            }
        }
        else{}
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

            String database = "http://localhost:"+currentPortNumber+"/collections";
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
        String tutorial = """
                # Markdown Basics
                
                All of the notes have markdown. To use the features:
                
                ## Italics
                To italicize text, wrap it in single asterisks (`*`)
                *This is italicized text.*
                
                ## Bold
                To bold text, wrap it in double asterisks (`**`)
                **This is bold text.**
                
                ## Headers
                Use `#` followed by a space to create headers. 
                Add more `#` for smaller headers:
                # Header 1 
                ## Header 2 
                ### Header 3
                
                ## Tags
                Use `#` to create tags in your notes. 
                Example: `#Important` or `#Todo`

                ## Note Links
                Use double square brackets `[[NoteName]]` to refer to another note. 
                Example: `[[MeetingNotes]]` will create a link to the note titled "MeetingNotes".
                
                ---
                """;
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
/*            if (searchField.getText().isEmpty()) {
                collectionColumn.setVisible(false);
            }
            else {
                collectionColumn.setVisible(true);
            }*/
        }
        else {
            allNotes = FXCollections.observableArrayList(getNotesCollection());
            //collectionColumn.setVisible(false);
        }
        isSearching = true;
        String searchQuery = searchField.getText();
        if(searchQuery.isEmpty()) {
            // below code might be obsolete, please check if it is truly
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
        String searchQuery = searchField.getText().toLowerCase().trim();

        // Reset to all notes if the search bar is cleared
        if (searchQuery.isEmpty()) {
            checkIfEmpty();
            allNotes.sort(Comparator.comparingInt(Note::getPosition));
            noteContainer.setItems(allNotes);
            return;
        }

        // Fetch notes from the current collection only
        allNotes = FXCollections.observableArrayList(noteContainer.getItems());

        allNotes.sort(Comparator.comparingInt(Note::getPosition));

        // Start with the currently filtered list
        ObservableList<Note> searchResults = FXCollections.observableArrayList(allNotes);

        // Apply tag filter if tags are selected
        if (!selectedTags.isEmpty()) {
            searchResults = searchResults.filtered(note ->
                    selectedTags.stream().allMatch(tag -> note.getText().contains("#" + tag))
            );
        }

        // Apply search filter to the already filtered list
        if (!searchQuery.isEmpty()) {
            searchResults = searchResults.filtered(note ->
                    note.getTitle().toLowerCase().contains(searchQuery) ||
                            note.getText().toLowerCase().contains(searchQuery)
            );
        }

        // Update the table with filtered results
        noteContainer.setItems(searchResults);

        // Ensure markdown updates after filtering
        if (searchResults.isEmpty()) {
            createWarning("No notes match the search and selected tags.");
            loadContentIntoWebView("");  // Clear the WebView if nothing matches
        } else {
            Note selected = noteContainer.getSelectionModel().getSelectedItem();
            if (selected == null && !searchResults.isEmpty()) {
                selected = searchResults.get(0);  // Select the first note by default
                noteContainer.getSelectionModel().select(0);
            }
            if (selected != null) {
                refreshTagsAndPreview();
            }
        }
    }




    public void handleNoteLinkClick(String noteTitle) {
        // Find and select the note based on its title
        Note linkedNote = findNoteByTitle(noteTitle);
        if (linkedNote != null) {
            // Update the selected note
            selectedNote = linkedNote;

            // Update UI elements
            descriptionTextBox.setText(linkedNote.getText());
            titleLabel.setText(linkedNote.getTitle());
            noteContainer.getSelectionModel().select(linkedNote);

            // Re-parse and refresh the WebView content
            String parsedContent = parseAndReplaceTagsInText(markdownToHtml(linkedNote.getText()));
            loadContentIntoWebView(parsedContent);

            // Refresh tags dynamically
            initializeTags();
        } else {
            createWarning("Note titled \"" + noteTitle + "\" not found.");
        }
    }

    private Note findNoteByTitle(String title) {
        allNotes = FXCollections.observableArrayList(noteContainer.getItems());
            for (Note note : allNotes) {
                if (note.getTitle().equalsIgnoreCase(title)) {
                    return note;
                }
            }
        return null;
    }

    private void refreshHTMLPreview() {
        String styledContent = parseAndReplaceTagsInText(markdownToHtml(selectedNote.getText()));
        htmlPreview.getEngine().loadContent(styledContent);
    }


    /**
     * Refreshes the tags and HTML preview for the selected note.
     * This method performs the following steps:
     * 1. Converts the note's text to HTML using markdown parsing.
     * 2. Replaces and formats tags (#tag) by wrapping them in span elements.
     * 3. If a search query is present, highlights occurrences of the search term within the note text.
     * 4. Updates the WebView with the processed HTML content.
     * 5. Dynamically refreshes the available tags in the UI.
     *
     * If the selected note is null or empty, the WebView is cleared.
     */
    private void refreshTagsAndPreview() {
        if (selectedNote == null || selectedNote.getText().isEmpty()) {
            setMarkDownTutorial();
            return;
        }

        //Convert to HTML
        String htmlContent = markdownToHtml(selectedNote.getText());

        //Replace tags (#tag) before highlighting
        String styledContent = parseAndReplaceTagsInText(htmlContent);

        // Apply highlighting for search query after tag replacement
        if (!searchField.getText().isEmpty()) {
            styledContent = noteService.highlightTextInNotes(selectedNote, searchField.getText());
            styledContent = parseAndReplaceTagsInText(styledContent);  // Ensure tags persist
        }

        // Update WebView
        refreshWebView(styledContent);

        // Refresh tags
        initializeTags();
    }

    // Directly updates the WebView content
    private void refreshWebView(String styledContent) {
        loadContentIntoWebView(styledContent);
    }


    /**
     * Parses and replaces specific elements within the provided HTML content.
     * This method performs three primary operations:
     * 1. Converts markdown-style headers (# Header) into proper HTML header tags.
     * 2. Identifies and transforms inline tags (#tag) into clickable HTML span elements for styling and interaction.
     * 3. Converts note links in the format [[Note Title]] into HTML anchor tags for easy navigation.
     *
     * @param content The HTML content to be parsed and modified. This is typically generated from markdown.
     * @return A String containing the modified HTML content with headers, tags, and links appropriately replaced.
     */
    public String parseAndReplaceTagsInText(String content) {
        if (content == null || content.isEmpty()) return "";

        // Add inline CSS and JavaScript
        StringBuilder cssStyles = new StringBuilder();
        cssStyles.append("""
<style>
    .tag {
        display: inline-block;
        background-color: #d0d0d0;
        color: #000000;
        border: 1px solid #000000;
        border-radius: 8px;
        padding: 2px 6px;
        margin: 2px;
        font-size: 12px;
        font-family: Arial, sans-serif;
        cursor: pointer;
    }
    .tag:hover {
        background-color: #a0a0a0;
        color: #ffffff;
    }
    .note-link.valid-link {
        color: #404040;
        text-decoration: underline;
        cursor: pointer;
    }
    .note-link.valid-link:hover {
        color: #303030;
    }
    .note-link.invalid-link {
        color: red;
        text-decoration: underline dashed;
        cursor: not-allowed;
        position: relative;
    }
    .tooltip {
        display: none;
        position: absolute;
        top: 20px;
        left: 0;
        background-color: #ffdddd;
        color: #000000;
        padding: 4px 8px;
        border: 1px solid red;
        border-radius: 4px;
        font-size: 12px;
        white-space: nowrap;
        z-index: 1000;
    }
    .note-link.invalid-link:hover .tooltip {
        display: block;
    }
</style>
<script>
    document.addEventListener('DOMContentLoaded', function () {
        const tooltips = document.querySelectorAll('.tooltip');
        tooltips.forEach(tooltip => {
            let hideTimeout;

            tooltip.parentElement.addEventListener('mouseover', () => {
                clearTimeout(hideTimeout);
                tooltip.style.display = 'block';
            });

            tooltip.parentElement.addEventListener('mouseout', () => {
                hideTimeout = setTimeout(() => {
                    tooltip.style.display = 'none';
                }, 2000); // 2 seconds delay
            });
        });
    });

    function replaceReference(oldReference, newReference, event) {
        event.stopPropagation(); // Prevent propagation to parent elements
        console.log("Attempting to replace:", oldReference, "with:", newReference);
        if (window.thisApplicationBridge) {
            try {
                window.thisApplicationBridge.onReferenceReplace(oldReference, newReference);
            } catch (e) {
                console.error("Failed to replace reference:", e);
            }
        } else {
            console.error("Java bridge (thisApplicationBridge) is not set.");
        }
    }
</script>
""");

        // Handle Markdown Headers <p> tags
        content = content.replaceAll("(?m)<p>\\s*#\\s(.+?)</p>", "<h1>$1</h1>");
        content = content.replaceAll("(?m)<p>\\s*##\\s(.+?)</p>", "<h2>$1</h2>");
        content = content.replaceAll("(?m)<p>\\s*###\\s(.+?)</p>", "<h3>$1</h3>");

        // Handle inline tags (#tag)
        Pattern tagPattern = Pattern.compile("(?<!\\w)(#\\w+)");
        Matcher tagMatcher = tagPattern.matcher(content);
        StringBuffer tagBuffer = new StringBuffer();

        while (tagMatcher.find()) {
            String tag = tagMatcher.group(1); // Full match with #
            String cleanTag = tag.substring(1); // Remove # for display
            String replacement = "<span class='tag' data-tag='" + tag + "' onclick='onTagClicked(\"" + tag + "\")'>"
                    + cleanTag + "</span>"; // Render without #
            tagMatcher.appendReplacement(tagBuffer, replacement);
        }
        tagMatcher.appendTail(tagBuffer);

        // Handle [[other note]] links
        Pattern linkPattern = Pattern.compile("\\[\\[(.*?)\\]\\]");
        Matcher linkMatcher = linkPattern.matcher(tagBuffer.toString());
        StringBuffer linkBuffer = new StringBuffer();

        while (linkMatcher.find()) {
            String noteTitle = linkMatcher.group(1);
            Note linkedNote = findNoteByTitle(noteTitle);

            // Apply different styling for existing vs. non-existing notes
            String linkReplacement;
            if (linkedNote != null) {
                // Existing note: style as a valid link
                linkReplacement = "<a href='#' class='note-link valid-link' data-note-title='" + noteTitle + "'>"
                        + noteTitle + "</a>";
            } else {
                // Non-existing note: style as an invalid link with a tooltip suggesting a close match
                String closestMatch = findClosestMatchingNoteTitle(noteTitle);
                String tooltipText = (closestMatch != null)
                        ? "Note not found. Did you mean \"" + closestMatch + "\"?"
                        : "Note not found.";
                String replaceButton = (closestMatch != null)
                        ? "<button onclick='replaceReference(\"" + noteTitle + "\", \"" + closestMatch + "\", event)'>Replace</button>"
                        : "";
                linkReplacement = """
                <a href='#' class='note-link invalid-link' data-note-title='%s'>
                    %s
                    <span class='tooltip'>
                        %s %s
                    </span>
                </a>
            """.formatted(noteTitle, noteTitle, tooltipText, replaceButton);
            }
            linkMatcher.appendReplacement(linkBuffer, linkReplacement);
        }
        linkMatcher.appendTail(linkBuffer);

        // Combine the CSS and content
        return cssStyles.toString() + linkBuffer.toString();
    }



    public void replaceNoteReference(String oldReference, String newReference) {
        if (selectedNote == null) {
            createWarning("No note selected to update.");
            return;
        }

        // Get the current text of the selected note
        String currentText = selectedNote.getText();

        // Replace the old reference with the new one
        String updatedText = currentText.replace("[[" + oldReference + "]]", "[[" + newReference + "]]");

        if (!currentText.equals(updatedText)) {
            // Update the note's text
            selectedNote.setText(updatedText);
            descriptionTextBox.setText(updatedText); // Update the UI description box

            // Save changes to the database
            saveNoteToDatabase();

            // Refresh the UI to reflect changes
            refreshTagsAndPreview();

            createWarning("Reference replaced successfully.");
        } else {
            createWarning("No matching reference found to replace.");
        }
    }




    private String findClosestMatchingNoteTitle(String noteTitle) {
        String closestMatch = null;
        int minDistance = Integer.MAX_VALUE;

        allNotes = FXCollections.observableArrayList(noteContainer.getItems());


            for (Note note : allNotes) {
                int distance = calculateLevenshteinDistance(noteTitle.toLowerCase(), note.getTitle().toLowerCase());
                if (distance < minDistance) {
                    minDistance = distance;
                    closestMatch = note.getTitle();
                }
            }

        // Define a threshold to only suggest reasonably close matches
        return (minDistance <= 6) ? closestMatch : null;
    }


    private int calculateLevenshteinDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];

        for (int i = 0; i <= s1.length(); i++) {
            for (int j = 0; j <= s2.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
                }
            }
        }
        return dp[s1.length()][s2.length()];
    }




    /**
     *
     * This method constructs an HTML structure with embedded CSS and JavaScript to display
     * note content inside the WebView. It styles tags, highlights search queries dynamically,
     * and enables click interactions with tags and note links. Additionally, JavaFX is bridged
     * with JavaScript to facilitate communication between the WebView and the JavaFX application.
     *
     * Key Features:
     *  - Tags (#tag) are styled as clickable HTML span elements.
     *  - Matching tags are highlighted in yellow during searches.
     *  - Click handlers trigger Java methods via JavaScript for tag and note-link interactions.
     *  - JavaScript dynamically attaches and detaches event listeners to avoid duplication.
     *
     * @param styledContent The HTML content to be injected into the WebView, typically
     *                      generated from Markdown or other text processing.
     */

    private void loadContentIntoWebView(String styledContent) {
        htmlPreview.getEngine().loadContent("");
        String fullHtml = """
<html>
<head>
<style>
    .tag {
        display: inline-block;
        background-color: #d0d0d0;
        color: #000000;
        border: 1px solid #000000;
        border-radius: 8px;
        padding: 2px 6px;
        margin: 2px;
        font-size: 12px;
        font-family: Arial, sans-serif;
        cursor: pointer;
    }
    .tag:hover {
        background-color: #a0a0a0;
        color: #ffffff;
    }
    .highlight {
        background-color: yellow !important;
        color: #000000;
    }
    a.note-link {
        color: #404040;
        text-decoration: underline;
        cursor: pointer;
    }
    a.note-link:hover {
        color: #303030;
    }
</style>
</head>
<body>
%s
<script>
    // Track registered tags and links to prevent duplicate binding
    let registeredTags = new Set();
    let registeredLinks = new Set();

    function rebindTagClickHandlers() {
        document.querySelectorAll('.tag').forEach(function(tagElement) {
            let tag = tagElement.getAttribute('data-tag') || tagElement.textContent.trim();
            
            if (!registeredTags.has(tag)) {
                tagElement.addEventListener('click', function(event) {
                    event.stopPropagation();
                    if (window.thisApplicationBridge) {
                        try {
                            window.thisApplicationBridge.onTagClicked(tag);
                        } catch (e) {
                            console.error("Tag click failed:", e);
                        }
                    }
                });
                registeredTags.add(tag);
            }
        });

        // Rebind note link click handlers
        document.querySelectorAll('.note-link').forEach(function(linkElement) {
            let noteTitle = linkElement.getAttribute('data-note-title');
            
            if (!registeredLinks.has(noteTitle)) {
                linkElement.addEventListener('click', function(event) {
                    event.preventDefault();
                    if (window.thisApplicationBridge) {
                        try {
                            window.thisApplicationBridge.onNoteLinkClicked(noteTitle);
                        } catch (e) {
                            console.error("Note link click failed:", e);
                        }
                    }
                });
                registeredLinks.add(noteTitle);
            }
        });
    }

    function highlightTags(query) {
        if (!query) return;
        document.querySelectorAll('.tag').forEach(function(element) {
            let originalText = element.textContent || "";
            if (!element.innerHTML.includes('highlight')) {
                element.innerHTML = originalText.replace(
                    new RegExp(query, 'gi'),
                    match => '<span class="highlight">' + match + '</span>'
                );
            }
        });
        rebindTagClickHandlers();
    }

    document.addEventListener('DOMContentLoaded', rebindTagClickHandlers);
</script>
</body>
</html>
""".formatted(styledContent);

        htmlPreview.getEngine().loadContent(fullHtml, "text/html");

        htmlPreview.getEngine().getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) htmlPreview.getEngine().executeScript("window");
                window.setMember("thisApplicationBridge", new WebBridgeImpl(this));

                if (searchField != null && !searchField.getText().isEmpty()) {
                    String script = """
            try {
                highlightTags('%s');
                rebindTagClickHandlers();
            } catch (e) {
                console.error("Highlight function error:", e);
            }
            """.formatted(searchField.getText().replace("'", "\\'"));
                    htmlPreview.getEngine().executeScript(script);
                }
            }
        });
    }


    /**
     * Initializes and populates the tag ComboBoxes by extracting unique tags from all notes.
     *
     * This method retrieves all notes from the database, extracts tags from their content,
     * and populates the ComboBoxes used for tag-based filtering. The method ensures that
     * duplicate tags are avoided by using a LinkedHashSet, which maintains insertion order.
     *
     * - Fetches notes from the database.
     * - Extracts unique tags from the content of each note.
     * - Populates three ComboBoxes (tagComboBox1, tagComboBox2, tagComboBox3) with the tags.
     * - Dynamically updates the tags without duplication.
     *
     * This method is called during the initialization phase to ensure that the user can
     * filter notes by available tags.
     */
    private void initializeTags() {
        // Fetch all notes from the database
        List<Note> allNotes = new ArrayList<>();

        allNotes = FXCollections.observableArrayList(noteContainer.getItems());

        // Extract tags from all notes
        Set<String> globalTags = new LinkedHashSet<>();
        for (Note note : allNotes) {
            globalTags.addAll(extractTags(note.getText()));
        }

        // Extract tags specific to the current collection
        Set<String> collectionTags = new LinkedHashSet<>();
        for (Note note : currentCollection.getNotes()) {
            collectionTags.addAll(extractTags(note.getText()));
        }

        // Combine tags: Current collection tags appear first, followed by global tags
        LinkedHashSet<String> combinedTags = new LinkedHashSet<>(collectionTags);
        combinedTags.addAll(globalTags);

        // Update the tag list
        allTags.setAll(combinedTags);

        // Refresh the tag ComboBoxes
        for (ComboBox<String> comboBox : tagComboBoxes) {
            comboBox.setItems(FXCollections.observableArrayList(allTags));
        }
    }




    private void preserveComboBoxState() {
        for (ComboBox<String> comboBox : tagComboBoxes) {
            String selectedValue = comboBox.getValue();
            if (selectedValue != null) {
                selectedTags.add(selectedValue);
            }
        }
    }
    /**
     * Adds a new ComboBox for selecting tags.
     */
    void addTagComboBox() {
        ComboBox<String> tagComboBox = new ComboBox<>(allTags);
//        tagComboBox.setPromptText(bundle.getString("combo.tag.prompt"));  // Localized prompt text
        tagComboBox.setOnAction(event -> handleTagSelection(tagComboBox));

        tagContainer.getChildren().add(tagComboBox);
        tagComboBoxes.add(tagComboBox);
    }

    /**
     * Handles tag selection and filters the dropdown options for subsequent ComboBoxes.
     */
    /**
     * Handles tag selection and filters the dropdown options for subsequent ComboBoxes.
     */
    void handleTagSelection(ComboBox<String> selectedComboBox) {
        String selectedTag = selectedComboBox.getValue();
        if (selectedTag == null) return;

        selectedTags.clear();
        // Add the tag to the selected list
        selectedTags.add(selectedTag);
        preserveComboBoxState();  // Store current selections

        // Filter notes from the current collection
        ObservableList<Note> notesFromCurrentCollection = FXCollections.observableArrayList(noteContainer.getItems());

        ObservableList<Note> filteredNotes = notesFromCurrentCollection.filtered(note ->
                selectedTags.stream().allMatch(tag -> note.getText().contains("#" + tag))
        );

        // Extract tags from filtered notes
        Set<String> remainingTags = filteredNotes.stream()
                .flatMap(note -> extractTags(note.getText()).stream())
                .collect(Collectors.toSet());

        // Remove already selected tags
        remainingTags.removeAll(selectedTags);

        // Add another ComboBox if more tags are available
        if (!remainingTags.isEmpty() && selectedComboBox == tagComboBoxes.get(tagComboBoxes.size() - 1)) {
            addTagComboBox();
        }

        resetUnselectedComboBoxes(remainingTags);  // Reset with unselected tags
        applyFilteredNotes(filteredNotes);
    }


    void applyFilteredNotes(ObservableList<Note> filteredNotes) {
        noteContainer.setItems(filteredNotes);
        noteContainer.refresh();

        if (filteredNotes.isEmpty()) {
            showNonBlockingWarning("No notes match the selected tags.");
        }
    }


    void resetUnselectedComboBoxes(Set<String> remainingTags) {
        for (ComboBox<String> comboBox : tagComboBoxes) {
            if (comboBox.getValue() == null) {
                // Filter out already selected tags from the dropdown
                ObservableList<String> filteredTags = FXCollections.observableArrayList(remainingTags);
                comboBox.setItems(filteredTags);
            }
        }
    }




    /**
     * Extracts unique tags from the provided text by identifying words prefixed with '#'.
     *
     * This method scans the input text for hashtags (e.g., #example) and collects them
     * without the '#' symbol. It uses regular expressions to ensure that the tags are valid
     * and not part of a URL or other context. The extracted tags are returned as a set,
     * ensuring uniqueness.
     *
     * - Uses a regular expression to match hashtags.
     * - Captures the tag name by excluding the '#' character.
     * - Avoids extracting tags that are part of other words (e.g., 'word#tag' is ignored).
     * - Returns an empty set if the input text is null or empty.
     *
     * @param text The input text from which tags need to be extracted. Can be null or empty.
     * @return A set of unique tags extracted from the text. Returns an empty set if no tags are found.
     */
    private Set<String> extractTags(String text) {
        Set<String> tags = new HashSet<>();
        if (text == null || text.isEmpty()) return tags;

        Pattern pattern = Pattern.compile("(?<!\\w)#(\\w+)");
        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {
            tags.add(matcher.group(1));  // Extract tag without #
        }
        return tags;
    }


    // Non-blocking warning to prevent reset
    private void showNonBlockingWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("No Matching Notes");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }


    @FXML
    private void clearAllTags() {
        if (selectedTags.isEmpty()) {
            showNonBlockingWarning("No tags to clear.");
            return;
        }

        // Clear the selected tags and reset the UI
        selectedTags.clear();
        tagContainer.getChildren().clear();
        tagComboBoxes.clear();
        addTagComboBox();

        // Apply search query without resetting the search field
        ObservableList<Note> filteredNotes = allNotes.filtered(note ->
                note.getTitle().toLowerCase().contains(searchField.getText().toLowerCase()) ||
                        note.getText().toLowerCase().contains(searchField.getText().toLowerCase())
        );

        // Update the notes in the TableView while maintaining search results
        noteContainer.setItems(filteredNotes);
        noteContainer.refresh();
    }


    /** Markdown to HTML to String
     * Function that takes a String as input (note text) and converts this to HTML,
     * to be able to preview it in JavaFX, as it doesn't support direct Common Markdown
     * @param markdown String input by user, formatted as Common markdown
     * @return returns the HTML markdown
     */
    public String markdownToHtml(String markdown) {
        if (markdown == null) {
            return "proba";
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
                updatedMarkdown.append("[\"").append(name).append("\"](http://localhost:"+currentPortNumber+"/files/")
                        .append(id).append("/download)");

                // Generate an <img> tag for image files
                if (file.getType().startsWith("image/")) {
                    updatedMarkdown.append("<br><img src=\"http://localhost:"+currentPortNumber+"/files/")
                            .append(id).append("/preview\" alt=\"").append(name).append("\" style=\"max-width: 100%;\" />");
                }
            } else {
                // Handle missing file (optional)
                updatedMarkdown.append("[\"").append(name).append("\"](http://localhost:"+currentPortNumber+"/files/").append(id).append("/download)");
            }

            lastMatchEnd = matcher.end(); // Update the end position of the last match
        }

        // Append the remaining part of the text after the last match
        updatedMarkdown.append(markdown.substring(lastMatchEnd));

        // Parse the markdown and render as HTML
        Parser parser = Parser.builder().build();
        Node document = parser.parse(updatedMarkdown.toString());
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        String htmlContent = renderer.render(document);

        if(!(selectedNote == null)) {
            // Save the HTML content to a file
            saveHtmlToFile(htmlContent, selectedNote.getId());
        }
        return htmlContent;
    }

    public void saveHtmlToFile(String htmlContent, Long noteId) {
        try {
            // Define the file path based on the note ID
            File file = new File("notes/" + noteId + ".html");

            // Ensure the directory exists
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }

            // Write the HTML content to the file
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(htmlContent);
            }


            // Add the file to the list of generated files if not already present
            if (!generatedHtmlFiles.contains(file)) {
                generatedHtmlFiles.add(file);
                System.out.println("HTML file saved: " + file.getAbsolutePath());
            }

        } catch (IOException e) {
            System.err.println("Failed to save HTML file: " + e.getMessage());
        }
    }
    private final List<File> generatedHtmlFiles = new ArrayList<>();



    /**
     * Fetches file metadata by ID from a remote service.
     * @param id the unique ID of the file to fetch
     * @return the EmbeddedFile object for the given ID, or null if an error occurs
     */
    private EmbeddedFile getFileById(Long id) {
        try {
            String url = "http://localhost:"+currentPortNumber+"/files/" + id;
            return restTemplate.getForObject(url, EmbeddedFile.class); // Fetch metadata
        } catch (Exception e) {
            System.err.println("Failed to fetch file with ID: " + id);
            return null;
        }
    }

    /**
     * Fetches note from DB by Id
     * @param id the unique ID of the note
     * @return the Note fetched
     */
    private Note getNoteById(Long id) {
        try {
            String url = "http://localhost:"+currentPortNumber+"/notes/" + id;
            return restTemplate.getForObject(url, Note.class);
        } catch (Exception e) {
            System.err.println("Failed to fetch note with ID: " + id);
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

    /**
     * Configures the notes column in a TableView to allow in-place editing.
     * Updates the database and UI in real time as users edit note titles.
     */
    private void setupEditableNotesColumn() {
        noteContainer.setEditable(true);

        notesColumn.setCellFactory(column -> new TableCell<>() {
            private final TextField textField = new TextField();

            {
                textField.textProperty().addListener((observable, oldValue, newValue) -> {
                    if (isEditing() && getItem() != null) {
                        newValue = generateNewTitle(newValue);
                        Note note = getTableView().getItems().get(getIndex());
                        String oldTitle = note.getTitle();
                        note.setTitle(newValue);
                        updateNoteInDatabase(note);

                        if (selectedNote != null && selectedNote.getId() == note.getId()) {
                            titleLabel.setText(newValue);
                        }

                        // Update references across all notes
                        updateNoteReferences(oldTitle, newValue);
                    }
                });

                textField.setOnAction(event -> commitEdit(textField.getText()));

                textField.focusedProperty().addListener((observable, oldValue, newValue) -> {
                    if (!newValue) {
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
                UndoItem undoAction = new undoRenameNote(selectedNote.getTitle(), selectedNote.getId()).getUndo();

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
                newValue = generateNewTitle(newValue);
                super.commitEdit(newValue);
                //I sometimes got an index out of bounds exception while testing, so I added this if statement
                if (getIndex() >= 0 && getIndex() < getNotesCollection().length) {
                    // Update the note title and save to the database
                    Note note = getTableView().getItems().get(getIndex());
                    //note.setTitle(newValue);
                    //updateNoteInDatabase(note);

                    // Update the titleLabel if the edited note is selected
                    if (selectedNote != null && selectedNote.getId() == note.getId()) {
                        titleLabel.setText(newValue);
                    }
                    refreshNotes();
                }

                getTableView().refresh();
            }
        });

        notesColumn.setOnEditCommit(event -> {
            Note note = event.getRowValue();
            note.setTitle(generateNewTitle(event.getNewValue())); // Update the note's title
            updateNoteInDatabase(note); // Save the updated note to the database


            // Update titleLabel if the current note is selected
            if (selectedNote != null && selectedNote.getId() == note.getId()) {
                titleLabel.setText(note.getTitle());
            }
        });


        notesColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTitle()));

    }

    /**
     * Updates the specified note in the database.
     * Sends a POST request to the server with the updated note data.
     * @param oldTitle change from oldTitle
     * @param newTitle change to newTitle
     */
    void updateNoteReferences(String oldTitle, String newTitle) {
        if (currentCollection == null) {
            return; // No current collection, so nothing to update
        }
        allNotes = FXCollections.observableArrayList(noteContainer.getItems());

        for (Note note : allNotes) {
            // Replace the old title reference with the new title reference in the note's text
            String updatedText = note.getText().replaceAll(
                    "\\[\\[" + Pattern.quote(oldTitle) + "\\]\\]",
                    "[[" + newTitle + "]]"
            );

            // If the text was updated, save the note to the database
            if (!updatedText.equals(note.getText())) {
                note.setText(updatedText);
                updateNoteInDatabase(note);
            }
        }
    }


    public void updateNoteInDatabase(Note note) {
        String dataBase = "http://localhost:"+currentPortNumber+"/notes";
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
                String url = "http://localhost:"+currentPortNumber+"/files/" + selectedNote.getId();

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
                    UndoItem undoAction = new undoAddFile(uploadedFile, selectedNote.getId()).getUndo();
                    undoList.add(undoAction);
                } else {
                    createWarning("Failed to upload file: Response was not OK.");
                }
            } catch (Exception e) {
                createWarning("Failed to upload file: " + e.getMessage());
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
            Button renameButton = new Button("🖍");
            renameButton.setOnAction(event -> renameFile(file));

            // Delete button
            Button deleteButton = new Button("🗑");
//            deleteButton.setStyle("-fx-border-color: red; -fx-border-width: 2px; -fx-text-fill: red;");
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
     * @param file The EmbeddedFile to be deleted.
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
                String url = "http://localhost:"+currentPortNumber+"/files/" + file.getId();

                // Send DELETE request
                ResponseEntity<Void> response = restTemplate.exchange(url, HttpMethod.DELETE, null, Void.class);

                if (response.getStatusCode() == HttpStatus.OK) {
                    // Remove the file locally from the note
                    selectedNote.getEmbeddedFiles().remove(file);

                    // Update the description text box to remove the file reference
                    removeEntryFromDescriptionTextBox(file.getId());

                    // Refresh the embedded files list in the UI
                    refreshEmbeddedFiles();
                    UndoItem undoAction = new undoDelFile(file, selectedNote.getId()).getUndo();
                    undoList.add(undoAction);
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
     * @param file The EmbeddedFile to be renamed.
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
                String url = "http://localhost:"+currentPortNumber+"/files/" + file.getId() + "/rename";

                // Prepare request payload
                HttpEntity<String> request = new HttpEntity<>(newFileName);

                // Send PUT request to rename the file
                ResponseEntity<EmbeddedFile> response = restTemplate.exchange(url, HttpMethod.PUT, request, EmbeddedFile.class);

                if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                    String oldName = file.getName();
                    file.setName(newFileName); // Update the local file object

                    // Call the updated renameEntryInDescriptionTextBox
                    renameEntryInDescriptionTextBox(file.getId(), newFileName);

                    // Refresh the embedded files list in the UI
                    refreshEmbeddedFiles();
                    UndoItem undoAction = new undoRenameFile(file, oldName, selectedNote.getId()).getUndo();
                    undoList.add(undoAction);
                }

            } catch (Exception e) {
                createWarning("Failed to rename file: " + e.getMessage());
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

    /**
     * Updates the note list asynchronously on the JavaFX Application Thread.
     * This method prevents overwriting filtered views when a search or tag filter is active.
     * It selectively refreshes notes while maintaining the current selection and caret position
     * to avoid disrupting the user's workflow.
     *
     * @param notes The updated list of notes to be processed and displayed in the TableView.
     *
     * @see Platform#runLater(Runnable)
     * @see #refreshCollections()
     * @see #refreshNotes()
     */
    public void setNotes(ObservableList<Note> notes) {
        Platform.runLater(() -> {
            try {
                if (isEditingTitle || isRenamingFile || isCriticalOperationInProgress) {
                    System.out.println("You are editing or renaming a file, no changes synced.");
                    return;
                }
                // Avoid overwriting the filtered view if filtering is active
                if (isSearching || !selectedTags.isEmpty() || !searchField.getText().isEmpty()) {
                    System.out.println("Skipping refresh during active filtering.");
                    return;
                }
                int selected = -1;
                int caret = 0;
                if(!noteContainer.getItems().isEmpty()) {
                    selected = noteContainer.getSelectionModel().getSelectedIndex();
                    caret = descriptionTextBox.getCaretPosition();
                }

                refreshCollections();
                refreshNotes();  // Updates allNotes, but avoids overwriting noteContainer directly

                // Restore selection and caret position
                if(selected >= 0) {
                    noteContainer.getSelectionModel().select(selected);
                    descriptionTextBox.positionCaret(caret);
                }
                else{
                    titleLabel.setText("Select a note");
                }

            } catch (Exception e) {
                logger.error("Error during note refresh: {}", e.getMessage());
            }
        });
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


        lightMode.setOnAction(e -> changeColor("light"));
        darkMode.setOnAction(e -> changeColor("dark"));
        blueMode.setOnAction(e -> changeColor("blue"));
        greenMode.setOnAction(e -> changeColor("green"));
        redMode.setOnAction(e -> changeColor("red"));
    }


    /**
     * This is the method for changing color on the whole scene
     * you have to specify the color assocatied with one of the Modes
     * @param s - the color to which the scene will switch
     */
    public void changeColor(String s){
        if(s.equals("light"))
        {
            CURRENT_MODE = LIGHT_MODE;

            noteContainer.getScene().getStylesheets().clear();
            noteContainer.getScene().getStylesheets().add(CURRENT_MODE);

            cssForMarkdown = "background-color: #ffffff;" +
                    "color: #000000";

        }
        if(s.equals("dark"))
        {
            CURRENT_MODE = DARK_MODE;

            noteContainer.getScene().getStylesheets().clear();
            noteContainer.getScene().getStylesheets().add(CURRENT_MODE);

            cssForMarkdown = "background-color: #2b2b2b;" +
                    "color: #e8e6e3";
        }
        if(s.equals("blue"))
        {
            CURRENT_MODE = BLUE_MODE;
            noteContainer.getScene().getStylesheets().clear();
            noteContainer.getScene().getStylesheets().add(CURRENT_MODE);

            cssForMarkdown = "background-color: #3b87e3;" +
                    "color: #151313";
        }
        if(s.equals("green"))
        {
            CURRENT_MODE = GREEN_DARK_MODE;
            noteContainer.getScene().getStylesheets().clear();
            noteContainer.getScene().getStylesheets().add(CURRENT_MODE);

            cssForMarkdown = "background-color: #151414;" +
                    "color: #51ff43";
        }
        if(s.equals("red"))
        {
            CURRENT_MODE = RED_MODE;
            noteContainer.getScene().getStylesheets().clear();
            noteContainer.getScene().getStylesheets().add(CURRENT_MODE);

            cssForMarkdown = "background-color: #ef0606;" +
                    "color: #c19c00";
        }
        saveColorToFile(CURRENT_MODE);
        System.out.println(CURRENT_MODE);
    }


    /**
     * Method for saving the latest chosen color to the file,
     * it can be then read and used at the initialization
     * @param s
     */
    public void saveColorToFile(String s){
        try {
            PrintWriter writer = new PrintWriter("client/color.txt");
            writer.println(s);
            writer.close();
        } catch (FileNotFoundException e) {
            System.out.println("Error occurred");
        }
    }

    /**
     * Method for getting the latest choosen color to the txt file,
     * part of the user preferences.
     */
    public void readSavedColor(){
        try {
            BufferedReader reader = new BufferedReader(new FileReader("client/color.txt"));
            String line = reader.readLine();
            if(line != null)
                if(line.equals(LIGHT_MODE) || line.equals(DARK_MODE) || line.equals(BLUE_MODE) || line.equals(GREEN_DARK_MODE)
                        || line.equals(RED_MODE)){
                    CURRENT_MODE = line;
                }
            else {
                CURRENT_MODE = LIGHT_MODE;
            }
        } catch (IOException e) {
            System.out.println("Error occurred");
        }
    }

    @FXML
    public void escapeButtonSearch(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            searchField.requestFocus();
        }
    }

    /**
     * This method activates the collection button when the scene is closed. It is called
     * in the collection Scene controller
     */
    public void setAvailable() {
        collectionSettingsButton.setDisable(false);
    }
}
