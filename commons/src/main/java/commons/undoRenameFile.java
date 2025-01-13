package commons;

import java.util.Objects;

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
