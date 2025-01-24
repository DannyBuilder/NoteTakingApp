package commons;

public class UndoAddFile {

    private UndoItem undo;

    /**
     * Undo add file constructor
     * @param file added
     * @param id of the note
     */
    public UndoAddFile(EmbeddedFile file, long id) {
        this.undo = new UndoItem();
        this.undo.description = "Added File " + file.getName();
        this.undo.fileId = file.getId();
        this.undo.note = id;
        this.undo.setType("addFile");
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
