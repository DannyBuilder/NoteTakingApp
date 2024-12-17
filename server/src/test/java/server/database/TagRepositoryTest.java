//package server.database;
//
//import commons.Tag;
//import org.springframework.data.domain.Example;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.domain.Sort;
//import org.springframework.data.repository.query.FluentQuery;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Optional;
//import java.util.function.Function;
//
//public class TagRepositoryTest implements TagRepository {
//
//    private final List<Tag> tags = new ArrayList<>();
//
//    @Override
//    public List<Tag> findAll() {
//        return tags;
//    }
//
//    @Override
//    public List<Tag> findAllById(Iterable<Long> longs) {
//        List<Tag> result = new ArrayList<>();
//        longs.forEach(id -> tags.stream().filter(tag -> tag.getId().equals(id)).forEach(result::add));
//        return result;
//    }
//
//    @Override
//    public long count() {
//        return tags.size();
//    }
//
//    @Override
//    public void deleteById(Long aLong) {
//        tags.removeIf(tag -> tag.getId().equals(aLong));
//    }
//
//    @Override
//    public void delete(Tag entity) {
//        tags.remove(entity);
//    }
//
//    @Override
//    public void deleteAllById(Iterable<? extends Long> longs) {
//        longs.forEach(this::deleteById);
//    }
//
//    @Override
//    public void deleteAll(Iterable<? extends Tag> entities) {
//        entities.forEach(this::delete);
//    }
//
//    @Override
//    public void deleteAll() {
//        tags.clear();
//    }
//
//    @Override
//    public <S extends Tag> S save(S entity) {
//        tags.add(entity);
//        return entity;
//    }
//
//    @Override
//    public <S extends Tag> List<S> saveAll(Iterable<S> entities) {
//        entities.forEach(this::save);
//        return (List<S>) tags;
//    }
//
//    @Override
//    public Optional<Tag> findById(Long aLong) {
//        return tags.stream().filter(tag -> tag.getId().equals(aLong)).findFirst();
//    }
//
//    @Override
//    public boolean existsById(Long aLong) {
//        return tags.stream().anyMatch(tag -> tag.getId().equals(aLong));
//    }
//
//    @Override
//    public Optional<Tag> findByName(String name) {
//        return tags.stream().filter(tag -> tag.getName().equals(name)).findFirst();
//    }
//
//    @Override
//    public List<Tag> findByColor(String color) {
//        List<Tag> result = new ArrayList<>();
//        tags.stream().filter(tag -> tag.getColor().equals(color)).forEach(result::add);
//        return result;
//    }
//
//    @Override
//    public boolean existsByName(String name) {
//        return tags.stream().anyMatch(tag -> tag.getName().equals(name));
//    }
//
//    @Override
//    public void flush() {
//
//    }
//
//    @Override
//    public <S extends Tag> S saveAndFlush(S entity) {
//        save(entity);
//        flush();
//        return entity;
//    }
//
//    @Override
//    public <S extends Tag> List<S> saveAllAndFlush(Iterable<S> entities) {
//        return null;
//    }
//
//    @Override
//    public void deleteAllInBatch(Iterable<Tag> entities) {
//
//    }
//
//    @Override
//    public void deleteAllByIdInBatch(Iterable<Long> longs) {
//
//    }
//
//    @Override
//    public void deleteAllInBatch() {
//
//    }
//
//    @Override
//    public Tag getOne(Long aLong) {
//        return findById(aLong).orElse(null);
//    }
//
//    @Override
//    public Tag getById(Long aLong) {
//        return getOne(aLong);
//    }
//
//    @Override
//    public Tag getReferenceById(Long aLong) {
//        return getOne(aLong);
//    }
//
//    @Override
//    public <S extends Tag> Optional<S> findOne(Example<S> example) {
//        return Optional.empty();
//    }
//
//    @Override
//    public <S extends Tag> List<S> findAll(Example<S> example) {
//        return null;
//    }
//
//    @Override
//    public <S extends Tag> List<S> findAll(Example<S> example, Sort sort) {
//        return null;
//    }
//
//    @Override
//    public <S extends Tag> Page<S> findAll(Example<S> example, Pageable pageable) {
//        return null;
//    }
//
//    @Override
//    public <S extends Tag> long count(Example<S> example) {
//        return 0;
//    }
//
//    @Override
//    public <S extends Tag> boolean exists(Example<S> example) {
//        return false;
//    }
//
//    @Override
//    public <S extends Tag, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
//        return null;
//    }
//
//    @Override
//    public List<Tag> findAll(Sort sort) {
//        return null;
//    }
//
//    @Override
//    public Page<Tag> findAll(Pageable pageable) {
//        return null;
//    }
//
//}
