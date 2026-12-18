package com.supplyflow.catalog.category;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

public record CategoryResponse(
        @Schema(description = "Identificador da categoria", example = "1") Long id,
        @Schema(description = "Nome da categoria", example = "Papelaria") String name,
        @Schema(description = "Data e hora de criação") LocalDateTime createdAt) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getCreatedAt());
    }
}