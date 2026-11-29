package br.com.matriz.repository;

import br.com.matriz.model.Curriculo;
import br.com.matriz.model.StatusCurriculo;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CurriculoRepository extends MongoRepository<Curriculo, String> {
    List<Curriculo> findAllByOrderBySemestreDesc();
    List<Curriculo> findByStatus(StatusCurriculo status);
    Optional<Curriculo> findFirstByStatusOrderBySemestreDesc(StatusCurriculo status);
    boolean existsBySemestre(String semestre);
}
