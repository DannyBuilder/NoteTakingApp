package commons;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


@JsonIdentityInfo(generator = ObjectIdGenerators.IntSequenceGenerator.class, property = "@id")
@Entity
@Table(name = "Content")
public class Content {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long contentID;

    @Column(length = 500)
    private String text;

    @Column(name = "file_path", nullable = true, length = 255)
    private String filePath;

    @Column(name = "image_path", nullable = true, length = 255)
    private String imagePath;

    @ManyToMany
    @JoinTable(
            name = "Content_Tags",
            joinColumns = @JoinColumn(name = "content_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();


    public Content() {

    }
    public Content(String text) {
        this.text = text;
    }

    public Content(String text, String filePath, String imagePath) {
        this.text = text;
        this.filePath = filePath;
        this.imagePath = imagePath;
    }

    public Content(String text, Set<Tag> tags) {
        this.text = text;
        this.tags = tags;
    }

    public Content(String text, String filePath, String imagePath, Set<Tag> tags) {
        this.text = text;
        this.filePath = filePath;
        this.imagePath = imagePath;
        this.tags = tags;
    }



    /**
     * This method processes the input text and replaces all hashtags with corresponding Markdown links.
     *
     * It first defines a regex pattern that matches hashtags in the text. Then it goes through the text and replaces
     * each found hashtag with a Markdown link that leads to the "/tag/" page followed by the name of the tag.
     *
     * @param text The input string containing hashtags.
     * @return String This returns the processed string with hashtags replaced by Markdown links.
     */

    private String replaceTagsWithMarkdownLinks(String text) {
        Pattern pattern = Pattern.compile("(\\s|^)#(\\w+)");
        Matcher matcher = pattern.matcher(text);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            // Matched hashtags are replaced by Markdown links
            matcher.appendReplacement(sb, " [" + matcher.group(2) + "](/tag/" + matcher.group(2) + ")");
        }

        matcher.appendTail(sb);
        return sb.toString();
    }


    public Long getContentID() {
        return contentID;
    }

    public void setContentID(Long contentID) {
        this.contentID = contentID;
    }

    public String getText() {
        return text;
    }

    public Set<Tag> getTags() {
        return tags;
    }

    public void setTags(Set<Tag> tags) {
        this.tags = tags;
    }

    public void setText(String text) {
        this.text = replaceTagsWithMarkdownLinks(text);
    }


    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Content content = (Content) o;
        return Objects.equals(contentID, content.contentID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contentID);
    }

    @Override
    public String toString() {
        return "Content{" +
                "contentID=" + contentID +
                ", text='" + text + '\'' +
                ", filePath='" + filePath + '\'' +
                ", imagePath='" + imagePath + '\'' +
                '}';
    }
}

