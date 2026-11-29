package br.com.matriz.repository;

import br.com.matriz.model.Perfil;
import br.com.matriz.model.Usuario;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends MongoRepository<Usuario, String> {
    Optional<Usuario> findByLogin(String login);
    boolean existsByLogin(String login);
    List<Usuario> findByPerfilOrderByNomeAsc(Perfil perfil);
}
