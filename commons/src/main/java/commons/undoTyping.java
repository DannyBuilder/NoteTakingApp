package commons;

public class undoTyping extends UndoItem{
    /**
     * Undo rename file constructor
     * @param value stores the previous name of the file
     * @param id of the note
     */
    public undoTyping(String value, long id, int textChanges) {
        super(id);
        this.description = "Typing... (" + textChanges + " Note text editing request(s) processed)";
        this.value = value;
    }
}
