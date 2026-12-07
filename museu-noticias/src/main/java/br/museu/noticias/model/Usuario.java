package br.museu.noticias.model;

import java.time.LocalDateTime;

/** Usuário do sistema (administrador, editor ou leitor). */
public class Usuario extends Entidade {

    private String nome;
    private String email;
    private String senhaHash;   // sempre o hash BCrypt, nunca a senha pura
    private Perfil perfil;
    private boolean ativo = true;
    private LocalDateTime dataCadastro;

    public Usuario() {
    }

    public Usuario(String nome, String email, String senhaHash, Perfil perfil) {
        setNome(nome);
        setEmail(email);
        this.senhaHash = senhaHash;
        setPerfil(perfil);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("O e-mail é obrigatório.");
        }
        this.email = email.trim().toLowerCase();
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public void setPerfil(Perfil perfil) {
        if (perfil == null) {
            throw new IllegalArgumentException("O perfil de acesso é obrigatório.");
        }
        this.perfil = perfil;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    @Override
    public String toString() {
        return nome + " (" + perfil + ")";
    }
}
