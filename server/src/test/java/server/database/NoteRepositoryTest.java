package server.database;

import commons.EmbeddedFile;
import commons.Note;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

public class NoteRepositoryTest implements NoteRepository {
    public final List<Note> notes = new ArrayList<>();

    @Override
    public void flush() {

    }

    @Override
    public <S extends Note> S saveAndFlush(S entity) {
        return null;
    }

    @Override
    public <S extends Note> List<S> saveAllAndFlush(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public void deleteAllInBatch(Iterable<Note> entities) {

    }

    @Override
    public void deleteAllByIdInBatch(Iterable<Long> longs) {

    }

    @Override
    public void deleteAllInBatch() {

    }

    @Override
    public Note getOne(Long aLong) {
        return null;
    }

    @Override
    public Note getById(Long aLong) {
        return notes.stream().filter(n -> n.getId() == aLong).findFirst().orElse(null);
    }

    @Override
    public Note getReferenceById(Long aLong) {
        return null;
    }

    @Override
    public <S extends Note> Optional<S> findOne(Example<S> example) {
        return Optional.empty();
    }

    @Override
    public <S extends Note> List<S> findAll(Example<S> example) {
        return List.of();
    }

    @Override
    public <S extends Note> List<S> findAll(Example<S> example, Sort sort) {
        return List.of();
    }

    @Override
    public <S extends Note> Page<S> findAll(Example<S> example, Pageable pageable) {
        return null;
    }

    @Override
    public <S extends Note> long count(Example<S> example) {
        return 0;
    }

    @Override
    public <S extends Note> boolean exists(Example<S> example) {
        return false;
    }

    @Override
    public <S extends Note, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        return null;
    }

    @Override
    public <S extends Note> S save(S entity) {
        notes.add(new Note());
        return entity;
    }

    @Override
    public <S extends Note> List<S> saveAll(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public Optional<Note> findById(Long aLong) {
        return notes.stream().filter(note -> note.getId() == aLong).findFirst();
    }

    @Override
    public boolean existsById(Long aLong) {
        return notes.stream().anyMatch(note -> note.getId() == aLong);
    }

    @Override
    public List<Note> findAll() {
        return notes;
    }

    @Override
    public List<Note> findAllById(Iterable<Long> longs) {
        return List.of();
    }

    @Override
    public long count() {
        return 0;
    }

    @Override
    public void deleteById(Long aLong) {

    }

    @Override
    public void delete(Note entity) {

    }

    @Override
    public void deleteAllById(Iterable<? extends Long> longs) {

    }

    @Override
    public void deleteAll(Iterable<? extends Note> entities) {

    }

    @Override
    public void deleteAll() {
        notes.removeAll(notes);
    }

    @Override
    public List<Note> findAll(Sort sort) {
        return List.of();
    }

    @Override
    public Page<Note> findAll(Pageable pageable) {
        return null;
    }

    @Override
    public Optional<Note> findByTitle(String title) {
        return notes.stream().filter(note -> note.getTitle().equals(title)).findFirst();
    }

    @Override
    public List<Note> findDistinctByTagsNameIn(List<String> tagNames) {
        Note note = new Note();
        note.setId(1L);
        note.setText("This is a note");
        note.setTitle("title");

        // Returning a list with note for the given tag names
        return List.of(note);
    }

    @Override
    public List<Note> findNotesByEmbeddedFile(EmbeddedFile file) {
        // Placeholder implementation for testing purposes
        return notes.stream()
                .filter(note -> note.getEmbeddedFiles() != null && note.getEmbeddedFiles().contains(file))
                .toList();
    }
}