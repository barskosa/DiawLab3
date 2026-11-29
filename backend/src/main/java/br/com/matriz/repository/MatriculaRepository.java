package br.com.matriz.repository;

import br.com.matriz.model.Matricula;
import br.com.matriz.model.StatusMatricula;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {
    List<Matricula> findByAlunoIdOrderByCriadaEmDesc(String alunoId);
    List<Matricula> findByAlunoIdAndCurriculoIdAndStatus(String alunoId, String curriculoId, StatusMatricula status);
    List<Matricula> findByOfertaIdAndStatus(String ofertaId, StatusMatricula status);
    List<Matricula> findByCurriculoId(String curriculoId);
    boolean existsByAlunoIdAndStatus(String alunoId, StatusMatricula status);
}
