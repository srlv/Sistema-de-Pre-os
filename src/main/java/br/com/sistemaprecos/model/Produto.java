package br.com.sistemaprecos.model;

public class Produto {

    private int id;
    private String nome;
    private double preco;
    private String unidade;
    private int categoriaId;
    private boolean ativo;

    public Produto() {
    }

    public Produto(String nome, double preco, String unidade, int categoriaId) {
        this.nome = nome;
        this.preco = preco;
        this.unidade = unidade;
        this.categoriaId = categoriaId;
        this.ativo = true;
    }

    public Produto(int id, String nome, double preco, String unidade, int categoriaId, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.preco = preco;
        this.unidade = unidade;
        this.categoriaId = categoriaId;
        this.ativo = ativo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public String getUnidade() {
        return unidade;
    }

    public void setUnidade(String unidade) {
        this.unidade = unidade;
    }

    public int getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(int categoriaId) {
        this.categoriaId = categoriaId;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}