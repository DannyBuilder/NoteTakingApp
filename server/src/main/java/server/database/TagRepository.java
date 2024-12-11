package server.database;

import commons.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

    // Find a tag by name
    Optional<Tag> findByName(String name);

    // Find all tags with a color
    List<Tag> findByColor(String color);

    // Check if a tag with the given name exists
    boolean existsByName(String name);



}
