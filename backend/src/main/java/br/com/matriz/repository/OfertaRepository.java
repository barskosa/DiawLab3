package br.com.matriz.repository;

import br.com.matriz.model.Oferta;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface OfertaRepository extends MongoRepository<Oferta, String> {
    List<Oferta> findByCurriculoId(String curriculoId);
    List<Oferta> findByProfessorId(String professorId);
    boolean existsByCurriculoIdAndDisciplinaId(String curriculoId, String disciplinaId);
    boolean existsByDisciplinaId(String disciplinaId);
    boolean existsByProfessorId(String professorId);
}
