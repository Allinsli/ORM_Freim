package org.example.orm.controller;

import jakarta.validation.Valid;
import java.util.*;
import org.example.orm.service.CrudService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

public abstract class CrudController<E,D> {
    protected final CrudService<E,D> service;

    protected CrudController(CrudService<E,D> service) {
        this.service = service;
    }

    @GetMapping
    public List<Map<String,Object>> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public Map<String,Object> get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> create(@Valid @RequestBody D input) {
        return service.create(input);
    }

    @PutMapping("/{id}")
    public Map<String,Object> update(@PathVariable Long id,
                                     @Valid @RequestBody D input) {
        return service.update(id,input);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}