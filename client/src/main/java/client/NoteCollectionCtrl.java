package client;

import commons.Collection;
import commons.Note;
import commons.UndoItem;
import commons.undoRenameNote;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

public class NoteCollectionCtrl {

    private Variables var;

    public NoteCollectionCtrl(Variables var) {
        this.var = var;
    }

    /**
     * This method is used to handle repeating titles logic
     * @param repeats The amount of repeats
     * @param popup This is a popup, but i don't know which one...
     */
    public void handleRepeatingTitles(long repeats, Stage popup){
        if(repeats >= 1){
            boolean choice = var.createPopup("This collection already contains " +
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
    public void handleMovingNote(Collection selectedCollection){
        String dataBaseDel = "http://localhost:"+var.getCurrentPortNumber()+"/collections/" +
                var.getCurrentCollection().getId() + "/notes/" +
                var.getSelectedNote().getId();
        String dataBasePost = "http://localhost:"+var.getCurrentPortNumber()+"/collections/" +
                selectedCollection.getId() + "/notes/" +
                var.getSelectedNote().getId();
        var.getRestTemplate().delete(dataBaseDel);
        var.getRestTemplate().postForObject(dataBasePost, var.getSelectedNote(),
                Void.class);
        Note temp = var.getSelectedNote();
        var.selectCollection(selectedCollection.getId().toString());
        temp.setTitle(generateNewTitle(temp.getTitle()));
        temp.setPosition(selectedCollection.getNotes().size() +  1);
        updateNoteInDatabase(temp);
        var.refreshNotes();
    }

    /** Called by collectionSceneController, in order to minimise having to make variable public
     * Deletes the current collection iff the current collection is not default. Warns the client of deleting a collection.
     * By deleting a collection all notes within that collection are lost.
     */
    public void updatePrivateCollectionname() {
        var.getCollectionMenu().setText(var.getCurrentCollection().getName());
    }

    /**
     * this method updates the positions of notes
     * in a collection and pushes them to the database
     */
    public void updatePosition(){
        String dataBaseUrl = "http://localhost:"+var.getCurrentPortNumber()+"/notes";
        ObservableList<Note> notes = var.getNoteContainer().getItems();
        for(int i = 0; i < notes.size(); i++){
            notes.get(i).setPosition(i);
            var.getRestTemplate().put(dataBaseUrl + "/" + notes.get(i).getId(), notes.get(i));
        }
    }

    /**
     * This method is used to delete a collection
     * @param selectedNote1 The selected note
     * @param temp The temporary string
     * @param tempBoolean The temporary boolean
     */
    public void handleDeletionOfCollection(Note selectedNote1, String temp, boolean tempBoolean){
        int currentSelectionIndex = var.getNoteContainer().
                getSelectionModel().getSelectedIndex();
        if(currentSelectionIndex > 0){
            var.getNoteContainer().getSelectionModel().select(currentSelectionIndex - 1);
        }else if(currentSelectionIndex == 0){
            var.getNoteContainer().getSelectionModel().select(1);
        }
        var.setSelectedNote(selectedNote1);
        System.out.println("Selected:\n" + var.getSelectedNote() +
                " ID: " + var.getSelectedNote().getId());
        var.getSearchField().setText("");
        var.setSelectedNote(selectedNote1);
        deleteNote(var.getSelectedNote());
        var.getSearchField().setText(temp);
        if(currentSelectionIndex > 0){
            var.getNoteContainer().getSelectionModel().select(currentSelectionIndex - 1);
        }else if(currentSelectionIndex == 0){
            var.getNoteContainer().getSelectionModel().select(0);
        }
        if(var.isSearching()){
            var.getSearchField().clear();
            var.getSearchField().setText(temp);
            var.getSearchInAllCheckbox().setSelected(tempBoolean);
        }
    }

    /**
     * Deletes the specified note from the database and refreshes the notes table.
     * It sends a request to delete only one, specific note.
     * @param note The note to be deleted.
     */
    public void deleteNote(Note note){

        long id = note.getId();

        var.removeNoteFromCurrentCollection(note); // fixes an important problem

        String dataBaseNoteDelete = "http://localhost:"+var.getCurrentPortNumber()+"/collections/" + var.getCurrentCollection().getId() + "/notes/" + id;
        String database = "http://localhost:"+var.getCurrentPortNumber()+"/notes/" +id;
        try {
            var.getRestTemplate().delete(dataBaseNoteDelete);
            var.getRestTemplate().delete(database);
            System.out.println("Successfully deleted note with ID: " + id);
        } catch (Exception e) {
            var.getLogger().error("Failed to delete note with ID: {}", id, e);
        }
        var.refreshNotes();
    }

    /**
     * This method returns a unique name for a collection.
     * @return title
     * @param prompt (requested title)
     */
    public String generateNewName(String prompt){
        List<Collection> collectionList = List.of(var.getAllCollections());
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
        List<Note> notesList = List.of(var.getNotesCollection());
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
     * This method checks if the user have pressed on a note from the table
     * If he pressed on something set the text of the label to the title of the note.
     * Everytime he presses on a new note it resets the visual effects
     */
    public void getSelectedNote() {
        var.getDescriptionTextBox().setVisible(false);
        TableView<Note> tableView = var.getNoteContainer();
        tableView.getSelectionModel().selectedItemProperty().
                addListener((observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        var.setSelectedNote(newValue);
                        var.getEditTitleField().setVisible(false);
                        var.getEditTitleField().setText("");
                        // Update titleLabel when a new note is selected
                        var.getTitleLabel().setText(newValue.getTitle());
                        var.getTitleLabel().setVisible(true);

                        // set the textField to the note's text
                       var.getDescriptionTextBox().setText(newValue.getText());
                        var.getDescriptionTextBox().setVisible(true);
                        var.setEditing(false);
                    } else {
                        var.getTitleLabel().setVisible(true);
                        var.getTitleLabel().setText("Select a note");
                        var.getDescriptionTextBox().setVisible(false);
                    }
                });
    }


    /**
     * When a person is ready with what he wants to edit he can press enter
     * This sets the title of the current note, saves it to the database
     * resets the table view we can see the new title
     * and selects the note again so label can show up and everything is cleaned
     * @param actionEvent clicking enter
     */
    public void handleEditTextFieldAction(ActionEvent actionEvent) {
        var.getTitleLabel().setText(var.getEditTitleField().getText());
        var.setSelectedNoteTitle(var.getEditTitleField().getText());

        var.saveNoteToDatabase();
        var.refreshNotes();
        var.getNoteContainer().getSelectionModel().select(var.getSelectedNote());
    }

    /**
     * This method create the default collection when starting the app
     */
    public void createDefaultCollection() {
        Collection[] collections = var.getAllCollections();
        if(collections.length == 0){
            var.setDefaultCollection(new Collection());

            var.setDefaultCollectionCollectionName(var.getDefaultCollectionName());

            Note[] notesDB = var.getNotesDB();
            if (notesDB == null) {
                notesDB = new Note[0];
            }
            List<Note> allNoteList = Arrays.stream(notesDB).toList();
            var.setDefaultCollectionNotes(allNoteList);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Collection> requestEntity = new HttpEntity<>(var.getDefaultCollection(), headers);

            String database = "http://localhost:"+var.getCurrentPortNumber()+"/collections";
            var.getRestTemplate().postForObject(database, requestEntity, Void.class);
            var.setDefaultCollectionId((long) 1);
        }else{
            for(Collection c : collections){
                if(c.getId() == 1){
                    var.setDefaultCollection(c);
                }
            }
        }
    }

    public Note findNoteByTitle(String title) {
        return var.getAllNotes().stream()
                .filter(note -> note.getTitle().equalsIgnoreCase(title))
                .findFirst()
                .orElse(null);
    }

    /**
     * Fetches note from DB by Id
     * @param id the unique ID of the note
     * @return the Note fetched
     */
    public Note getNoteById(Long id) {
        try {
            String url = "http://localhost:"+var.getCurrentPortNumber()+"/notes/" + id;
            return var.getRestTemplate().getForObject(url, Note.class);
        } catch (Exception e) {
            System.err.println("Failed to fetch note with ID: " + id);
            return null;
        }
    }

    /**
     * Configures the notes column in a TableView to allow in-place editing.
     * Updates the database and UI in real time as users edit note titles.
     */
    public void setupEditableNotesColumn() {
        var.getNoteContainer().setEditable(true);

        var.getNotesColumn().setCellFactory(column -> new TableCell<>() {
            private final TextField textField = new TextField();

            {
                textField.textProperty().addListener((observable, oldValue, newValue) -> {
                    if (isEditing() && getItem() != null) {
                        newValue = generateNewTitle(newValue);
                        Note note = getTableView().getItems().get(getIndex());
                        String oldTitle = note.getTitle();
                        note.setTitle(newValue);
                        updateNoteInDatabase(note);

                        if (var.getSelectedNote() != null && var.getSelectedNote().getId() == note.getId()) {
                            var.getTitleLabel().setText(newValue);
                        }

                        // Update references across all notes
                        updateNoteReferences(oldTitle, newValue);
                    }
                });

                textField.setOnAction(event -> commitEdit(textField.getText()));

                textField.focusedProperty().addListener((observable, oldValue, newValue) -> {
                    if (!newValue) {
                        commitEdit(textField.getText());
                        var.setIsEditingTitle(false);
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
                UndoItem undoAction = new undoRenameNote(var.getSelectedNote().getTitle(), var.getSelectedNote().getId());
                var.addUndoList(undoAction);
                var.setIsEditingTitle(true);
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
                var.setIsEditingTitle(false);
            }

            @Override
            public void commitEdit(String newValue) {
                newValue = generateNewTitle(newValue);
                super.commitEdit(newValue);
                //I sometimes got an index out of bounds exception while testing, so I added this if statement
                if (getIndex() >= 0 && getIndex() < var.getNotesCollection().length) {
                    // Update the note title and save to the database
                    Note note = getTableView().getItems().get(getIndex());
                    //note.setTitle(newValue);
                    //updateNoteInDatabase(note);

                    // Update the titleLabel if the edited note is selected
                    if (var.getSelectedNote() != null && var.getSelectedNote().getId() == note.getId()) {
                        var.getTitleLabel().setText(newValue);
                    }
                    var.refreshNotes();
                }

                getTableView().refresh();
            }
        });

        var.getNotesColumn().setOnEditCommit(event -> {
            Note note = event.getRowValue();
            note.setTitle(generateNewTitle(event.getNewValue())); // Update the note's title
            updateNoteInDatabase(note); // Save the updated note to the database


            // Update titleLabel if the current note is selected
            if (var.getSelectedNote() != null && var.getSelectedNote().getId() == note.getId()) {
                var.getTitleLabel().setText(note.getTitle());
            }
        });


        var.getNotesColumn().setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTitle()));
    }

    /**
     * Updates the specified note in the database.
     * Sends a POST request to the server with the updated note data.
     * @param oldTitle change from oldTitle
     * @param newTitle change to newTitle
     */
    void updateNoteReferences(String oldTitle, String newTitle) {
        for (Note note : var.getAllNotes()) {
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
        String dataBase = "http://localhost:"+var.getCurrentPortNumber()+"/notes";
        try {
            var.getRestTemplate().postForObject(dataBase, note, Void.class);
            System.out.println("Updated note with ID: " + note.getId());

        } catch (Exception e) {
            var.getLogger().error("Failed to update note with ID: {}", note.getId(), e);
        }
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
     */
    public void setNotes(ObservableList<Note> notes) {
        Platform.runLater(() -> {
            try {
                if (var.getIsEditingTitle() || var.isRenamingFile() || var.isCriticalOperationInProgress()) {
                    System.out.println("You are editing or renaming a file, no changes synced.");
                    return;
                }
                // Avoid overwriting the filtered view if filtering is active
                if (var.isSearching() || !var.getSelectedTags().isEmpty() || !var.getSearchField().getText().isEmpty()) {
                    System.out.println("Skipping refresh during active filtering.");
                    return;
                }

                int selected = var.getNoteContainer().getSelectionModel().getSelectedIndex();
                int caret = var.getDescriptionTextBox().getCaretPosition();

                var.refreshCollections();
                var.refreshNotes();  // Updates allNotes, but avoids overwriting noteContainer directly

                // Restore selection and caret position
                var.getNoteContainer().getSelectionModel().select(selected);
                var.getDescriptionTextBox().positionCaret(caret);

            } catch (Exception e) {
                var.getLogger().error("Error during note refresh: {}", e.getMessage());
            }
        });
    }
}
