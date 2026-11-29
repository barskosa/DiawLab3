package br.com.matriz.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Usuário do sistema. Alunos, professores e a secretaria ficam na mesma coleção
 * ({@code usuarios}); o campo {@code _class} identifica a subclasse.
 */
@Document("usuarios")
public abstract class Usuario {

    @Id
    private String id;
    private String nome;
    @Indexed(unique = true)
    private String login;
    private String email;
    private String senhaHash;
    @Indexed
    private Perfil perfil;

    protected Usuario() {
    }

    protected Usuario(String nome, String login, String email, Perfil perfil) {
        this.nome = nome;
        this.login = login;
        this.email = email;
        this.perfil = perfil;
    }

    /** Valida a senha informada no login contra o hash armazenado. */
    public boolean autenticar(String senha, PasswordEncoder encoder) {
        return senha != null && senhaHash != null && encoder.matches(senha, senhaHash);
    }

    /** Armazena somente o hash BCrypt da senha, nunca o texto puro. */
    public void definirSenha(String senha, PasswordEncoder encoder) {
        this.senhaHash = encoder.encode(senha);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
    public Perfil getPerfil() { return perfil; }
    protected void setPerfil(Perfil perfil) { this.perfil = perfil; }
}
