package br.com.sistemaprecos.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.sistemaprecos.dto.ProdutoRequest;
import br.com.sistemaprecos.dto.ProdutoResponse;
import br.com.sistemaprecos.entity.CategoriaEntity;
import br.com.sistemaprecos.entity.ProdutoEntity;
import br.com.sistemaprecos.exception.ResourceNotFoundException;
import br.com.sistemaprecos.repository.CategoriaRepository;
import br.com.sistemaprecos.repository.ProdutoRepository;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProdutoService(ProdutoRepository produtoRepository, CategoriaRepository categoriaRepository) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar(String search, Long categoriaId) {
        String termo = search == null || search.isBlank() ? null : search.trim();
        return produtoRepository.buscar(termo, categoriaId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscar(Long id) {
        return toResponse(encontrar(id));
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest request) {
        CategoriaEntity categoria = encontrarCategoria(request.categoriaId());
        ProdutoEntity produto = new ProdutoEntity(
                request.nome().trim(),
                request.preco(),
                request.unidade().trim(),
                categoria);
        return toResponse(produtoRepository.save(produto));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest request) {
        ProdutoEntity produto = encontrar(id);
        produto.setNome(request.nome().trim());
        produto.setPreco(request.preco());
        produto.setUnidade(request.unidade().trim());
        produto.setCategoria(encontrarCategoria(request.categoriaId()));
        return toResponse(produtoRepository.save(produto));
    }

    @Transactional
    public void excluir(Long id) {
        produtoRepository.delete(encontrar(id));
    }

    private ProdutoEntity encontrar(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto", id));
    }

    private CategoriaEntity encontrarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", id));
    }

    private ProdutoResponse toResponse(ProdutoEntity produto) {
        CategoriaEntity categoria = produto.getCategoria();
        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getPreco(),
                produto.getUnidade(),
                categoria == null ? null : categoria.getId(),
                categoria == null ? null : categoria.getNome(),
                produto.isAtivo());
    }
}
