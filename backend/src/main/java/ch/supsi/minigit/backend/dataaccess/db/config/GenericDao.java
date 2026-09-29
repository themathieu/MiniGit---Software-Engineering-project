package ch.supsi.minigit.backend.dataaccess.db.config;

import java.util.List;
import java.util.Optional;

/**
 * Generic DAO interface providing standard CRUD operations.
 *
 * @param <T>  Entity type
 * @param <ID> Primary key type
 */
public interface GenericDao<T, ID> {

    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    void delete(T entity);

    void deleteById(ID id);
}
