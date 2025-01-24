package commons;

public class UndoTyping {

    private UndoItem undo;

    /**
     * Undo rename file constructor
     * @param value stores the previous name of the file
     * @param id of the note
     * @param textChanges the number of changes that this undoItem will revert
     */
    public UndoTyping(String value, long id, int textChanges) {
        this.undo = new UndoItem();
        this.undo.description = "Typing... (" + textChanges + " Note text editing request(s) processed)";
        this.undo.oldName = value;
        this.undo.note = id;
        this.undo.setType("typing");
    }


    /**
     * A getter method
     * @return undoItem
     */
    public UndoItem getUndo() {
        return undo;
    }

    /**
     * A setter method
     * @param undo
     */
    public void setUndo(UndoItem undo) {
        this.undo = undo;
    }
}
