package com.supplyflow.catalog.category;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Category create(String name) {
        String cleanName = name.trim();
        if (repository.existsByNameIgnoreCase(cleanName)) {
            throw new DuplicateCategoryException(cleanName);
        }
        return repository.save(new Category(cleanName));
    }

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Category findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    @Transactional
    public Category update(Long id, String name) {
        Category category = findById(id);
        String cleanName = name.trim();
        if (repository.existsByNameIgnoreCaseAndIdNot(cleanName, id)) {
            throw new DuplicateCategoryException(cleanName);
        }
        category.setName(cleanName);
        return category;
    }

    @Transactional
    public void delete(Long id) {
        Category category = findById(id);
        repository.delete(category);
    }
}