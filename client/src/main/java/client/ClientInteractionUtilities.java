package client;

import commons.Collection;
import commons.Note;
import commons.UndoItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ClientInteractionUtilities {

    // noteCOntainer
    // searchfield collectionMenu , descriptionTextBox, arrowRight,

    private final TableView<Note> noteContainer;
    private final TextField searchField;
    private final TextArea descriptionTextBox;
    private final Button arrowRight;
    private final MenuButton collectionMenu;
    private final Button newNoteButton;

    private MainController mainController;

    public ClientInteractionUtilities(TableView<Note> noteContainer, TextField searchField, TextArea descriptionTextBox, Button arrowRight, MenuButton collectionMenu, Button newNoteButton){
        this.arrowRight = arrowRight;
        this.noteContainer = noteContainer;
        this.searchField = searchField;
        this.descriptionTextBox = descriptionTextBox;
        this.collectionMenu = collectionMenu;
        this.newNoteButton = newNoteButton;
    }

    public void setupMainController(MainController mainController) {
        this.mainController = mainController;
    }


    public void keyBoardShortcuts(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            searchField.requestFocus();
            event.consume();
        }
        else if (event.getCode() == KeyCode.UP &&
                searchField.isFocused()) {
            collectionMenu.requestFocus();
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
        else if ((event.getCode() == KeyCode.DELETE) &&
                noteContainer.getItems() != null &&
                noteContainer.getSelectionModel().getSelectedIndex()<
                        noteContainer.getItems().size()){
            mainController.clickDelNote();
        }
        else if (event.getCode() == KeyCode.UP &&
                noteContainer.getItems() != null &&
                noteContainer.getSelectionModel().getSelectedIndex() == 0){
            searchField.requestFocus();
        }
        else{
            keyBoardShortcutsBugs(event);
        }

    }

    public void keyBoardShortcutsBugs(KeyEvent event) {
        if(event.getCode() == KeyCode.DOWN &&
                collectionMenu.isFocused()) {
            searchField.requestFocus();
            event.consume();
        }
        else if(event.getCode() == KeyCode.RIGHT &&
                noteContainer.getItems() != null &&
                noteContainer.getSelectionModel().getSelectedIndex()<
                        noteContainer.getItems().size()) {
            descriptionTextBox.requestFocus();
            mainController.setSelectedNote(noteContainer.getSelectionModel().getSelectedItem());
        }

        else if(event.getCode() == KeyCode.LEFT &&
                descriptionTextBox.isFocused() &&
                descriptionTextBox.getCaretPosition() == 0){
            if(noteContainer.getItems() != null &&
                    noteContainer.getSelectionModel().getSelectedIndex()<
                            noteContainer.getItems().size()){
                noteContainer.getSelectionModel().select(mainController.getSelectedNote());
                noteContainer.requestFocus();
            }
            else{
                arrowRight.requestFocus();
            }
        }
        else{}
    }


}
