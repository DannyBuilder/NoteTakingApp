package client;

import commons.Collection;
import commons.Note;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.text.Font;
import javafx.scene.web.WebView;
import org.checkerframework.checker.units.qual.C;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.awt.event.KeyEvent;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.commonmark.node.*;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;


public class NoteController {

    @FXML
    private TextArea collectionText;

    @FXML
    private MenuButton collectionMenu;

    @FXML
    private Button newCollectionButton;

    @FXML
    private TextArea titleTextBox;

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
    private Button editButton;

    @FXML
    private TextField editTextField;

    @FXML
    private MenuItem saveNoteButton;

    @FXML
    private WebView htmlPreview;

    private boolean isEditing = false;
    private Note selectedNote = null;


    /**
     * This method takes the text from
     * the collectionText component and creates
     * new empty collection with the name that was specified
     * in this component.
     */
    @FXML
    public void clickNewCollection() {
        String name = collectionText.getText();

        Collection c = new Collection();
        c.setName(name);

        RestTemplate restTemplate = new RestTemplate();
        String dataBase = "http://localhost:8080/collections";
        restTemplate.postForObject(dataBase,c, Void.class);
        refreshNotes();
    }

    /**
     *This method sends an request to database and receive all collections
     * @return an arrayList of collections that are in the database
     */
    public Collection[] getAllCollections(){
        RestTemplate restTemplate = new RestTemplate();
        String dataBase = "http://localhost:8080/collections";
        Collection[] c = restTemplate.getForObject(dataBase, Collection[].class);
        return c;
    }

    /**
     * This methods refreshes the collections that should be shown in the collectionMenu component,
     * this functionality should still be added to UI
     */
    public void refreshCollections(){
        collectionMenu.getItems().clear();

        List<Collection> collections = Arrays.stream(getAllCollections()).toList();
        for(Collection c : collections){
            MenuItem item = new MenuItem(c.getName());
            collectionMenu.getItems().add(item);
        }
    }


    /**
     * This method creates a new Note with the
     * title provided when the New Note button is clicked
     */
    @FXML
    public void clickNewNote() {
        String title = titleTextBox.getText();
        String text = "This is a new note.";
        if(title.isEmpty()){
            title = "Untitled Note";
        }
        Note newNote = new Note();
        newNote.setText(text);
        newNote.setTitle(title);
        System.out.println("Creating " + newNote.toString());

        //I used a RestTemplate to post (and get) the Note Object https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/client/RestTemplate.html
        RestTemplate restTemplate = new RestTemplate();
        String dataBase = "http://localhost:8080/notes";
        restTemplate.postForObject(dataBase, newNote, Void.class);
        refreshNotes();
    }

