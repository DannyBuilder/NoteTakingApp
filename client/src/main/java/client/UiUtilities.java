package client;

import commons.Collection;
import commons.Note;
import commons.UndoItem;
import commons.undoRenameNote;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Worker;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import netscape.javascript.JSObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.util.*;

public class UiUtilities {

    private boolean choice = false;
    private boolean isEditing = false;

    //logger for the exception used in the deleteNote method
    static final Logger logger = LoggerFactory.getLogger(UiUtilities.class);

    private final NoteService noteService = new NoteService();

    private Boolean isEditingTitle = false;
    private boolean isRenamingFile = false; // Flag to track renaming operation
    private boolean isCriticalOperationInProgress = false;

    private String DARK_MODE = "clientCss/darkMode.css";
    private String LIGHT_MODE = "clientCss/lightMode.css";
    private String BLUE_MODE = "clientCss/blueMode.css";
    private String GREEN_DARK_MODE = "clientCss/greenDarkMode.css";
    private String RED_MODE = "clientCss/redMode.css";
    private String cssForMarkdown = "background-color: #ffffff;" +
            "color: #000000";

    private String CURRENT_MODE = LIGHT_MODE;

    List<ComboBox<String>> tagComboBoxes = new ArrayList<>();
    Set<String> selectedTags = new HashSet<>();

    private final TextField searchField;
    private final TableColumn<Note, String> collectionColumn;
    private final TableColumn<Note, String> notesColumn;
    private final TextArea descriptionTextBox;
    private final TextField editTitleField;
    private final Label titleLabel;
    private final WebView htmlPreview;
    private final ListView<HBox> embeddedFilesList;
    private final TableView<Note> noteContainer;

    private MainController mainController;
    private GeneralUtilities generalUtilities;
    private CollectionUtilities collectionUtilities;
    private NoteUtilities noteUtilities;
    private SearchUtilities searchUtilities;
    private UiUtilities uiUtilities;

    public UiUtilities(TextField searchField, TableColumn<Note, String> collectionColumn, TableColumn<Note, String> notesColumn, TextArea descriptionTextBox,
            TextField editTitleField, Label titleLabel, WebView htmlPreview, ListView<HBox> embeddedFilesList, TableView<Note> noteContainer) {
        this.searchField = searchField;
        this.collectionColumn = collectionColumn;
        this.notesColumn = notesColumn;
        this.descriptionTextBox = descriptionTextBox;
        this.editTitleField = editTitleField;
        this.titleLabel = titleLabel;
        this.htmlPreview = htmlPreview;
        this.embeddedFilesList = embeddedFilesList;
        this.noteContainer = noteContainer;
    }

    public void setupMainController(MainController mainController){
        this.mainController = mainController;
    }

    public void setupGeneralUtilities(GeneralUtilities generalUtilities){
        this.generalUtilities = generalUtilities;
    }

    public void setupCollectionUtilities(CollectionUtilities collectionUtilities){
        this.collectionUtilities = collectionUtilities;
    }

    public void setupNoteUtilities(NoteUtilities noteUtilities){
        this.noteUtilities = noteUtilities;
    }

    public void setupSearchUtilities(SearchUtilities searchUtilities){
        this.searchUtilities = searchUtilities;
    }

    public void setupUiUtilities(UiUtilities uiUtilities){
        this.uiUtilities = uiUtilities;
    }





