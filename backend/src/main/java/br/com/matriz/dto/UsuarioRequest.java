package br.com.matriz.dto;

import br.com.matriz.model.Perfil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Cadastro/edição de usuário pela secretaria. Na edição a senha é opcional (em branco mantém a atual).
 * Campos específicos: {@code matricula} e {@code cursoId} (aluno), {@code departamento} (professor),
 * {@code setor} (secretaria).
 */
public record UsuarioRequest(
        @NotNull(message = "Selecione o perfil.") Perfil perfil,
        @NotBlank(message = "Informe o nome.") @Size(max = 120) String nome,
        @NotBlank(message = "Informe o usuário de login.")
        @Pattern(regexp = "^[a-zA-Z0-9._-]{3,40}$", message = "Use de 3 a 40 letras, números, ponto, hífen ou sublinhado.")
        String login,
        @Email(message = "E-mail inválido.") @Size(max = 160) String email,
        @Size(min = 6, max = 72, message = "A senha deve ter de 6 a 72 caracteres.") String senha,
        @Size(max = 30) String matricula,
        String cursoId,
        @Size(max = 120) String departamento,
        @Size(max = 120) String setor) {
}
