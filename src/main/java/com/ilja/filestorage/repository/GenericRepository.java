package com.ilja.filestorage.repository;

import java.util.List;
import java.util.Optional;

public interface GenericRepository<T> {
    T save(T entity);

    Optional<T> findById(Integer id);

    List<T> findAll();

    void deleteById(Integer id);
}