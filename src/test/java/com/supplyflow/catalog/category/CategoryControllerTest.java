package com.supplyflow.catalog.category;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService service;

    private Category category(Long id, String name) {
        Category category = new Category(name);
        ReflectionTestUtils.setField(category, "id", id);
        ReflectionTestUtils.setField(category, "createdAt", LocalDateTime.of(2026, 12, 17, 10, 0));
        return category;
    }

    @Test
    @DisplayName("POST /categories: 201 com Location e corpo da categoria criada")
    void create_returns201() throws Exception {
        when(service.create("Papelaria")).thenReturn(category(1L, "Papelaria"));

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Papelaria" }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/categories/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Papelaria"));
    }

    @Test
    @DisplayName("POST /categories: 400 com o campo inválido quando o nome é vazio")
    void create_returns400_whenNameBlank() throws Exception {
        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Erro de validação"))
                .andExpect(jsonPath("$.errors.name").value("O nome é obrigatório"));
    }

    @Test
    @DisplayName("POST /categories: 400 quando não há corpo")
    void create_returns400_whenBodyMissing() throws Exception {
        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"));
    }

    @Test
    @DisplayName("POST /categories: 409 quando o nome já existe")
    void create_returns409_whenDuplicate() throws Exception {
        when(service.create("Papelaria")).thenThrow(new DuplicateCategoryException("Papelaria"));

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Papelaria" }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito de dados"))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @DisplayName("GET /categories: 200 com a lista")
    void list_returns200() throws Exception {
        when(service.findAll()).thenReturn(List.of(category(1L, "Papelaria"), category(2L, "Limpeza")));

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Papelaria"))
                .andExpect(jsonPath("$[1].name").value("Limpeza"));
    }

    @Test
    @DisplayName("GET /categories/{id}: 200 quando existe")
    void findById_returns200() throws Exception {
        when(service.findById(1L)).thenReturn(category(1L, "Papelaria"));

        mockMvc.perform(get("/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Papelaria"));
    }

    @Test
    @DisplayName("GET /categories/{id}: 404 quando não existe")
    void findById_returns404() throws Exception {
        when(service.findById(999L)).thenThrow(new CategoryNotFoundException(999L));

        mockMvc.perform(get("/categories/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"));
    }

    @Test
    @DisplayName("PUT /categories/{id}: 200 com o nome atualizado")
    void update_returns200() throws Exception {
        when(service.update(1L, "Escritório")).thenReturn(category(1L, "Escritório"));

        mockMvc.perform(put("/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Escritório" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Escritório"));
    }

    @Test
    @DisplayName("DELETE /categories/{id}: 204 e chama o service")
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/categories/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }
}