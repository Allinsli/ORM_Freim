package org.example.orm.service;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.example.orm.exception.ApiException;

public abstract class CrudService<E,D> {
    protected final JpaRepository<E,Long> repo;

    protected CrudService(JpaRepository<E,Long> repo) {
        this.repo = repo;
    }

    protected abstract E newEntity();
    protected abstract void apply(E e, D d);
    protected abstract Map<String,Object> view(E e);

    public static <T> T require(JpaRepository<T,Long> r, Long id) {
        return r.findById(id).orElseThrow(() ->
            new ApiException(HttpStatus.NOT_FOUND, "Record not found: " + id));
    }

    public static Map<String,Object> map(Object... values) {
        Map<String,Object> result = new LinkedHashMap<>();
        for (int i=0; i<values.length; i+=2) {
            result.put((String)values[i], values[i+1]);
        }
        return result;
    }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> list() {
        return repo.findAll(Sort.by("id")).stream().map(this::view).toList();
    }

    @Transactional(readOnly=true)
    public Map<String,Object> get(Long id) {
        return view(require(repo,id));
    }

    @Transactional
    public Map<String,Object> create(D d) {
        E e = newEntity();
        apply(e,d);
        return view(repo.saveAndFlush(e));
    }

    @Transactional
    public Map<String,Object> update(Long id,D d) {
        E e = require(repo,id);
        apply(e,d);
        return view(repo.saveAndFlush(e));
    }

    @Transactional
    public void delete(Long id) {
        repo.delete(require(repo,id));
        repo.flush();
    }
}