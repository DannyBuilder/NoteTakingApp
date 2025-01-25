package commons;




public class UndoMove {

    private UndoItem undo;

    /**
     * undo move constructor
     * @param position that the note was moved from
     * @param id of the note
     */
    public UndoMove(int position, long id) {
        this.undo = new UndoItem();
        this.undo.description = "Note moved from position " + position;
        this.undo.position = position;
        this.undo.note = id;
        this.undo.setType("move");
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
