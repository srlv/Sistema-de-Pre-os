package br.com.sistemaprecos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.sistemaprecos.entity.ProdutoEntity;

public interface ProdutoRepository extends JpaRepository<ProdutoEntity, Long> {

    @Query("""
            select p from ProdutoEntity p
            where (:search is null or :search = ''
                   or lower(p.nome) like lower(concat('%', :search, '%')))
              and (:categoriaId is null or p.categoria.id = :categoriaId)
            order by p.nome
            """)
    List<ProdutoEntity> buscar(
            @Param("search") String search,
            @Param("categoriaId") Long categoriaId);

    boolean existsByCategoriaId(Long categoriaId);
}
