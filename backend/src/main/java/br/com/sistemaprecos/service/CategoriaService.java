package br.com.sistemaprecos.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.sistemaprecos.dto.CategoriaRequest;
import br.com.sistemaprecos.dto.CategoriaResponse;
import br.com.sistemaprecos.entity.CategoriaEntity;
import br.com.sistemaprecos.exception.ConflictException;
import br.com.sistemaprecos.exception.ResourceNotFoundException;
import br.com.sistemaprecos.repository.CategoriaRepository;
import br.com.sistemaprecos.repository.ProdutoRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProdutoRepository produtoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ProdutoRepository produtoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll(org.springframework.data.domain.Sort.by("nome")).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest request) {
        String nome = request.nome().trim();
        if (categoriaRepository.existsByNome(nome)) {
            throw new ConflictException("Já existe uma categoria com esse nome.");
        }
        return toResponse(categoriaRepository.save(new CategoriaEntity(nome)));
    }

    @Transactional
    public CategoriaResponse atualizar(Long id, CategoriaRequest request) {
        CategoriaEntity categoria = encontrar(id);
        String nome = request.nome().trim();
        if (categoriaRepository.existsByNomeAndIdNot(nome, id)) {
            throw new ConflictException("Já existe uma categoria com esse nome.");
        }
        categoria.setNome(nome);
        return toResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public void excluir(Long id) {
        CategoriaEntity categoria = encontrar(id);
        if (produtoRepository.existsByCategoriaId(id)) {
            throw new ConflictException("Esta categoria possui produtos. Mova ou exclua os produtos antes de removê-la.");
        }
        categoriaRepository.delete(categoria);
    }

    private CategoriaEntity encontrar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", id));
    }

    private CategoriaResponse toResponse(CategoriaEntity categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNome());
    }
}
