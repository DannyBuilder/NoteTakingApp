package server;

import commons.Note;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import server.database.NoteRepository;

import java.util.List;

@Controller
@RequestMapping("/notes")
public class SomeController {

    private NoteRepository db ;

    /**
     * This method is used to post a note on DB
     * @param n
     */
    @PostMapping
    @ResponseBody
    public void fileDB(@RequestBody Note n) {
        db.save(n);
    }

    /**
     * This method is used to retrieve all entities of type Note from the db
     * @return returns a list of Notes
     */
    @GetMapping
    @ResponseBody
    public List<Note> getNotes() {
        return db.findAll();
    }

    /**
     * constructor
     * @param db
     */
    public SomeController (NoteRepository db) {
        this.db = db;
    }


    /**
     * Deletes all notes from the database.
     * @return HTTP 200 once all notes are deleted.
     */
    @DeleteMapping("/notes")
    @ResponseBody
    public ResponseEntity<Void> deleteAllNotes() {
        db.deleteAll(); // Deletes all notes
        return ResponseEntity.ok().build();
    }
}
