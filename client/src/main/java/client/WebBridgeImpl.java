package client;

import javafx.application.Platform;
import javafx.scene.control.ComboBox;

public class WebBridgeImpl {
    private final UiUtilities uiUtilities;
    private final SearchUtilities searchUtilities;

    public WebBridgeImpl(UiUtilities uiUtilities, SearchUtilities searchUtilities) {
        this.searchUtilities = searchUtilities;
        this.uiUtilities = uiUtilities;
    }

    // Called when a tag is clicked

    public void onNoteLinkClicked(String noteTitle) {
        System.out.println("JS to Java bridge received title: " + noteTitle);
        Platform.runLater(() -> uiUtilities.handleNoteLinkClick(noteTitle));
    }

    // Modify WebBridgeImpl to clear search and apply tag filter
    public void onTagClicked(String tag) {
        Platform.runLater(() -> {
            String cleanTag = tag.startsWith("#") ? tag.substring(1) : tag;

            // If the tag is already selected, prevent unnecessary filtering
            if (searchUtilities.getSelectedTags().contains(cleanTag)) {
                return;
            }

            // Locate an empty ComboBox or add a new one if necessary
            ComboBox<String> targetComboBox = searchUtilities.getTagComboBoxes().stream()
                    .filter(cb -> cb.getValue() == null)
                    .findFirst()
                    .orElseGet(() -> {
                        searchUtilities.addTagComboBox();  // Add new ComboBox if none are available
                        return searchUtilities.tagComboBoxes.get(searchUtilities.getTagComboBoxes().size() - 1);
                    });

            // Set the selected value and trigger UI update
            targetComboBox.setValue(cleanTag);
            searchUtilities.handleTagSelection(targetComboBox);
        });
    }
}