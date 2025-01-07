package commons;

public class undoRenameNote extends UndoItem{
    /**
     * undo Rename Note
     * @param value previous name
     * @param id of the note
     */
    public undoRenameNote(String value, long id) {
        super(id);
        this.description = "Note renamed from " + value;
        this.value = value;
    }
}
