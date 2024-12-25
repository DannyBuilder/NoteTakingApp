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

    // Modify WebBridgeImpl to clear search and apply tag filter
    public void onTagClicked(String tag) {
        Platform.runLater(() -> {
            controller.searchField.clear();  // Clear the search to avoid conflicts
            controller.filterNotesByTag(tag);  // Apply tag filter directly
        });
    }
}