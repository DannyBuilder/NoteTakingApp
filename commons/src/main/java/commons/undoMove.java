package commons;

public class undoMove extends UndoItem{
    /**
     * undo move constructor
     * @param position that the note was moved from
     * @param id of the note
     */
    public undoMove(int position, long id) {
        super(id);
        this.description = "Note moved from position " + position;
        this.position = position;
    }
}
