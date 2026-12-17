package com.supplyflow.catalog;

public class DuplicateCategoryException extends RuntimeException {

    public DuplicateCategoryException(String name) {
        super("Já existe uma categoria com o nome: " + name);
    }
}