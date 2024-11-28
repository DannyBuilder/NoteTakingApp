package server;

import commons.Collection;
import commons.Note;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import server.database.CollectionRepository;
import server.database.NoteRepository;

import java.util.List;

@Controller
@RequestMapping("/collections")
public class CollectionController {

    private final NoteRepository noteRepository;
    private CollectionRepository cr;

    public CollectionController(CollectionRepository cr, NoteRepository noteRepository) {
        this.cr = cr;
        this.noteRepository = noteRepository;
    }

    @GetMapping
    @ResponseBody
    public List<Collection> getAllCollections(){
        return cr.findAll();
    }

    @PostMapping
    @ResponseBody
    public Collection addCollection(@RequestBody Collection c){
        return cr.save(c);
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public void deleteCollection(@PathVariable Long id){
        cr.deleteById(id);
    }

    @GetMapping("/{id}/notes")
    @ResponseBody
    public List<Note> getNotes(@PathVariable Long id){
        Collection c = cr.findById(id).get();
        return c.getNotes();
    }

    @PostMapping("/{id}/notes/{noteId}")
    @ResponseBody
    public Note addNote(@PathVariable Long id, @PathVariable Long noteId){
        Collection c = cr.findById(id).get();
        Note n = noteRepository.findById(noteId).get();

        n.setCollection(c);
        return noteRepository.save(n);
    }
}
