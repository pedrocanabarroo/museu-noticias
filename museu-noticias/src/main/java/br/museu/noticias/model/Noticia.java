package br.museu.noticias.model;

import java.time.LocalDateTime;

/**
 * Notícia do museu. Guarda os objetos relacionados (categoria e autor) e não apenas seus ids:
 * o DAO monta o objeto completo e as telas usam direto, sem novas consultas.
 */
public class Noticia extends Entidade {

    private String titulo;
    private String resumo;
    private String texto;
    private String imagemCapa;          // caminho relativo do arquivo (ex.: uploads/abc.png)
    private Categoria categoria;
    private Usuario autor;
    private Situacao situacao = Situacao.RASCUNHO;
    private boolean destaque;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataPublicacao;

    public Noticia() {
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O título é obrigatório.");
        }
        this.titulo = titulo.trim();
    }

    public String getResumo() {
        return resumo;
    }

    public void setResumo(String resumo) {
        if (resumo == null || resumo.isBlank()) {
            throw new IllegalArgumentException("O resumo é obrigatório.");
        }
        this.resumo = resumo.trim();
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("O texto da notícia é obrigatório.");
        }
        this.texto = texto.trim();
    }

    public String getImagemCapa() {
        return imagemCapa;
    }

    public void setImagemCapa(String imagemCapa) {
        this.imagemCapa = imagemCapa;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("A categoria é obrigatória.");
        }
        this.categoria = categoria;
    }

    public Usuario getAutor() {
        return autor;
    }

    public void setAutor(Usuario autor) {
        this.autor = autor;
    }

    public Situacao getSituacao() {
        return situacao;
    }

    public void setSituacao(Situacao situacao) {
        if (situacao == null) {
            throw new IllegalArgumentException("A situação é obrigatória.");
        }
        this.situacao = situacao;
    }

    public boolean isDestaque() {
        return destaque;
    }

    public void setDestaque(boolean destaque) {
        this.destaque = destaque;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDateTime getDataPublicacao() {
        return dataPublicacao;
    }

    public void setDataPublicacao(LocalDateTime dataPublicacao) {
        this.dataPublicacao = dataPublicacao;
    }

    public boolean isPublicada() {
        return situacao == Situacao.PUBLICADA;
    }

    @Override
    public String toString() {
        return titulo;
    }
}
