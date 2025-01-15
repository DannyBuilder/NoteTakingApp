package client;

import commons.Collection;
import commons.Note;
import commons.ServerItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.client.RestTemplate;

import java.security.Key;
import java.util.ResourceBundle;


import java.util.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import static client.Main.INJECTOR;
@Controller
public class collectionSceneController{

    @FXML
    private Button addButton;

    @FXML
    private TableColumn<Collection, String> collectionColumn;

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
    private AnchorPane rootPane;

    @FXML
    private Text saveStatusText;

    ArrayList<ServerItem> serverItems = new ArrayList<>();

    private Collection selectedCollection;

    private NoteController noteController;

    private Boolean hasUnsavedChanges = false;

    private ResourceBundle bundle;
    private Locale currentLocale;
    private Boolean isChosenServerOnline = true;

    private String portOfServerInCheck = "8080";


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

    /**
     * This is a manual injector for NoteController. It manually injects the other controller
     * @param noteController a noteController that is being used in the other scene
     */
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
    public void initialize() {// automatically invoked when FXML is loaded

        serverItems = ServerItem.readServerItems();

        System.out.println(serverItems.getFirst().getName());
        noteController = INJECTOR.getInstance(NoteController.class);
        System.out.println(serverItems.getLast().getName());

        optionsVbox.setVisible(false);
        selectMessageText.setVisible(true);


        rootPane.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            keyBoardShortcuts(event);
            /*if (collectionNameBox.isFocused() && event.getCode() == KeyCode.ENTER) {
                serverMenuDropdown.requestFocus();
            } else if (collectionNameBox.isFocused() && event.getCode() != KeyCode.ENTER){
                // do nothing
            } else {
                keyBoardShortcuts(event);
            }*/
        });

        collectionTableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                selectedCollection = newValue;
                showSelectedCollectionData();
            }
        });
        collectionNameBox.textProperty().addListener((observable, oldValue, newValue) -> {
           if (newValue.length() > 21) {
               collectionNameBox.setText(oldValue);
               String errorMessage = bundle.getString("error_collection_name_max_length");
               noteController.createWarning(errorMessage);
           }
            updateSaveStatus();
        });
        updateServersMenu();
    }

    /**
     * This method handles the keyboard shortcuts in the collections scene
     * such as deleting with DELETE button, and moving freely with the arrows
     * @param event A key press on the scene
     */
    private void keyBoardShortcuts(KeyEvent event) {

        if(event.getCode() == KeyCode.RIGHT && !selectMessageText.isVisible() && !addButton.isFocused()){
            collectionNameBox.requestFocus();
        }
        else if(event.getCode() == KeyCode.DOWN && saveButton.isFocused()){
            saveButton.requestFocus();
        }
        else if(event.getCode() == KeyCode.DOWN && serverMenuDropdown.isFocused()){
            saveButton.requestFocus();
            event.consume();
        }
        else if (event.getCode() == KeyCode.UP && serverMenuDropdown.isFocused()){
            collectionNameBox.requestFocus();
        }
        else if (event.getCode() == KeyCode.DELETE &&
                !collectionTableView.getItems().isEmpty() &&
                collectionTableView.getSelectionModel().getSelectedIndex() != -1){
            clickDeleteCollectionButton();
        }
        else if(event.getCode() == KeyCode.DOWN &&
                collectionTableView.getSelectionModel().getSelectedIndex() ==
                        collectionTableView.getItems().size() - 1 &&
                collectionTableView.isFocused()) {
            addButton.requestFocus();
        }
        else if(collectionNameBox.isFocused() && event.getCode() == KeyCode.DOWN){
            serverMenuDropdown.requestFocus();
        } else if(event.getCode() == KeyCode.PLUS || event.getCode() == KeyCode.EQUALS){ // add a collection
            clickCreateCollectionButton();
        }
        else{
            keyBoardShortcutsBugs(event);
        }
    }

    /**
     * This method handles some bugs when moving with the arrows. It also makes it so that the
     * arrows skip the delete button so no bugs occur
     * @param event KeyEvent a keypress on the rootPane
     */
    private void keyBoardShortcutsBugs(KeyEvent event) {
        if(saveButton.isFocused() && event.getCode() == KeyCode.LEFT){
            delButton.requestFocus();
            event.consume();
        }
        else if(event.getCode() == KeyCode.UP && serverMenuDropdown.isFocused()){
            collectionNameBox.requestFocus();
        }
        else if ((serverMenuDropdown.isFocused())){

        }
        else if (event.getCode() == KeyCode.RIGHT && addButton.isFocused()){
            delButton.requestFocus();
            event.consume();
        }
        else if(event.getCode() == KeyCode.LEFT && collectionNameBox.isFocused()){
            collectionTableView.requestFocus();
        }
        else{}
    }

    /**
     * Function that checks whether a collection name has already been taken, and if it is; returns true.
     * If it is not taken; false
     * @param name The name of the collection which should be compared with
     * @return returns true/false
     */
    private boolean checkForExistingCollectionName(String name){
        Collection[] allCollections = noteController.getAllCollections();
        for (Collection collection : allCollections) {
            if (collection.getName().equals(name.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Saves the new options to the database, in order to change Collection names.
     */
    @FXML
    public void saveNewOptions() {
        // save collection name / id, check for duplicate name

        if(isChosenServerOnline) {
            if (hasUnsavedChanges) {
                String newName = collectionNameBox.getText().trim();
                selectedCollection.setName(newName);

                // check if there is no collection selected (for some reason)
                if (selectedCollection == null) {
                    printErrorTrace(new IllegalArgumentException("Current collection is null"));
                }

                // check if said collection name is empty or already taken
                if (newName.isEmpty()) {
                    String errorMessage = bundle.getString("error_collection_name_empty");
                    noteController.createWarning(errorMessage);
                    return;
                } else if (checkForExistingCollectionName(newName)) {
                    String errorMessage = bundle.getString("error_collection_already_exists");
                    noteController.createWarning(errorMessage);
                    return;
                }

                try {
                    String database = "http://localhost:" + noteController.currentPortNumber+"/collections";
                    noteController.restTemplate.postForObject(database, selectedCollection, Void.class);
                } catch (Exception e) {
                    printErrorTrace(e);
                }

                // update and get the number of collections, select the current collection after updating
                int numberOfCollections = updateCollectionsList();
                collectionTableView.getSelectionModel().select(numberOfCollections);
                updateSaveStatus();
            }
            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.close();
            noteController.setAvailable();

            noteController.currentPortNumber = portOfServerInCheck;
        }
        else{
            String errorMessage = bundle.getString("error_server_offline");
            noteController.createWarning(errorMessage);
        }
    }

    /**
     * Function which is called to show the data (right side)
     * correctly based on the selected Collection from the column.
     */
    public void showSelectedCollectionData() {
        System.out.println("\033[35mShow Selected collection data \033[0m");
        if (selectedCollection != null && !selectedCollection.getName().equals("default")) {
            optionsVbox.setVisible(true);
            selectMessageText.setVisible(false);

            collectionNameBox.setText(selectedCollection.getName());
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
            if (!collectionNameBox.getText().equals(selectedCollection.getName())) {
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
        String name = noteController.generateNewName("Untitled Collection");

        if(name.trim().equals(noteController.defaultCollectionName)) {
            String errorMessage = bundle.getString("error_collection_name_all");
            noteController.createWarning(errorMessage);
        }
        else{
            Collection[] allCollections = noteController.getAllCollections();

            // make a new collection, and set it's name
            Collection c = new Collection();
            c.setName(name);
            c.setNotes(new ArrayList<>());

            // adding httpHeaders (done before) to stop big errors from happening
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Collection> requestEntity = new HttpEntity<>(c, headers);

            // try posting to check for errors
            String dataBase = "http://localhost:"+noteController.currentPortNumber+"/collections";
            try {
                noteController.restTemplate.postForObject(dataBase,requestEntity, Void.class);
            } catch (Exception e) {
                printErrorTrace(e);
            }
            System.out.println("\033[35mAdded collection!\033[0m");
            updateCollectionsList();
            noteController.refreshNotes();

            // select the new collection
            collectionTableView.getSelectionModel().select(allCollections.length);
            selectedCollection = c;
        }
    }

    /**
     * Function for getting the current selected collection
     * @return returns the collection that was selected by the user.
     */
    private Collection getSelectedCollectionFromTableView(){
        Collection currentSelectedCollection = collectionTableView.getSelectionModel().getSelectedItem();
        if (currentSelectedCollection != null) {
            selectedCollection = currentSelectedCollection;
            return currentSelectedCollection;
        } else {
            System.out.println("Selected Collection is NULL");
            return null;
        }
    }

    /**
     * Primarily refactored function which was called "clickDeleteCollection"
     * but modified so it can be used within this class
     * Permanently deletes selected collection from database,
     * including all notes that are in it.
     */
    @FXML
    void clickDeleteCollectionButton() {
        getSelectedCollectionFromTableView();
        if (Objects.equals(selectedCollection.getId(), noteController.defaultCollection.getId())) {
            createWarning("delete_default_collection"); // Use the key from the ResourceBundle
            return;
        } else {
            if (selectedCollection == null) {
                String errorMessage = bundle.getString("error_selected_collection_null");
                noteController.createWarning(errorMessage);
                return;
            }
            String message = bundle.getString("confirm_delete_collection") + "\n\"" + selectedCollection.getName() + "\"?";
            boolean choice = noteController.createPopup(message);
            if(choice){
                noteController.currentCollection = selectedCollection;
                Note[] notes = noteController.getNotesCollection();
                ArrayList<Note> notesToDelete = new ArrayList<>(List.of(notes));
                for(Note note : notesToDelete){
                    noteController.deleteNote(note);
                }

                String dataBase = "http://localhost:"+noteController.currentPortNumber+"/collections/" + selectedCollection.getId();
                try {
                    noteController.restTemplate.delete(dataBase);
                    System.out.println("Successfully deleted collection with ID: "
                            + noteController.currentCollection.getId() );
                }catch (Exception e) {
                    printErrorTrace(e);
                }
                noteController.currentCollection = noteController.defaultCollection;
                noteController.currentCollection.setId(noteController.defaultCollection.getId());

                noteController.updatePrivateCollectionname();
                noteController.refreshCollections();
                noteController.refreshNotes();
            } else {
                return;
            }
        }

        System.out.println("\033[35mDeleted current collection! \033[0m");
        // give warning and delete a collection from the list
        collectionTableView.getSelectionModel().select(0); // select default
        updateCollectionsList();
    }

    public void updateServersMenu(){
        serverMenuDropdown.getItems().clear();
        System.out.println(0);
        for(int i=0;i<serverItems.size();i++){
            MenuItem item = new MenuItem(serverItems.get(i).getName());
            item.setId(serverItems.get(i).getPort());
            item.setOnAction(event -> handleServerClick(item.getId(), item.getText()));
            serverMenuDropdown.getItems().add(item);
        }
    }

    /**
     *
     * @param port port that should be changed to
     * @param name name of the port
     */
    private void handleServerClick(String port, String name) {
        System.out.println(port + " " + name);
        serverMenuDropdown.setText(name);
        portOfServerInCheck = port;
        if(ServerItem.isThisServerOnline(port)){
            serverStatusText.setText("Server is online.");
            isChosenServerOnline = true;
        }
        else{
            serverStatusText.setText("Server is offline.");
            isChosenServerOnline = false;
        }
    }


}
