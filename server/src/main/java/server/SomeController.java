package server;

import commons.EmbeddedFile;
import commons.Note;
import commons.Collection;
import org.springframework.http.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import server.database.NoteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/notes")
public class SomeController {

    private NoteRepository db ;

    /**
     * This method is used to post a note on DB
     * @param n
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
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
     */
    @DeleteMapping
    @ResponseBody
    public void deleteAllNotes() {
        db.deleteAll(); // Deletes all notes
        ResponseEntity.ok().build();
    }

    /**
     * Deletes a note from the database.
     * @param id - id of the note
     */
    @ResponseBody
    @DeleteMapping("/{id}")
    public void deleteNote(@PathVariable Long id) {
        if (db.existsById(id)) {
            db.deleteById(id);
        }
    }

    /**
     * Gets a specific note by id
     * @param id - id of the note
     * @return - returns the Note object
     */
    @GetMapping("/{id}")
    @ResponseBody
    public Note getNote(@PathVariable Long id) {
        return db.findById(id).orElse(null);
    }

    /**
     * Gets a specific collection by note ID (depreciated)
     * @param id id of the note whose parent Collection should be returned
     * @return returns collection 
     */
    @GetMapping("/c/{id}")
    @ResponseBody
    public Collection getCollection(@PathVariable Long id) {
        Note note = db.findById(id).orElse(null);
        return note.getCollection();
    }


    /**
     * Updates a position of the note
     * @param id
     * @param updatedNote
     * @return
     */
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public void updateNote(@PathVariable Long id, @RequestBody Note updatedNote) {
        Optional<Note> noteToUpdate = db.findById(id);
        if(noteToUpdate.isEmpty()){return;}
        Note updated = noteToUpdate.get();
        updated.setPosition(updatedNote.getPosition());
        db.save(updated);
    }

    /**
     * Embeds a file into a note with the specified ID.
     * @param id   The ID of the note to embed the file into.
     * @param file The file to be embedded.
     * @return A {@link ResponseEntity} containing the embedded file details
     *         or an error message.
     */
    @PutMapping("/{id}/embed-file")
    @ResponseBody
    public ResponseEntity<?> embedFile(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        Optional<Note> noteOptional = db.findById(id);
        if (noteOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        try {
            Note note = noteOptional.get();

            // Create and populate the EmbeddedFile
            EmbeddedFile embeddedFile = new EmbeddedFile();
            embeddedFile.setName(file.getOriginalFilename());
            embeddedFile.setType(file.getContentType());
            embeddedFile.setContent(file.getBytes());

            if (note.getEmbeddedFiles() == null) {
                note.setEmbeddedFiles(new ArrayList<>());
            }
            note.getEmbeddedFiles().add(embeddedFile);

            // Save the note and embedded files
            db.save(note);

            // Get the most recently added file
            EmbeddedFile savedFile = note.getEmbeddedFiles().get(note.getEmbeddedFiles().size() - 1);

            // Return the saved file with its ID
            return ResponseEntity.ok(savedFile);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error uploading file: " + e.getMessage());
        }
    }

    /**
     * Renames an embedded file within a note.
     * @param id      The ID of the note containing the file.
     * @param payload A map containing the old and new file names:
     *                - "oldName": the current name of the file.
     *                - "newName": the desired new name of the file.
     * @return A {@link ResponseEntity} containing the updated file details
     *         or an error message.
     */
    @PutMapping("/{id}/embed-file/rename")
    public ResponseEntity<?> renameFile(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        String oldName = payload.get("oldName");
        String newName = payload.get("newName");

        Optional<Note> noteOptional = db.findById(id);
        if (noteOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Note note = noteOptional.get();

        // Find the file to rename
        EmbeddedFile fileToRename = note.getEmbeddedFiles().stream()
                .filter(file -> file.getName().equals(oldName))
                .findFirst()
                .orElse(null);

        if (fileToRename == null) {
            return ResponseEntity.badRequest().body("File with the name " + oldName + " not found.");
        }

        // Update the file name
        fileToRename.setName(newName);

        // Save the updated note
        db.save(note);

        // Return the newly added file details (including ID)
        EmbeddedFile savedFile = note.getEmbeddedFiles().get(note.getEmbeddedFiles().size() - 1);
        return ResponseEntity.ok(savedFile);
    }

    /**
     * Deletes an embedded file from a note.
     * @param id       The ID of the note from which the file should be deleted.
     * @param fileName The name of the file to be deleted.
     * @return A {@link ResponseEntity} indicating the result of the delete operation.
     */
    @DeleteMapping("/{id}/embed-file")
    public ResponseEntity<?> deleteFile(@PathVariable Long id, @RequestBody String fileName) {
        Optional<Note> noteOptional = db.findById(id);
        if (noteOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Note note = noteOptional.get();

        // Find and remove the file
        EmbeddedFile fileToDelete = note.getEmbeddedFiles().stream()
                .filter(file -> file.getName().equals(fileName))
                .findFirst()
                .orElse(null);

        if (fileToDelete == null) {
            return ResponseEntity.badRequest().body("File with the name " + fileName + " not found.");
        }
        note.getEmbeddedFiles().remove(fileToDelete);

        // Save the updated note
        db.save(note);

        return ResponseEntity.ok().build();
    }
}
