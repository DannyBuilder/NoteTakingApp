package client;

public class WebBridgeImpl {
    private final NoteController controller;

    public WebBridgeImpl(NoteController controller) {
        this.controller = controller;
    }

    // Called when a tag is clicked
    public void onTagClicked(String tag) {
        System.out.println("Tag clicked: #" + tag);
        controller.filterNotesByTag(tag);
    }
}