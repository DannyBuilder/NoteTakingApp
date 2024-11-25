package client;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class NoteController {

    @FXML
    private Label noteLabel;  // Assuming there's a Label in the FXML to display a message

    // This method will be called to initialize the controller and pass any data if needed
    public void initialize() {
        // This can be used to set any default values or initialize components
        noteLabel.setText("Welcome to the Notes section!");
    }

    // Example of a method that could be used to handle events or change the content of the view
    public void updateNoteContent(String newContent) {
        noteLabel.setText(newContent);
    }

    // If you have buttons or other UI components, you can add event handlers here
    // Example: Update the note when a button is clicked
    // @FXML
    // private void handleUpdateButton() {
    //     updateNoteContent("Updated content for the note!");
    // }
}
