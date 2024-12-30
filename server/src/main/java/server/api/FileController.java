package server.api;

import commons.EmbeddedFile;
import commons.Note;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import server.database.FileRepository;
import server.database.NoteRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/files")
public class FileController {

    private final FileRepository fileRepository;
    private final NoteRepository noteRepository;

    public FileController(FileRepository fileRepository, NoteRepository noteRepository) {
        this.fileRepository = fileRepository;
        this.noteRepository = noteRepository;
    }

    @PostMapping("/{noteId}")
    public ResponseEntity<EmbeddedFile> uploadFile(@PathVariable Long noteId, @RequestParam("file") MultipartFile file) {
        Optional<Note> noteOptional = noteRepository.findById(noteId);
        if (noteOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        try {
            EmbeddedFile embeddedFile = new EmbeddedFile();
            embeddedFile.setName(file.getOriginalFilename());
            embeddedFile.setType(file.getContentType());
            embeddedFile.setContent(file.getBytes());

            EmbeddedFile savedFile = fileRepository.save(embeddedFile);

            Note note = noteOptional.get();
            note.getEmbeddedFiles().add(savedFile);
            noteRepository.save(note);

            return ResponseEntity.ok(savedFile);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> deleteFile(@PathVariable Long fileId) {
        try {
            Optional<EmbeddedFile> fileOptional = fileRepository.findById(fileId);
            if (fileOptional.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            // Remove file from associated notes, if any
            EmbeddedFile file = fileOptional.get();
            List<Note> notesWithFile = noteRepository.findNotesByEmbeddedFile(file);
            for (Note note : notesWithFile) {
                note.getEmbeddedFiles().remove(file);
                noteRepository.save(note);
            }

            // Delete the file from the repository
            fileRepository.delete(file);

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace(); // Log stack trace for debugging
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


    @PutMapping("/{fileId}/rename")
    public ResponseEntity<EmbeddedFile> renameFile(@PathVariable Long fileId, @RequestBody String newName) {
        Optional<EmbeddedFile> fileOptional = fileRepository.findById(fileId);
        if (fileOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        EmbeddedFile file = fileOptional.get();
        file.setName(newName);
        fileRepository.save(file);

        return ResponseEntity.ok(file);
    }

    @GetMapping("/{fileId}/download")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long fileId) {
        Optional<EmbeddedFile> fileOptional = fileRepository.findById(fileId);
        if (fileOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        EmbeddedFile file = fileOptional.get();

        String fileName = file.getName();
        String mimeType = file.getType(); // The stored MIME type, e.g., "image/jpeg"
        System.out.println(mimeType);

        // Derive the correct extension from the MIME type
        String extension = mimeType.substring(mimeType.lastIndexOf("/") + 1);
        if (!fileName.endsWith("." + extension)) {
            fileName = fileName + "." + extension; // Append the correct extension
        }

        // Return the file content with proper headers
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType(mimeType)) // Set the MIME type explicitly
                .body(file.getContent());
    }

    @GetMapping("/{fileId}/preview")
    public ResponseEntity<byte[]> previewFile(@PathVariable Long fileId) {
        Optional<EmbeddedFile> fileOptional = fileRepository.findById(fileId);
        if (fileOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        EmbeddedFile file = fileOptional.get();
        if (!file.getType().startsWith("image/")) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.getType()))
                .body(file.getContent());
    }

    @GetMapping("/{fileId}")
    public ResponseEntity<EmbeddedFile> getFileMetadata(@PathVariable Long fileId) {
        Optional<EmbeddedFile> fileOptional = fileRepository.findById(fileId);
        if (fileOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        EmbeddedFile file = fileOptional.get();
        return ResponseEntity.ok(file); // Return the file metadata
    }


}