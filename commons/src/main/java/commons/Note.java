package commons ;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
public class Note {
    //The generated ID will be set as a unique number after posting on DB
    @Id
    @GeneratedValue( strategy = GenerationType.AUTO)
    private long id;

    private String title;
    private String text;
    private int position;

    @ManyToOne
    @JsonBackReference
    //@JoinColumn(name = "collection_id")
    private Collection collection;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EmbeddedFile> embeddedFiles = new ArrayList<>();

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
     * A setter for setting the collection
     *
     * @param collection collection
     */
    public void setCollection(Collection collection) {
        this.collection = collection;
    }

    /**
     * A getter for getting the collection
     *
     * @return collection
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

    /**
     * Gets the list of embedded files associated with the note.
     * @return A {@link List} of {@link EmbeddedFile} objects.
     */
    public List<EmbeddedFile> getEmbeddedFiles() {
        return embeddedFiles;
    }

    /**
     * Sets the list of embedded files associated with the note.
     * @param embeddedFiles A {@link List} of {@link EmbeddedFile} objects to associate with the note.
     */
    public void setEmbeddedFiles(List<EmbeddedFile> embeddedFiles) {
        this.embeddedFiles = embeddedFiles;
    }

}


