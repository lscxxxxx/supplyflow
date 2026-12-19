package com.supplyflow.catalog.category;

import com.supplyflow.shared.error.NotFoundException;

public class CategoryNotFoundException extends NotFoundException {

    public CategoryNotFoundException(Long id) {
        super("Categoria não encontrada: " + id);
    }
}