package br.com.sistemaprecos.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProdutoRequest(
        @NotBlank(message = "Informe o nome do produto.")
        String nome,
        @NotNull(message = "Informe o preço.")
        BigDecimal preco,
        @NotBlank(message = "Informe a unidade do produto.")
        String unidade,
        @NotNull(message = "Selecione uma categoria.")
        Long categoriaId) {
}
