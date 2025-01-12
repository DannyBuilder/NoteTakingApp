package commons;


import java.util.Objects;

public class UndoItem {
    protected String description;
    protected String value;
    protected EmbeddedFile file;
    protected Collection collection;
    protected int position;
    protected long id;

    /**
     * Constructor
     * @param id of the corresponding note
     */
    public UndoItem(long id) {
        this.id = id;
    }

    /**
     * A regular getter
     * @return value
     */
    public String getValue() {
        return value;
    }

    /**
     * A regular getter
     * @return file
     */
    public EmbeddedFile getFile() {
        return file;
    }

    /**
     * A regular getter
     * @return collection
     */
    public Collection getCollection() {
        return collection;
    }

    /**
     * A regular getter
     * @return position
     */
    public int getPosition() {
        return position;
    }

    /**
     * A regular getter
     * @return id
     */
    public long getId() {
        return id;
    }

    /**
     * A regular getter
     * @return description
     */
    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "UndoItem{" +
                "id=" + id +
                ", description=" + description +
                ", value=" + value +
                ", file=" + (file != null ? file.getName() : "null") +
                ", collection=" + (collection != null ? collection.getName() : "null") +
                ", position=" + position +
                '}';
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UndoItem undoItem = (UndoItem) o;
        return position == undoItem.position &&
                id == undoItem.id &&
                Objects.equals(description, undoItem.description) &&
                Objects.equals(value, undoItem.value) &&
                Objects.equals(file, undoItem.file) &&
                Objects.equals(collection, undoItem.collection);
    }

    @Override
    public int hashCode() {
        return Objects.hash(description, value, file, collection, position, id);
    }


}





