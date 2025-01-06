package commons;

public class undoMoveFromCollection extends UndoItem{
    /**
     * undo Move from Collection constructor
     * @param collection that the note was moved from
     */
    public undoMoveFromCollection(Collection collection, long id) {
        super(id);
        this.description = "Note moved from Collection " + collection.getName();
        this.collection = collection;
    }
}
