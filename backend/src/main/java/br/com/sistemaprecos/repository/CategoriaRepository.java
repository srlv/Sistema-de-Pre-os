package br.com.sistemaprecos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.sistemaprecos.entity.CategoriaEntity;

public interface CategoriaRepository extends JpaRepository<CategoriaEntity, Long> {

    boolean existsByNome(String nome);

    boolean existsByNomeAndIdNot(String nome, Long id);
}
