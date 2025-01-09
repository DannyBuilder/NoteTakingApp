package client;

import commons.Note;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class SearchUtilities {

    public static Boolean isSearching = false;
    private static ObservableList<Note> allNotes = FXCollections.observableArrayList();

    List<ComboBox<String>> tagComboBoxes = new ArrayList<>();
    ObservableList<String> allTags = FXCollections.observableArrayList();
    Set<String> selectedTags = new HashSet<>();

    private MainController mainController;
    private UiUtilities uiUtilities;
    private NoteUtilities noteUtilities;
    private CollectionUtilities collectionUtilities;

    private final HBox tagContainer;
    private final TextField searchField;
    private final CheckBox searchInAllCheckbox;
    private final TableColumn<Note, String> collectionColumn;
    private final TableView<Note> noteContainer;
    private final TextArea descriptionTextBox;

    public SearchUtilities(HBox tagContainer, TextField searchField, CheckBox searchInAllCheckbox, TableColumn<Note, String> collectionColumn, TableView<Note> noteContainer,
                           TextArea descriptionTextBox) {
        this.tagContainer = tagContainer;
        this.searchField = searchField;
        this.searchInAllCheckbox = searchInAllCheckbox;
        this.collectionColumn = collectionColumn;
        this.noteContainer = noteContainer;
        this.descriptionTextBox = descriptionTextBox;
    }

    public void setupMainController(MainController mainController) {
        this.mainController = mainController;
    }

    public void setupNoteUtilities(NoteUtilities noteUtilities) {
        this.noteUtilities = noteUtilities;
    }

    public void setupUiUtilities(UiUtilities uiUtilities) {
        this.uiUtilities = uiUtilities;
    }

    public void setupCollectionUtilities(CollectionUtilities collectionUtilities) {
        this.collectionUtilities = collectionUtilities;
    }




    public ObservableList<Note> getAllNotes() {
        return allNotes;
    }

    public void setAllNotes(ObservableList<Note> allNotes) {
        SearchUtilities.allNotes = allNotes;
    }

    public Set<String> getSelectedTags() {
        return selectedTags;
    }

    public List<ComboBox<String>> getTagComboBoxes() {
        return tagComboBoxes;
    }


    private boolean checkIfEmpty(){
        if(searchField.getText().isEmpty()){
            searchInAllCheckbox.setSelected(false);
        }
        if(searchInAllCheckbox.isSelected()) {
            allNotes = FXCollections.observableArrayList(noteUtilities.getNotesDB());
            // sets visibility of collectionsColumn based on if the user is typing
            if (searchField.getText().isEmpty()) {
                collectionColumn.setVisible(false);
            }
            else {
                collectionColumn.setVisible(true);
            }
        }
        else {
            allNotes = FXCollections.observableArrayList(collectionUtilities.getNotesCollection());
            collectionColumn.setVisible(false);
        }
        isSearching = true;
        String searchQuery = searchField.getText();
        if(searchQuery.isEmpty()) {
            // below code might be obsolete, please check if it is truly
            searchInAllCheckbox.setVisible(false);
            isSearching = false;
            allNotes.sort(Comparator.comparingInt(Note::getPosition));
            noteContainer.setItems(allNotes);
            if(mainController.getSelectedNote() == null) {
                return true;
            }
            else {
                descriptionTextBox.setText(mainController.getSelectedNote().getText() + " ");
                descriptionTextBox.setText(mainController.getSelectedNote().getText());
            }

            mainController.refreshCollections(); // refreshing notes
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
    public void filterNotes() {
        String searchQuery = searchField.getText().toLowerCase().trim();

        // Reset to all notes if the search bar is cleared
        if (searchQuery.isEmpty()) {
            checkIfEmpty();
            allNotes.sort(Comparator.comparingInt(Note::getPosition));
            noteContainer.setItems(allNotes);
            return;
        }

        // Determine whether to search all collections or the current one
        if (searchInAllCheckbox.isSelected()) {
            allNotes = FXCollections.observableArrayList(noteUtilities.getNotesDB());
            collectionColumn.setVisible(true);
        } else {
            allNotes = FXCollections.observableArrayList(collectionUtilities.getNotesCollection());
            collectionColumn.setVisible(false);
        }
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
            uiUtilities.createWarning("No notes match the search and selected tags.");
            uiUtilities.loadContentIntoWebView("");  // Clear the WebView if nothing matches
        } else {
            Note selected = noteContainer.getSelectionModel().getSelectedItem();
            if (selected == null && !searchResults.isEmpty()) {
                selected = searchResults.get(0);  // Select the first note by default
                noteContainer.getSelectionModel().select(0);
            }
            if (selected != null) {
                uiUtilities.refreshTagsAndPreview();
            }
        }
    }

    void applyFilters() {
        List<Note> filteredNotes = new ArrayList<>(allNotes);

        if (!selectedTags.isEmpty()) {
            filteredNotes = filteredNotes.stream()
                    .filter(note -> selectedTags.stream()
                            .allMatch(tag -> note.getText().contains("#" + tag)))
                    .collect(Collectors.toList());
        }

        // Sort and display notes
        filteredNotes.sort(Comparator.comparingInt(Note::getPosition));
        noteContainer.setItems(FXCollections.observableArrayList(filteredNotes));
        noteContainer.refresh();

        if (filteredNotes.isEmpty()) {
            uiUtilities.showNonBlockingWarning("No notes match the selected tags.");
        }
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
    public void initializeTags() {
        if (!selectedTags.isEmpty()) {
            return;  // Skip re-initialization if tags are already selected
        }

        Note[] allNotesFromServer = noteUtilities.getNotesDB();
        Set<String> extractedTags = new LinkedHashSet<>();

        if (allNotesFromServer != null) {
            for (Note note : allNotesFromServer) {
                extractedTags.addAll(extractTags(note.getText()));
            }
        }

        allTags.setAll(extractedTags);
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
        tagComboBox.setPromptText("Select Tag");
        tagComboBox.setOnAction(event -> handleTagSelection(tagComboBox));

        tagContainer.getChildren().add(tagComboBox);
        tagComboBoxes.add(tagComboBox);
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

        // Handle Markdown Headers <p> tags
        content = content.replaceAll("(?m)<p>\\s*#\\s(.+?)</p>", "<h1>$1</h1>");
        content = content.replaceAll("(?m)<p>\\s*##\\s(.+?)</p>", "<h2>$1</h2>");
        content = content.replaceAll("(?m)<p>\\s*###\\s(.+?)</p>", "<h3>$1</h3>");

        // Handle inline tags (#tag)
        Pattern tagPattern = Pattern.compile("(?<!\\w)(#\\w+)");
        Matcher tagMatcher = tagPattern.matcher(content);
        StringBuffer tagBuffer = new StringBuffer();

        while (tagMatcher.find()) {
            String tag = tagMatcher.group(1);  // Full match with #
            String cleanTag = tag.substring(1);  // Remove # for display
            String replacement = "<span class='tag' data-tag='" + tag + "' onclick='onTagClicked(\"" + tag + "\")'>"
                    + cleanTag + "</span>";  // Render without #
            tagMatcher.appendReplacement(tagBuffer, replacement);

        }
        tagMatcher.appendTail(tagBuffer);

        // Handle [[other note]] links
        Pattern linkPattern = Pattern.compile("\\[\\[(.*?)\\]\\]");
        Matcher linkMatcher = linkPattern.matcher(tagBuffer.toString());
        StringBuffer linkBuffer = new StringBuffer();

        while (linkMatcher.find()) {
            String noteTitle = linkMatcher.group(1);
            String linkReplacement = "<a href='#' class='note-link' data-note-title='" + noteTitle + "'>"
                    + noteTitle + "</a>";
            linkMatcher.appendReplacement(linkBuffer, linkReplacement);

        }
        linkMatcher.appendTail(linkBuffer);

        return linkBuffer.toString();
    }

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

        ObservableList<Note> filteredNotes = allNotes.filtered(note ->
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

        uiUtilities.resetUnselectedComboBoxes(remainingTags);  // Reset with unselected tags
        uiUtilities.applyFilteredNotes(filteredNotes);
    }


}
