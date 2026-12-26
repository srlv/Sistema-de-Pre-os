package br.com.sistemaprecos.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoriaRequest(
        @NotBlank(message = "Informe o nome da categoria.")
        String nome) {
}