    /**
     * This method accepts a list of titles and prints them out as
     * labels into the NotesContainer when the refresh button is clicked
     */
    @FXML
    public void refreshNotes() {

        ObservableList<Note> noteList = FXCollections.observableArrayList(getNotesDB());
        noteContainer.getItems().clear();
        noteContainer.setItems(noteList);

        notesColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTitle()));
    }

    /**
     * This method complements the refreshNotes method and fetches all the titles in DB
     * @return an arrayList of titles of all the notes
     */
    public Note[] getNotesDB(){
        RestTemplate restTemplate = new RestTemplate();
        String dataBase = "http://localhost:8080/notes";
        Note[] notes = restTemplate.getForObject(dataBase, Note[].class);

        return notes;
    }

    /**
     * This method checks if the user have pressed on a note from the table
     * If he pressed on something set the text of the label to the title of the note.
     * Everytime he presses on a new note it resets the visual effects
     */
    public void getSelectedNote() {
        editButton.setVisible(false);
        descriptionTextBox.setVisible(false);
        TableView<Note> tableView = noteContainer;
        tableView.getSelectionModel().
                selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        selectedNote = newValue;
                        editTitleField.setVisible(false);
                        editTitleField.setText("");
                        titleLabel.setText(newValue.getTitle());
                        titleLabel.setVisible(true);
                        editButton.setVisible(true);
                        editButton.setText("✍");
                        editButton.setFont(Font.font(25));

                        descriptionTextBox.setText(newValue.getText()); // set the textField to the note's text
                        descriptionTextBox.setVisible(true);
                        isEditing = false;
                    } else {
                        titleLabel.setVisible(true);
                        titleLabel.setText("Select a note");
                        descriptionTextBox.setVisible(false);
                        editButton.setVisible(false);
                    }
                });
    }

    /**
     * Clicking on a button disables editing more, and converts the label
     * to an editable text field that a person can write
     * While writing the button turns to cancel. When clicking cancel
     * the editing is canceled and everything is return as it should be
     * @param actionEvent clicking on the edit icon
     */
    public void editButton(ActionEvent actionEvent) {
        if(!isEditing){
            editTitleField.setText(titleLabel.getText());
            editTitleField.setVisible(true);
            titleLabel.setVisible(false);
            editTitleField.requestFocus();
            editButton.setText("Cancel");
            editButton.setFont(Font.font(10));
            isEditing = true;
        }
        else{
            editButton.setText("✍");
            editButton.setFont(Font.font(25));
            editTitleField.setVisible(false);
            editTitleField.setText("");
            titleLabel.setVisible(true);
            isEditing = false;
        }
    }

    /**
     * Saves the selectedNote to database (part of function taken from handleeditTextFieldAction)
     * This function can also be invoked by saving via the MenuBar > File > Save
     */
    public void saveNoteToDatabase(){
        selectedNote.setText(descriptionTextBox.getText());
        RestTemplate restTemplate = new RestTemplate();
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
    public void handleeditTextFieldAction(ActionEvent actionEvent) {
        titleLabel.setText(editTitleField.getText());
        selectedNote.setTitle(titleLabel.getText());

        saveNoteToDatabase();
        refreshNotes();
        noteContainer.getSelectionModel().select(selectedNote);
    }

    public void saveNote(ActionEvent actionEvent) {
        System.out.println("Saving note");
        saveNoteToDatabase();
    }

    @FXML
    private TableColumn<Note, Void> deleteColumn;

    @FXML
    public void initialize() {
        setupDeleteColumn();
        refreshNotes();

        descriptionTextBox.textProperty().addListener((observable, oldValue, newValue) -> {
            saveNote(null);
            String htmlContent = markdownToHtml(selectedNote.getText());  // Update the HTML content string
            if(htmlPreview != null)
                htmlPreview.getEngine().loadContent(htmlContent, "text/html");  // Update WebView
        });
    }

    /**
     * Sets up the delete column with buttons for each row to delete the corresponding note.
     */
    private void setupDeleteColumn() {
        deleteColumn.setCellFactory(col -> new TableCell<>() {
            private final Button deleteButton = new Button("Delete");

            {
                deleteButton.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                deleteButton.setOnAction(event -> {
                    Note note = getTableView().getItems().get(getIndex());
                    deleteNote(note);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteButton);
                }
            }
        });
    }

    /** Markdown to HTML to String
     * Function that takes a String as input (note text) and converts this to HTML,
     * to be able to preview it in JavaFX, as it doesn't support direct Common Markdown
     * @param markdown String input by user, formatted as Common markdown
     * @return returns the HTML markdown
     */
    public String markdownToHtml(String markdown){
        Parser parser = Parser.builder().build();
        Node document = parser.parse(markdown);
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        return renderer.render(document);
    }


    /**
     * Deletes the given note from the database and refreshes the table.
     * @param note The note to delete.
     */
    private void deleteNote(Note note) {
        RestTemplate restTemplate = new RestTemplate();
        String dataBase = "http://localhost:8080/notes";

        try {
            // Fetch all notes
            Note[] notes = restTemplate.getForObject(dataBase, Note[].class);
            if (notes == null) return;

            // Filter out the note to delete
            List<Note> updatedNotes = Arrays.stream(notes)
                    .filter(n -> n.getId() != note.getId())
                    .collect(Collectors.toList());

            // Clear the backend and re-add the updated list
            restTemplate.delete(dataBase); // Assuming delete all is allowed
            for (Note updatedNote : updatedNotes) {
                restTemplate.postForObject(dataBase, updatedNote, Void.class);
            }

            System.out.println("Successfully deleted note with ID: " + note.getId());
        } catch (Exception e) {
            System.err.println("Failed to delete note with ID: " + note.getId());
            e.printStackTrace();
        }

        refreshNotes();
    }

}
