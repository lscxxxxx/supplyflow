package com.supplyflow.catalog.category;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository repository;

    @InjectMocks
    private CategoryService service;

    @Test
    @DisplayName("create: grava a categoria com o nome sem espaços nas pontas")
    void create_savesCategory_whenNameIsUnique() {
        when(repository.existsByNameIgnoreCase("Papelaria")).thenReturn(false);
        when(repository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        Category result = service.create("  Papelaria ");

        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Papelaria");
        assertThat(result.getName()).isEqualTo("Papelaria");
    }

    @Test
    @DisplayName("create: rejeita nome duplicado e não grava nada")
    void create_throwsDuplicate_whenNameExists() {
        when(repository.existsByNameIgnoreCase("Papelaria")).thenReturn(true);

        assertThatThrownBy(() -> service.create("Papelaria"))
                .isInstanceOf(DuplicateCategoryException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("findById: devolve a categoria quando ela existe")
    void findById_returnsCategory_whenExists() {
        Category category = new Category("Papelaria");
        when(repository.findById(1L)).thenReturn(Optional.of(category));

        Category result = service.findById(1L);

        assertThat(result).isSameAs(category);
    }

    @Test
    @DisplayName("findById: lança exceção quando não existe")
    void findById_throwsNotFound_whenMissing() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(CategoryNotFoundException.class);
    }

    @Test
    @DisplayName("update: altera o nome quando não há conflito")
    void update_changesName_whenNoConflict() {
        Category category = new Category("Antigo");
        when(repository.findById(1L)).thenReturn(Optional.of(category));
        when(repository.existsByNameIgnoreCaseAndIdNot("Novo", 1L)).thenReturn(false);

        Category result = service.update(1L, " Novo ");

        assertThat(result.getName()).isEqualTo("Novo");
    }

    @Test
    @DisplayName("update: rejeita nome já usado por outra categoria")
    void update_throwsDuplicate_whenNameBelongsToAnother() {
        Category category = new Category("Antigo");
        when(repository.findById(1L)).thenReturn(Optional.of(category));
        when(repository.existsByNameIgnoreCaseAndIdNot("Novo", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(1L, "Novo"))
                .isInstanceOf(DuplicateCategoryException.class);

        assertThat(category.getName()).isEqualTo("Antigo");
    }

    @Test
    @DisplayName("delete: remove a categoria existente")
    void delete_removesCategory_whenExists() {
        Category category = new Category("Papelaria");
        when(repository.findById(1L)).thenReturn(Optional.of(category));

        service.delete(1L);

        verify(repository).delete(category);
    }

    @Test
    @DisplayName("delete: lança exceção e não apaga nada quando não existe")
    void delete_throwsNotFound_whenMissing() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(CategoryNotFoundException.class);

        verify(repository, never()).delete(any());
    }
}