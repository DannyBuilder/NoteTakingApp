package commons;

public class undoRenameNote{

    private UndoItem undo;

    /**
     * undo Rename Note
     * @param value previous name
     * @param id of the note
     */
    public undoRenameNote(String value, long id) {
        this.undo = new UndoItem();
        this.undo.description = "Note renamed from " + value;
        this.undo.oldName = value;
        this.undo.note = id;
        this.undo.type = "renameNote";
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
