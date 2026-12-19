package com.supplyflow.catalog.unitofmeasure;

import com.supplyflow.shared.error.NotFoundException;

public class UnitOfMeasureNotFoundException extends NotFoundException {

    public UnitOfMeasureNotFoundException(Long id) {
        super("Unidade de medida não encontrada: " + id);
    }
}