    /**
     * This method creates a popup with a given text and yes / no choice options
     * @param text text which should be displayed on popup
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
     * This method accepts a list of titles and prints them out as
     * labels into the NotesContainer when the refresh button is clicked
     */
    public void refreshNotes() {
        if (searchField.getText().isEmpty()) {
            collectionColumn.setVisible(false);
        } else {
            collectionColumn.setVisible(true);
        }

        System.out.println("Notes refreshed");
        searchUtilities.setAllNotes(FXCollections.observableArrayList(collectionUtilities.getNotesFromCollectionsDatabase()));

        List<Note> noteList;
        if (!selectedTags.isEmpty()) {
            noteList = searchUtilities.getAllNotes().filtered(note ->
                    selectedTags.stream().allMatch(tag -> note.getText().contains("#" + tag))
            );
        } else {
            noteList = searchUtilities.getAllNotes();
        }

        // Create a mutable list to avoid UnsupportedOperationException
        List<Note> modifiableNoteList = new ArrayList<>(noteList);

        modifiableNoteList.sort(Comparator.comparingInt(Note::getPosition));

        Note previousSelection = noteContainer.getSelectionModel().getSelectedItem();
        noteContainer.setItems(FXCollections.observableArrayList(modifiableNoteList));

        if (previousSelection != null) {
            noteContainer.getSelectionModel().select(previousSelection);
            refreshTagsAndPreview();  // Refresh markdown after selection
        } else if (!modifiableNoteList.isEmpty()) {
            noteContainer.getSelectionModel().select(0);
            refreshTagsAndPreview();
        } else {
            loadContentIntoWebView("");  // Clear the WebView if there are no notes
        }

        notesColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTitle()));

        searchUtilities.initializeTags();

        collectionColumn.setCellValueFactory(cellData -> {
            int id = (int) cellData.getValue().getId();
            return new SimpleStringProperty(collectionUtilities.getCollectionFromNoteInefficient(id).getName());
        });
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
                        mainController.setSelectedNote(newValue);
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

    public void setMarkDownTutorial() {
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
                Use `#` followed by a space to create headers.\s
                Add more `#` for smaller headers: \s
                # Header 1 \s
                ## Header 2 \s
                ### Header 3 \s
                ---""";
        htmlPreview.getEngine().
                loadContent(generalUtilities.markdownToHtml(tutorial),
                        "text/html");
    }

    public void handleNoteLinkClick(String noteTitle) {
        System.out.println("Navigating to note: " + noteTitle);

        // Find and select the note based on its title
        Note linkedNote = noteUtilities.findNoteByTitle(noteTitle);
        if (linkedNote != null) {
            // Update the selected note
            mainController.setSelectedNote(linkedNote);

            // Update UI elements
            descriptionTextBox.setText(linkedNote.getText());
            titleLabel.setText(linkedNote.getTitle());
            noteContainer.getSelectionModel().select(linkedNote);

            // Re-parse and refresh the WebView content
            String parsedContent = searchUtilities.parseAndReplaceTagsInText(generalUtilities.markdownToHtml(linkedNote.getText()));
            loadContentIntoWebView(parsedContent);

            // Refresh tags dynamically
            searchUtilities.initializeTags();
        } else {
            createWarning("Note titled \"" + noteTitle + "\" not found.");
        }
    }

    private void refreshHTMLPreview() {
        String styledContent = searchUtilities.parseAndReplaceTagsInText(generalUtilities.markdownToHtml(mainController.getSelectedNote().getText()));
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
    public void refreshTagsAndPreview() {
        if (mainController.getSelectedNote() == null || mainController.getSelectedNote().getText().isEmpty()) {
            loadContentIntoWebView("");
            return;
        }

        //Convert to HTML
        String htmlContent = generalUtilities.markdownToHtml(mainController.getSelectedNote().getText());

        //Replace tags (#tag) before highlighting
        String styledContent = searchUtilities.parseAndReplaceTagsInText(htmlContent);

        // Apply highlighting for search query after tag replacement
        if (!searchField.getText().isEmpty()) {
            styledContent = noteService.highlightTextInNotes(mainController.getSelectedNote(), searchField.getText());
            styledContent = searchUtilities.parseAndReplaceTagsInText(styledContent);  // Ensure tags persist
        }

        // Update WebView
        refreshWebView(styledContent);

        // Refresh tags
        searchUtilities.initializeTags();
    }

    // Directly updates the WebView content
    private void refreshWebView(String styledContent) {
        loadContentIntoWebView(styledContent);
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
    public void loadContentIntoWebView(String styledContent) {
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
                window.setMember("thisApplicationBridge", new WebBridgeImpl(uiUtilities, searchUtilities));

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

    // Non-blocking warning to prevent reset
    public void showNonBlockingWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("No Matching Notes");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }

    /**
     * Configures the notes column in a TableView to allow in-place editing.
     * Updates the database and UI in real time as users edit note titles.
     */
    public void setupEditableNotesColumn() {
        noteContainer.setEditable(true);

        notesColumn.setCellFactory(column -> new TableCell<>() {
            private final TextField textField = new TextField();

            {
                textField.textProperty().addListener((observable, oldValue, newValue) -> {
                    if (isEditing() && getItem() != null) {
                        newValue = generalUtilities.generateNewTitle(newValue);
                        Note note = getTableView().getItems().get(getIndex());
                        String oldTitle = note.getTitle();
                        note.setTitle(newValue);
                        noteUtilities.updateNoteInDatabase(note);

                        if (mainController.getSelectedNote() != null && mainController.getSelectedNote().getId() == note.getId()) {
                            titleLabel.setText(newValue);
                        }

                        // Update references across all notes
                        noteUtilities.updateNoteReferences(oldTitle, newValue);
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
                UndoItem undoAction = new undoRenameNote(mainController.getSelectedNote().getTitle(), mainController.getSelectedNote().getId());
                generalUtilities.addUndoItem(undoAction);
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
                newValue = generalUtilities.generateNewTitle(newValue);
                super.commitEdit(newValue);
                //I sometimes got an index out of bounds exception while testing, so I added this if statement
                if (getIndex() >= 0 && getIndex() < collectionUtilities.getNotesCollection().length) {
                    // Update the note title and save to the database
                    Note note = getTableView().getItems().get(getIndex());
                    //note.setTitle(newValue);
                    //updateNoteInDatabase(note);

                    // Update the titleLabel if the edited note is selected
                    if (mainController.getSelectedNote() != null && mainController.getSelectedNote().getId() == note.getId()) {
                        titleLabel.setText(newValue);
                    }
                    refreshNotes();
                }

                getTableView().refresh();
            }
        });

        notesColumn.setOnEditCommit(event -> {
            Note note = event.getRowValue();
            note.setTitle(generalUtilities.generateNewTitle(event.getNewValue())); // Update the note's title
            noteUtilities.updateNoteInDatabase(note); // Save the updated note to the database


            // Update titleLabel if the current note is selected
            if (mainController.getSelectedNote() != null && mainController.getSelectedNote().getId() == note.getId()) {
                titleLabel.setText(note.getTitle());
            }
        });


        notesColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTitle()));
    }

    /**
     * Refreshes the list of embedded files displayed in the UI for the selected note.
     * Clears the existing list and repopulates it with updated file data.
     */
    public void refreshEmbeddedFiles() {
        if (mainController.getSelectedNote() == null || mainController.getSelectedNote().getEmbeddedFiles() == null) {
            embeddedFilesList.getItems().clear();
            return;
        }

        embeddedFilesList.getItems().clear();

        // Loop through all embedded files and display them
        mainController.getSelectedNote().getEmbeddedFiles().forEach(file -> {
            HBox fileItem = new HBox(10); // 10px spacing between elements
            fileItem.setAlignment(Pos.CENTER_LEFT);

            // Label to display the file name
            Label fileNameLabel = new Label(file.getName());
            fileNameLabel.setPrefWidth(200);

            // Rename button
            Button renameButton = new Button("Rename");
            renameButton.setOnAction(event -> mainController.renameFile(file));

            // Delete button
            Button deleteButton = new Button("-");
            deleteButton.setStyle("-fx-border-color: red; -fx-border-width: 2px; -fx-text-fill: red;");
            deleteButton.setOnAction(event -> mainController.deleteFile(file));

            // Add label and buttons to the HBox
            fileItem.getChildren().addAll(fileNameLabel, renameButton, deleteButton);

            // Add the HBox to the ListView
            embeddedFilesList.getItems().add(fileItem);
        });
    }


    /**
     * Removes a file entry from the description text box by searching for its ID.
     * @param fileId The ID of the file to be removed.
     */
    public void removeEntryFromDescriptionTextBox(Long fileId) {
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
     * Replaces a file entry in the description text box by searching for its ID and updating its name.
     * @param fileId The ID of the file to be renamed.
     * @param newName The new name for the file.
     */
    public void renameEntryInDescriptionTextBox(Long fileId, String newName) {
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
                if (mainController.getIsSearching() || !selectedTags.isEmpty() || !searchField.getText().isEmpty()) {
                    System.out.println("Skipping refresh during active filtering.");
                    return;
                }

                int selected = noteContainer.getSelectionModel().getSelectedIndex();
                int caret = descriptionTextBox.getCaretPosition();

                mainController.refreshCollections();
                refreshNotes();  // Updates allNotes, but avoids overwriting noteContainer directly

                // Restore selection and caret position
                noteContainer.getSelectionModel().select(selected);
                descriptionTextBox.positionCaret(caret);

            } catch (Exception e) {
                logger.error("Error during note refresh: {}", e.getMessage());
            }
        });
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
        generalUtilities.saveColorToFile(CURRENT_MODE);
        System.out.println(CURRENT_MODE);
    }
}
