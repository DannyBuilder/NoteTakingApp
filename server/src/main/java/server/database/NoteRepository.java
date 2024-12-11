package server.database;
import org.springframework.data.jpa.repository.JpaRepository;
import commons.Note;

import java.util.Optional;

public interface NoteRepository extends JpaRepository <Note, Long> {
// empty !
    Optional<Note> findByTitle(String title);

}