package br.com.matriz.repository;

import br.com.matriz.model.Disciplina;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {
    List<Disciplina> findAllByOrderByCodigoAsc();
    List<Disciplina> findByCursoIdOrderByCodigoAsc(String cursoId);
    boolean existsByCursoId(String cursoId);
    boolean existsByCodigoIgnoreCase(String codigo);
}
