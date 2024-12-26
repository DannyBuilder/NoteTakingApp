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
     * Highlights occurrences of a search query within the text of a note.
     * The method differentiates between normal text and tags (e.g., #tag) and
     * applies the highlighting accordingly.
     *
     * - If the search query matches an existing tag (wrapped in <span class='tag'>),
     *   the background color of the tag is modified directly.
     * - If the search query appears as plain text, it is wrapped in <mark> tags to
     *   apply highlighting.
     *
     * @param note        The note object containing the text to be searched.
     * @param searchQuery The search string to highlight within the note.
     * @return A string representing the note's text with the search query highlighted.
     *         If no match is found, the original note text is returned.
     */
    public String highlightTextInNotes(Note note, String searchQuery) {
        String noteText = note.getText();
        StringBuffer highlightedText = new StringBuffer();

        if (noteText != null && noteText.contains(searchQuery)) {
            // Match full tags or note links, while preventing partial tag highlighting
            Pattern pattern = Pattern.compile(
                    "(\\[\\[[^\\]]*?" + Pattern.quote(searchQuery) + "[^\\]]*?\\]\\])|" +  // Skip note links like [[pasta]]
                            "(#\\w*" + Pattern.quote(searchQuery) + "\\w*)|" +                      // Match full tags like #StudyMaterial
                            "(<span class='tag'[^>]*?>#?" + Pattern.quote(searchQuery) + "</span>)|" +  // Highlight existing #tag
                            "(" + Pattern.quote(searchQuery) + ")",                                // Allow partial text match (removed \\b)
                    Pattern.CASE_INSENSITIVE
            );

            Matcher matcher = pattern.matcher(noteText);

            while (matcher.find()) {
                if (matcher.group(1) != null) {
                    // Skip note links (e.g., [[pasta]])
                    matcher.appendReplacement(highlightedText, matcher.group(1));
                } else if (matcher.group(2) != null) {
                    // Highlight full matching tag (e.g., #StudyMaterial)
                    matcher.appendReplacement(highlightedText, "<mark>" + matcher.group(2) + "</mark>");
                } else if (matcher.group(3) != null) {
                    // Highlight existing tags with inline style
                    String existingTag = matcher.group(3);
                    matcher.appendReplacement(highlightedText,
                            existingTag.replace("class='tag'", "class='tag' style='background-color: yellow;'"));
                } else if (matcher.group(4) != null) {
                    // Highlight regular text match (outside of tags)
                    matcher.appendReplacement(highlightedText, "<mark>" + matcher.group(4) + "</mark>");
                }
            }
            matcher.appendTail(highlightedText);
        }

        return highlightedText.length() > 0 ? highlightedText.toString() : noteText;
    }





}