package commons;

public class undoDelFile extends UndoItem{
    /**
     * Undo delete file constructor
     * @param file deleted
     * @param id of the note
     */
    public undoDelFile(EmbeddedFile file, long id) {
        super(id);
        this.description = "Deleted File " + file.getName();
        this.file = file;
    }
}
