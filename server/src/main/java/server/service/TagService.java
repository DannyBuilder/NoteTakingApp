package server.service;

import commons.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import server.database.TagRepository;

import java.util.List;

@Service
public class TagService {

    @Autowired
    private TagRepository tagRepository;

    // Create or retrieve a tag
    public Tag getOrCreateTag(String name, String color) {
        return tagRepository.findByName(name)
                .orElseGet(() -> tagRepository.save(new Tag(name, color)));
    }

    // Get all tags with a specific color
    public List<Tag> getTagsByColor(String color) {
        return tagRepository.findByColor(color);
    }

    // Check if a tag exists by name
    public boolean doesTagExist(String name) {
        return tagRepository.existsByName(name);
    }

}

