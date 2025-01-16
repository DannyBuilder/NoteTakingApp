package client;

import commons.*;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MiscCtrl {

    private Variables var;

    public MiscCtrl(Variables var) {
        this.var = var;
    }

    /**
     * This method creates a popup with a given text and yes / no choice options
     * @param text text which should be included in the popup
     * @return choice - boolean choice
     */
    public boolean createPopup(String text){
        var.setChoice(false);
        Stage popupStage = new Stage();
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.setTitle("Warning");
        Label confirmationText = new Label(text);
        Label spaces = new Label("   ");
        Button yesButton = new Button("yes");
        Button noButton = new Button("no");
        yesButton.setOnMouseClicked((MouseEvent event) -> {
            popupStage.close();
            var.setChoice(true);
        });
        yesButton.setOnKeyPressed(event -> {
            if(event.getCode() == KeyCode.ENTER){
                popupStage.close();
                var.setChoice(true);
            }
        });
        noButton.setOnMouseClicked((MouseEvent event) -> {
            popupStage.close();
            var.setChoice(false);
        });
        noButton.setOnKeyPressed(event -> {
            if(event.getCode() == KeyCode.ENTER){
                popupStage.close();
                var.setChoice(false);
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
        return var.getChoice();
    }

    /**
     * This method resolves and deletes the last (most recent) undoItem
     * Will be mapped to ctrl + z
     * @return check for whether the method was resolved as expected
     */
    public boolean resolve(){

        if(var.getUndoList().isEmpty()){
            return false;
        }
        UndoItem undoItem = var.getUndoList().getLast();
        Note selected = var.getNoteById(undoItem.getId());
        if(undoItem instanceof undoMove){
            var.refreshNotes();
            int currentPosition = selected.getPosition();
            ObservableList<Note> notes = var.getNoteContainer().getItems();
            try {
                if(currentPosition > undoItem.getPosition() && currentPosition - 1 >= 0) {
                    notes.set(currentPosition, notes.get(currentPosition - 1));
                    notes.set(currentPosition - 1, selected);
                }
                if(currentPosition < undoItem.getPosition() && currentPosition + 1 < notes.size()) {
                    notes.set(currentPosition, notes.get(currentPosition + 1));
                    notes.set(currentPosition + 1, selected);
                }
                var.updatePosition();
            }catch(Exception e){
                createWarning("Request was not resolved");
                return false;
            }
        }
        else if(undoItem instanceof undoTyping){
            selected.setText(undoItem.getValue());
            var.updateNoteInDatabase(selected);
        }
        var.refreshNotes();
        var.getNoteContainer().getSelectionModel().select(selected.getPosition());
        var.removeLastUndoList();
        return true;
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

    public void setStateFromOldController(Variables oldController) {
        var.setSelectedNote(oldController.getSelectedNote());
        var.setCurrentCollection(oldController.getCurrentCollection());
        var.setAllNotes(oldController.getAllNotes());
        var.setDefaultCollection(oldController.getDefaultCollection());
        var.setCurrentLocale(oldController.getCurrentLocale());
        var.setBundle(oldController.getBundle());
        var.setRestTemplate(oldController.getRestTemplate());

        // Restore the selected note in the UI
        if (var.getSelectedNote() != null) {
            var.getNoteContainer().getSelectionModel().select(var.getSelectedNote());
            var.getTitleLabel().setText(var.getSelectedNote().getTitle());
            var.getDescriptionTextBox().setText(var.getSelectedNote().getText());
            var.refreshTagsAndPreview();
        }
    }

    /**
     * This method handles some of the keyboard shortcuts such as moving from the search bar to
     * the notes, from the  notes to add button.
     * @param event A button clicked on the keyboard
     */
    public void keyBoardShortcuts(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            var.getSearchField().requestFocus();
            event.consume();
        }
        else if (event.getCode() == KeyCode.UP &&
                var.getSearchField().isFocused()) {
            var.getCollectionMenu().requestFocus();
        }
        else if(event.getCode() == KeyCode.RIGHT &&
                var.getCollectionMenu().isFocused()){
            var.getCollectionSettingsButton().requestFocus();
            event.consume();
        }
        else if (event.getCode() == KeyCode.DOWN &&
                var.getSearchField().isFocused()) {
            if(var.getNoteContainer().getItems() != null) {
                var.getNoteContainer().getSelectionModel().select(0);
                var.getNoteContainer().requestFocus();
            }
        }
        else if (event.getCode() == KeyCode.DOWN &&
                var.getNoteContainer().getItems() != null &&
                var.getNoteContainer().getSelectionModel().getSelectedIndex() ==
                        var.getNoteContainer().getItems().size() - 1) {
            var.getNewNoteButton().requestFocus();
        }
        else if ((event.getCode() == KeyCode.DELETE) &&
                var.getNoteContainer().getItems() != null &&
                var.getNoteContainer().getSelectionModel().getSelectedIndex()<
                        var.getNoteContainer().getItems().size()){
            var.clickDelNote();
        }
        else if (event.getCode() == KeyCode.UP &&
                var.getNoteContainer().getItems() != null &&
                var.getNoteContainer().getSelectionModel().getSelectedIndex() == 0){
            var.getSearchField().requestFocus();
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
                var.getCollectionMenu().isFocused()) {
            var.getSearchField().requestFocus();
            event.consume();
        }
        else if(event.getCode() == KeyCode.RIGHT &&
                var.getNoteContainer().getItems() != null &&
                var.getNoteContainer().getSelectionModel().getSelectedIndex()<
                        var.getNoteContainer().getItems().size()) {
            var.getDescriptionTextBox().requestFocus();
            var.setSelectedNote(var.getNoteContainer().getSelectionModel().getSelectedItem());
        }

        else if(event.getCode() == KeyCode.LEFT &&
                var.getDescriptionTextBox().isFocused() &&
                var.getDescriptionTextBox().getCaretPosition() == 0){
            if(var.getNoteContainer().getItems() != null &&
                    var.getNoteContainer().getSelectionModel().getSelectedIndex()<
                            var.getNoteContainer().getItems().size()){
                var.getNoteContainer().getSelectionModel().select(var.getSelectedNote());
                var.getNoteContainer().requestFocus();
            }
            else{
                var.getArrowRight().requestFocus();
            }
        }
        else{}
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
        var.getHtmlPreview().getEngine().
                loadContent(markdownToHtml(tutorial),
                        "text/html");
    }





    // Non-blocking warning to prevent reset
    public void showNonBlockingWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("No Matching Notes");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }

    /** Markdown to HTML to String
     * Function that takes a String as input (note text) and converts this to HTML,
     * to be able to preview it in JavaFX, as it doesn't support direct Common Markdown
     * @param markdown String input by user, formatted as Common markdown
     * @return returns the HTML markdown
     */
    public String markdownToHtml(String markdown) {
        if (markdown == null  || var.getSelectedNote() == null) {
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
            EmbeddedFile file = var.getFileById(id); // Fetch file details by ID

            if (file != null) {
                // Generate a download link for all files
                updatedMarkdown.append("[\"").append(name).append("\"](http://localhost:"+var.getCurrentPortNumber()+"/files/")
                        .append(id).append("/download)");

                // Generate an <img> tag for image files
                if (file.getType().startsWith("image/")) {
                    updatedMarkdown.append("<br><img src=\"http://localhost:"+var.getCurrentPortNumber()+"/files/")
                            .append(id).append("/preview\" alt=\"").append(name).append("\" style=\"max-width: 100%;\" />");
                }
            } else {
                // Handle missing file (optional)
                updatedMarkdown.append("[\"").append(name).append("\"](http://localhost:"+var.getCurrentPortNumber()+"/files/").append(id).append("/download)");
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
        saveHtmlToFile(htmlContent, var.getSelectedNote().getId());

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
            if (!var.getGeneratedHtmlFiles().contains(file)) {
                var.getGeneratedHtmlFiles().add(file);
                System.out.println("HTML file saved: " + file.getAbsolutePath());
            }

        } catch (IOException e) {
            System.err.println("Failed to save HTML file: " + e.getMessage());
        }
    }

    public void setupKeybindListener() {
        new KeyBindListener(var.getDescriptionTextBox());
    }


    /**
     * This method activates the collection button when the scene is closed. It is called
     * in the collection Scene controller
     */
    public void setAvailable() {
        var.getCollectionSettingsButton().setDisable(false);
    }


}
