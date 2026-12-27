package com.example.app.modelo;

// Guarda os dados de um pedido de adoção
public class Pedido {
    private int id;
    private String animal, data, estado;

    public Pedido(int id, String animal, String data, String estado) {
        this.id = id;
        this.animal = animal;
        this.data = data;
        this.estado = estado;
    }

    public int getId() { return id; }
    public String getAnimal() { return animal; }
    public String getData() { return data; }
    public String getEstado() { return estado; }
}