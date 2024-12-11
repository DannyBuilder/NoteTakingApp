package commons ;
import jakarta.persistence.*;


import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Entity
public class Note {
    //The generated ID will be set as a unique number after posting on DB
    @Id
    @GeneratedValue( strategy = GenerationType.AUTO)
    private long id;

    private String title;
    private String text;
    private int position;

    @ManyToMany
    private Set<Tag> tags = new HashSet<>();


    @ManyToOne
    @JoinColumn(name = "collection_id")
    private Collection collection;

    /**
     * A default constructor - Make sure that the code compiles
     * after creating any other constructors for this entity!!!
     */
    public Note() {  }

    /**
     * A regular getter
     * @return title
     */
    public String getTitle() {
        return title;
    }


    /**
     * A regular getter
     * @return text
     */
    public String getText() {
        return text;
    }

    /**
     * A regular setter for title
     * @param title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * A regular setter for text
     * @param text
     */
    public void setText(String text) {
        this.text = text;
    }


    /**
     * A setter for id. Only use for testing!
     * @param id
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * A regular getter
     * @return id
     */
    public long getId() {
        return id;
    }

    /**
     * A setter for position
     * @param position
     */
    public void setPosition(int position) {
        this.position = position;
    }

    /**
     * A regular getter
     *
     * @return position
     */
    public int getPosition() {
        return position;
    }


    /**
     * A regular setter for collection
     * @param collection
     */
    public void setCollection(Collection collection) {
        this.collection = collection;
    }

    /**
     *A regular getter for collection
     * @return collection of the note
     */
    public Collection getCollection() {
        return collection;
    }


    /**
     * A regular equals method based on ID of the note
     * @return A boolean representing whether the object are equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Note note = (Note) o;
        return id == note.id;
    }

    /**
     * Hashcode
     * @return hashcode for the Note
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    /**
     * A to String method
     * @return a readable String representing the Note
     */
    @Override
    public String toString() {
        return "Note:" +
                "\ntitle: " + title +
                "\ntext: " + text +
                '\n';
    }


    public Set<Tag> getTags() {
        return tags;
    }

    public void addTag(Tag tag) {
        tags.add(tag);
        tag.getNotes().add(this);
    }

    public void removeTag(Tag tag) {
        tags.remove(tag);
        tag.getNotes().remove(this);
    }

    public void setTags(Set<Tag> tags) {
        this.tags = tags;
    }
}


