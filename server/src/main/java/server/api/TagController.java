package server.api;

import commons.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.TagRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    @Autowired
    private TagRepository tagRepository;

    // Get all tags
    @GetMapping
    public ResponseEntity<List<Tag>> getAllTags() {
        return new ResponseEntity<>(tagRepository.findAll(), HttpStatus.OK);
    }

    // Get a specific tag
    @GetMapping("/{id}")
    public ResponseEntity<Tag> getTagById(@PathVariable(value = "id") Long tagId) {
        Optional<Tag> tag = tagRepository.findById(tagId);
        return tag.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // Create a new tag
    @PostMapping
    public ResponseEntity<Tag> createTag(@RequestBody Tag tag) {
        return new ResponseEntity<>(tagRepository.save(tag), HttpStatus.CREATED);
    }

    // Update a tag
    @PutMapping("/{id}")
    public ResponseEntity<Tag> updateTag(@PathVariable(value = "id") Long tagId, @RequestBody Tag tagDetails) {
        Optional<Tag> tag = tagRepository.findById(tagId);
        if (tag.isPresent()) {
            Tag updatedTag = tag.get();
            updatedTag.setName(tagDetails.getName());
            updatedTag.setColor(tagDetails.getColor());
            tagRepository.save(updatedTag);
            return new ResponseEntity<>(updatedTag, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Delete a tag
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable(value = "id") Long tagId) {
        Optional<Tag> tag = tagRepository.findById(tagId);
        if (tag.isPresent()) {
            tagRepository.delete(tag.get());
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}