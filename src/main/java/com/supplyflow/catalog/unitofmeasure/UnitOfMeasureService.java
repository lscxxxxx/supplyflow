package com.supplyflow.catalog.unitofmeasure;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UnitOfMeasureService {

    private final UnitOfMeasureRepository repository;

    public UnitOfMeasureService(UnitOfMeasureRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public UnitOfMeasure create(String code, String name) {
        String normalizedCode = normalizeCode(code);
        if (repository.existsByCode(normalizedCode)) {
            throw new DuplicateUnitOfMeasureException(normalizedCode);
        }
        return repository.save(new UnitOfMeasure(normalizedCode, name.trim()));
    }

    @Transactional(readOnly = true)
    public List<UnitOfMeasure> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public UnitOfMeasure findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new UnitOfMeasureNotFoundException(id));
    }

    @Transactional
    public UnitOfMeasure update(Long id, String code, String name) {
        UnitOfMeasure unit = findById(id);
        String normalizedCode = normalizeCode(code);
        if (repository.existsByCodeAndIdNot(normalizedCode, id)) {
            throw new DuplicateUnitOfMeasureException(normalizedCode);
        }
        unit.setCode(normalizedCode);
        unit.setName(name.trim());
        return unit;
    }

    @Transactional
    public void delete(Long id) {
        UnitOfMeasure unit = findById(id);
        repository.delete(unit);
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }
}