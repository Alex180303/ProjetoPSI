package com.example.app.modelo;

public class Animal {
    private int id;
    private String nome, raca, idade, localizacao;

    public Animal(int id, String nome, String raca, String idade, String localizacao) {
        this.id = id;
        this.nome = nome;
        this.raca = raca;
        this.idade = idade;
        this.localizacao = localizacao;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getRaca() { return raca; }
    public String getIdade() { return idade; }
    public String getLocalizacao() { return localizacao; }
}