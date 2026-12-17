package com.supplyflow.catalog;

public class CategoryNotFoundException extends RuntimeException {

    public CategoryNotFoundException(Long id) {
        super("Categoria não encontrada: " + id);
    }
}