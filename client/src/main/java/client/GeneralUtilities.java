package client;

import commons.*;
import javafx.collections.ObservableList;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.web.client.RestTemplate;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;



public class GeneralUtilities {

    public List<UndoItem> undoList = new ArrayList<>();

    private String DARK_MODE = "clientCss/darkMode.css";
    private String LIGHT_MODE = "clientCss/lightMode.css";
    private String BLUE_MODE = "clientCss/blueMode.css";
    private String GREEN_DARK_MODE = "clientCss/greenDarkMode.css";
    private String RED_MODE = "clientCss/redMode.css";
    private String CURRENT_MODE = LIGHT_MODE;

    private UiUtilities uiUtilities;
    private CollectionUtilities collectionUtilities;
    private NoteUtilities noteUtilities;
    private MainController mainController;

    private final TextArea descriptionTextBox;
    private final TableView<Note> noteContainer;

    public GeneralUtilities(UiUtilities uiUtilities, MainController mainController, CollectionUtilities collectionUtilities, NoteUtilities noteUtilities, TextArea descriptionTextBox, TableView<Note> noteContainer) {
        this.descriptionTextBox = descriptionTextBox;
        this.noteContainer = noteContainer;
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




    public List<UndoItem> getUndoList() {
        return undoList;
    }

    public void addUndoItem(UndoItem undoItem) {
        undoList.add(undoItem);
    }

    /**
     * This method is used to handle repeating titles logic
     * @param repeats amount of repeats
     * @param popup stage which is the popup
     */
    public void handleRepeatingTitles(long repeats, Stage popup){
        if(repeats >= 1){
            boolean choice = uiUtilities.createPopup("This collection already contains " +
                    "a note with this title!\nDo you want to proceed with an indexed title?");
            if(!choice){
                popup.close();
                return;
            }
        }
    }

    /**
     * This method returns a unique name for a collection.
     * @return title
     * @param prompt (requested title)
     */
    public String generateNewName(String prompt){
        List<Collection> collectionList = List.of(collectionUtilities.getAllCollections());
        List<String> titlesWithPrompt = new ArrayList<>(collectionList.stream().map(Collection::getName)
                .filter(collection -> collection.contains(prompt)).toList());
        List<String> titlesBeingPrompt = new ArrayList<>(collectionList.stream().map(Collection::getName)
                .filter(collection -> collection.equals(prompt)).toList());
        if(titlesBeingPrompt.size() == 1 || !titlesWithPrompt.contains(prompt)){
            return prompt;
        }
        return handleNumberAssigning(prompt, titlesWithPrompt);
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
        List<Note> notesList = List.of(collectionUtilities.getNotesCollection());
        List<String> titlesWithPrompt = new ArrayList<>(notesList.stream().map(Note::getTitle)
                .filter(note -> note.contains(prompt)).toList());
        List<String> titlesBeingPrompt = new ArrayList<>(notesList.stream().map(Note::getTitle)
                .filter(note -> note.equals(prompt)).toList());
        if(titlesBeingPrompt.size() <= 1){
            return prompt;
        }
        return handleNumberAssigning(prompt, titlesWithPrompt);
    }

    /** Markdown to HTML to String
     * Function that takes a String as input (note text) and converts this to HTML,
     * to be able to preview it in JavaFX, as it doesn't support direct Common Markdown
     * @param markdown String input by user, formatted as Common markdown
     * @return returns the HTML markdown
     */
    public String markdownToHtml(String markdown) {
        if (markdown == null  || mainController.getSelectedNote() == null) {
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
        String htmlContent = renderer.render(document);

        // Save the HTML content to a file
        saveHtmlToFile(htmlContent, mainController.getSelectedNote().getId());

        return htmlContent;
    }

    /**
     * Fetches file metadata by ID from a remote service.
     * @param id the unique ID of the file to fetch
     * @return the EmbeddedFile object for the given ID, or null if an error occurs
     */
    private EmbeddedFile getFileById(Long id) {
        try {
            String url = "http://localhost:8080/files/" + id;
            return mainController.restTemplate.getForObject(url, EmbeddedFile.class); // Fetch metadata
        } catch (Exception e) {
            System.err.println("Failed to fetch file with ID: " + id);
            return null;
        }
    }

    public void setupKeybindListener() {
        new KeyBindListener(descriptionTextBox);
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
            if (!mainController.getGeneratedHtmlFiles().contains(file)) {
                mainController.getGeneratedHtmlFiles().add(file);
                System.out.println("HTML file saved: " + file.getAbsolutePath());
            }

        } catch (IOException e) {
            System.err.println("Failed to save HTML file: " + e.getMessage());
        }
    }

    /**
     * This method resolves and deletes the last (most recent) undoItem
     * Will be mapped to ctrl + z
     * @return check for whether the method was resolved as expected
     */
    public boolean resolve(){

        if(undoList.isEmpty()){
            return false;
        }
        UndoItem undoItem = undoList.getLast();
        Note selected = noteUtilities.getNoteById(undoItem.getId());
        if(undoItem instanceof undoMove){
            uiUtilities.refreshNotes();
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
                noteUtilities.updatePosition();
            }catch(Exception e){
                uiUtilities.createWarning("Request was not resolved");
                return false;
            }
        }
        else if(undoItem instanceof undoTyping){
            selected.setText(undoItem.getValue());
            noteUtilities.updateNoteInDatabase(selected);
        }
        uiUtilities.refreshNotes();
        noteContainer.getSelectionModel().select(selected.getPosition());
        undoList.removeLast();
        return true;
    }




}
