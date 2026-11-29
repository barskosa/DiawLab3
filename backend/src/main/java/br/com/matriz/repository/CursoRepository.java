package br.com.matriz.repository;

import br.com.matriz.model.Curso;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CursoRepository extends MongoRepository<Curso, String> {
    List<Curso> findAllByOrderByNomeAsc();
    boolean existsByNomeIgnoreCase(String nome);
}
