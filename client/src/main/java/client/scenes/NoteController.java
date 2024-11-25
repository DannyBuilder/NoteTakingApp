package client.scenes;

import commons.Note;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.AnchorPane;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;


public class NoteController {

    @FXML
    private TextArea titleTextBox;

    @FXML
    private AnchorPane noteContainer;

    /*
     @FXML
     private Label noteLabel;

    // This method will be called to initialize the controller and pass any data if needed
    public void initialize() {
        // This can be used to set any default values or initialize components
        noteLabel.setText("Welcome to the Notes section!");
    }

    // Example of a method that could be used to handle
    // events or change the content of the view
    public void updateNoteContent(String newContent) {
        noteLabel.setText(newContent);
    }
     */


    /**
     * This method creates a new Note with the
     * title provided when the New Note button is clicked
     */
    @FXML
    public void clickNewNote() {
        String title = titleTextBox.getText();
        String text = "blank - not yet implemented";
        Note newNote = new Note();
        newNote.setText(text);
        newNote.setTitle(title);
        System.out.println("Creating " + newNote.toString());

        //I used a RestTemplate to post (and get) the Note Object https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/client/RestTemplate.html
        RestTemplate restTemplate = new RestTemplate();
        String dataBase = "http://localhost:8080/notes";
        restTemplate.postForObject(dataBase, newNote, Void.class);
    }

    /**
     * This method accepts a list of titles and prints them out as
     * labels into the NotesContainer when the refresh button is clicked
     */
    @FXML
    public void refreshNotes() {
        double ypos = 5d;
        ArrayList<String> titles = getTitlesDB();
        for(String title : titles){
            Label label = new Label(title);
            label.setLayoutX(5);
            label.setLayoutY(ypos);
            ypos += 15;
            noteContainer.getChildren().add(label);
        }
    }

    /**
     * This method complements the refreshNotes method and fetches all the titles in DB
     * @return an arrayList of titles of all the notes
     */
    public ArrayList<String> getTitlesDB(){
        RestTemplate restTemplate = new RestTemplate();
        String dataBase = "http://localhost:8080/notes";
        Note[] notes = restTemplate.getForObject(dataBase, Note[].class);
        ArrayList<String> titles = new ArrayList<>();
        assert notes != null;
        for(Note note : notes){
            titles.add(note.getTitle());
        }
        return titles;
    }
}
