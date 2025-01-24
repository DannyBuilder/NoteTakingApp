package commons;

public class UndoRenameNote {

    private UndoItem undo;

    /**
     * undo Rename Note
     * @param value previous name
     * @param id of the note
     */
    public UndoRenameNote(String value, long id) {
        this.undo = new UndoItem();
        this.undo.description = "Note renamed from " + value;
        this.undo.oldName = value;
        this.undo.note = id;
        this.undo.setType("renameNote");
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
