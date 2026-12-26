package br.com.sistemaprecos.dto;

import java.math.BigDecimal;

public record ProdutoResponse(
        Long id,
        String nome,
        BigDecimal preco,
        String unidade,
        Long categoriaId,
        String categoriaNome,
        boolean ativo) {
}
