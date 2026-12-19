package com.supplyflow.catalog.unitofmeasure;

import com.supplyflow.shared.error.ConflictException;

public class DuplicateUnitOfMeasureException extends ConflictException {

    public DuplicateUnitOfMeasureException(String code) {
        super("Já existe uma unidade de medida com o código: " + code);
    }
}