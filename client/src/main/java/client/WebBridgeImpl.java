package client;

import javafx.application.Platform;

public class WebBridgeImpl {
    private final NoteController controller;

    public WebBridgeImpl(NoteController controller) {
        this.controller = controller;
    }

    // Called when a tag is clicked

    public void onNoteLinkClicked(String noteTitle) {
        System.out.println("JS to Java bridge received title: " + noteTitle);
        Platform.runLater(() -> controller.handleNoteLinkClick(noteTitle));
    }

    public void onTagClicked(String tag) {
        System.out.println("Tag clicked: #" + tag);
        controller.filterNotesByTag(tag);
    }
}