package commons;

public class UndoMoveFromCollection {

    private UndoItem undo;

    /**
     * undo Move from Collection constructor
     * @param collection that the note was moved from
     * @param id of the corresponding note
     */
    public UndoMoveFromCollection(Collection collection, long id) {
        this.undo = new UndoItem();
        this.undo.description = "Note moved from Collection " + collection.getName();
        this.undo.collectionId = collection.getId();
        this.undo.note = id;
        this.undo.setType("moveCol");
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
