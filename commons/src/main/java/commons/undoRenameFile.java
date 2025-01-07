package commons;

public class undoRenameFile extends UndoItem{

    /**
     * Undo rename file constructor
     * @param file renamed
     * @param value stores the previous name of the file
     * @param id of the note
     */
    public undoRenameFile(EmbeddedFile file, String value, long id) {
        super(id);
        this.description = "File " + file.getId() + " renamed from " + value;
        this.file = file;
        this.value = value;
    }
}
