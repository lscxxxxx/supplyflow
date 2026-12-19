package com.supplyflow.catalog.category;

import com.supplyflow.shared.error.ConflictException;

public class DuplicateCategoryException extends ConflictException {

    public DuplicateCategoryException(String name) {
        super("Já existe uma categoria com o nome: " + name);
    }
}