package client;

import javafx.application.Platform;
import javafx.scene.control.ComboBox;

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
            String cleanTag = tag.startsWith("#") ? tag.substring(1) : tag;

            // If the tag is already selected, prevent unnecessary filtering
            if (controller.selectedTags.contains(cleanTag)) {
                return;
            }

            // Locate an empty ComboBox or add a new one if necessary
            ComboBox<String> targetComboBox = controller.tagComboBoxes.stream()
                    .filter(cb -> cb.getValue() == null)
                    .findFirst()
                    .orElseGet(() -> {
                        controller.addTagComboBox();  // Add new ComboBox if none are available
                        return controller.tagComboBoxes.get(controller.tagComboBoxes.size() - 1);
                    });

            // Set the selected value and trigger UI update
            targetComboBox.setValue(cleanTag);
            controller.handleTagSelection(targetComboBox);
        });
    }
    public void onReferenceReplace(String oldReference, String newReference) {
        Platform.runLater(() -> controller.replaceNoteReference(oldReference, newReference));
    }


}