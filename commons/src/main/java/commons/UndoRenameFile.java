package commons;

public class UndoRenameFile {

    private UndoItem undo;


    /**
     * Undo rename file constructor
     *
     * @param file  renamed
     * @param value stores the previous name of the file
     * @param id
     */
    public UndoRenameFile(EmbeddedFile file, String value, long id) {
        this.undo = new UndoItem();
        this.undo.description = "File " + file.getId() + " renamed from " + value;
        this.undo.fileId = file.getId();
        this.undo.oldName = value;
        this.undo.note = id;
        this.undo.setType("renameFile");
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
