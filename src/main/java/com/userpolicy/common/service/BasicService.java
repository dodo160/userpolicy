package com.userpolicy.common.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.io.Serializable;
import java.util.List;

@Validated
public interface BasicService<T extends Serializable, ID extends Serializable> {

    List<T> findAll();

    T findById(@NotNull ID id);

    T createOrUpdate(@Valid @NotNull T entity);

    void deleteById(@NotNull ID id);
}
