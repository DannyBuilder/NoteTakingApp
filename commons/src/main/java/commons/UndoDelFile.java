package commons;

public class UndoDelFile {

    private UndoItem undo;

    /**
     * Undo delete file constructor
     * @param file deleted
     * @param id of the note
     */
    public UndoDelFile(EmbeddedFile file, long id) {
        this.undo = new UndoItem();
        this.undo.description = "Deleted File " + file.getName();
        this.undo.fileId = file.getId();
        this.undo.note = id;
        this.undo.setType("delFile");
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
