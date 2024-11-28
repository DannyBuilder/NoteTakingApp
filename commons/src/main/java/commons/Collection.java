package commons;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
public class Collection {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    private String name;

    @OneToMany
    private List<Note> notes = new ArrayList<>();

    public Collection() {}

    public Long getId(){
        return id;
    }

    public String getName(){
        return name;
    }

    public void setName(String name){
        this.name = name;
    }

    public List<Note> getNotes(){
        return notes;
    }
    public void setNotes(List<Note> notes){
        this.notes = notes;
    }

    public void addNote(Note note){
        notes.add(note);
        note.setCollection(this);
    }

    public void removeNote(Note note){
        notes.remove(note);
        note.setCollection(null);
    }

    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Collection that = (Collection) o;
        return id == that.id;
    }

    @Override
    public int hashCode(){
        return Objects.hashCode(id);
    }

    @Override
    public String toString(){
        String result = "Collection: " + name + "\nContains following notes:\n";
        for (Note note : notes){
            result += note.toString() + "\n";
        }
        return result;
    }


}
