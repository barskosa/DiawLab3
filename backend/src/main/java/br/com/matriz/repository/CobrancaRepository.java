package br.com.matriz.repository;

import br.com.matriz.model.Cobranca;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CobrancaRepository extends MongoRepository<Cobranca, String> {
    Optional<Cobranca> findByAlunoIdAndCurriculoId(String alunoId, String curriculoId);
    List<Cobranca> findByAlunoIdOrderBySemestreDesc(String alunoId);
    List<Cobranca> findAllByOrderBySemestreDescAtualizadaEmDesc();
}
