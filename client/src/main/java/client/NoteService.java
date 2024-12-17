package client;

import commons.Note;

import commons.Tag;
import javafx.collections.ObservableList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import server.database.NoteRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NoteService {

    /**
     * Filters notes based on the search query.
     *
     * @param notes       The list of notes to filter.
     * @param searchQuery The string to filter on.
     * @return A list of notes matching the search query.
     */
    public ObservableList<Note> filtering(ObservableList<Note> notes, String searchQuery) {
        return notes.filtered(note -> {
            String title = note.getTitle();
            String text = note.getText();
            return (title != null && title.contains(searchQuery)) ||
                    (text != null && text.contains(searchQuery));
        });
    }

    /**
     * This method receives a note and a string for which to search in
     * the text of the note. Then it highlights every place where
     * the searchQuery is found except if it is not wrapped with
     * () - because this is an url for a file and we do not want
     * to mess that up
     *
     * @param note        A note on which to highlight the text
     * @param searchQuery the string which needs to be highlighted
     * @return String with the highlighted string
     */
    public String highlightTextInNotes(Note note, String searchQuery) {

        String noteText = note.getText();
        StringBuffer highlightedText = new StringBuffer();

        if (noteText != null && noteText.contains(searchQuery)) {
            // Regex to check if the search query is fully enclosed in parentheses
            Pattern pattern = Pattern.compile(
                    "\\([^)]*" + Pattern.quote(searchQuery) +
                            "[^)]*\\)|(" + Pattern.quote(searchQuery) + ")"
            );
            Matcher matcher = pattern.matcher(noteText);

            while (matcher.find()) {
                // If the search query is within parentheses, leave it unchanged
                if (matcher.group(1) != null) {
                    matcher.appendReplacement(highlightedText, "<mark>"
                            + matcher.group(1) + "</mark>");
                } else {
                    matcher.appendReplacement(highlightedText, matcher.group(0));
                }
            }
            matcher.appendTail(highlightedText);
        }
        if (highlightedText.toString().equals("")) {
            return noteText;
        }
        return highlightedText.toString();
    }

}