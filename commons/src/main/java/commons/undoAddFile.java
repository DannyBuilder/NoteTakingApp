package commons;

public class undoAddFile extends UndoItem{
    /**
     * Undo add file constructor
     * @param file added
     * @param id of the note
     */
    public undoAddFile(EmbeddedFile file, long id) {
        super(id);
        this.description = "Added File " + file.getName();
        this.file = file;
    }
}
