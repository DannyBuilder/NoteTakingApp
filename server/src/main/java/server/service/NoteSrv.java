package server.service;

import commons.Note;
import commons.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import server.database.NoteRepository;
import server.database.TagRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NoteSrv {

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private NoteRepository noteRepository;

    public Note saveNoteWithTags(Note note) {
        Set<Tag> tags = parseTags(note.getText());

        // Save all the new Tags to the database
        tagRepository.saveAll(tags);

        // Link the tags to the note
        note.setTags(tags);

        // Save the note to the database
        return noteRepository.save(note);
    }

    private Set<Tag> parseTags(String text) {
        Pattern pattern = Pattern.compile("\\B#\\w+"); // Matches hashtags like #tag
        Matcher matcher = pattern.matcher(text);

        Set<Tag> tags = new HashSet<>();
        while (matcher.find()) {
            String tagName = matcher.group().substring(1); // Remove the '#' symbol
            // Fetch or create the Tag entity. For the new tag, just creating it without saving now.
            Tag tag = tagRepository.findByName(tagName)
                    .orElse(new Tag(tagName));
            tags.add(tag);
        }
        return tags;
    }

    public String createLinksInNotes(Note note) {
        String noteText = note.getText();

        Pattern pattern = Pattern.compile("\\[\\[(.*?)\\]\\]");  // Matches [[Any text]]
        Matcher matcher = pattern.matcher(noteText);

        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String linkedNoteTitle = matcher.group(1);
            Optional<Note> optLinkedNote = noteRepository.findByTitle(linkedNoteTitle);

            if (optLinkedNote.isPresent()) {
                Note linkedNote = optLinkedNote.get();
                // Replace [[Any text]] with a URL to the note
                // notes are accessible by http://<server>/notes/<noteId>
                String noteLink = String.format("<a href=\"http://localhost:8080/notes/%d\">%s</a>", linkedNote.getId(), linkedNoteTitle);
                matcher.appendReplacement(sb, noteLink);
            } else {
                // replace [[Title]] with a "Note not found" message
                String notFoundMessage = String.format("[[%s could not be found]]", linkedNoteTitle);
                matcher.appendReplacement(sb, notFoundMessage);
            }
        }
        matcher.appendTail(sb);
        return sb.toString();
    }


    /*
     * This method receives a list of tag names and returns all notes that have at least one of the tags.
     * @param tagNames A list of tag names to search for.
     */
    public List<Note> findNotesByTags(List<String> tagNames) {
        return noteRepository.findDistinctByTagsNameIn(tagNames);
    }
}
