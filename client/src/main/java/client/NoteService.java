package client;

import commons.Note;

import javafx.collections.ObservableList;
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
            // Match tags or the search query
            Pattern pattern = Pattern.compile(
                    "(<span class='tag'[^>]*?>#?" + Pattern.quote(searchQuery) + "</span>)|" +  // Match existing #tag
                            "(#?" + Pattern.quote(searchQuery) + ")",                                 // Match plain search query
                    Pattern.CASE_INSENSITIVE
            );

            Matcher matcher = pattern.matcher(noteText);

            while (matcher.find()) {
                if (matcher.group(1) != null) {
                    // Existing tag found, apply background-color directly to the span
                    String existingTag = matcher.group(1);
                    matcher.appendReplacement(highlightedText,
                            existingTag.replace("class='tag'", "class='tag' style='background-color: yellow;'"));
                } else if (matcher.group(2) != null) {
                    // Plain search query match, highlight normally
                    matcher.appendReplacement(highlightedText, "<mark>" + matcher.group(2) + "</mark>");
                }
            }
            matcher.appendTail(highlightedText);
        }

        return highlightedText.length() > 0 ? highlightedText.toString() : noteText;
    }




}