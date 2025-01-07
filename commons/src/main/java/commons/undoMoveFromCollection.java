package commons;

public class undoMoveFromCollection extends UndoItem{
    /**
     * undo Move from Collection constructor
     * @param collection that the note was moved from
     * @param id of the corresponding note
     */
    public undoMoveFromCollection(Collection collection, long id) {
        super(id);
        this.description = "Note moved from Collection " + collection.getName();
        this.collection = collection;
    }
}
