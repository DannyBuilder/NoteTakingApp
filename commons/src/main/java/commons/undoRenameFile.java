package commons;

public class undoRenameFile{

    private UndoItem undo;


    /**
     * Undo rename file constructor
     *
     * @param file  renamed
     * @param value stores the previous name of the file
     * @param id
     */
    public undoRenameFile(EmbeddedFile file, String value, long id) {
        this.undo = new UndoItem();
        this.undo.description = "File " + file.getId() + " renamed from " + value;
        this.undo.fileId = file.getId();
        this.undo.oldName = value;
        this.undo.note = id;
        this.undo.type = "renameFile";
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


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof undoRenameFile)) return false;
        if (!super.equals(o)) return false;

        undoRenameFile that = (undoRenameFile) o;
        return Objects.equals(file, that.file) &&
                Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), file, value);
    }
}
