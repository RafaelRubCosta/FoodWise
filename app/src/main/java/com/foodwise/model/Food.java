package com.foodwise.model;

// Modelo que representa um alimento cadastrado.
public class Food {

    // Identificador único do registro.
    private int id;

    // Nome do alimento.
    private String nome;

    // Quantidade armazenada.
    private int quantidade;

    // Data de validade do alimento.
    private String validade;

    public Food(String nome, int quantidade, String validade){
        this.nome = nome;
        this.quantidade = quantidade;
        this.validade = validade;
    }
    public Food(int id, String nome, int quantidade, String validade){
        this.id = id;
        this.nome = nome;
        this.quantidade = quantidade;
        this.validade = validade;
    }
    //GETTERS
    public int getId(){
        return id;
    }
    public String getNome(){
        return nome;
    }
    public int getQuantidade(){
        return quantidade;
    }
    public String getValidade(){
        return validade;
    }
    //SETTERS
    public void setId(int id){
        this.id = id;
    }
    public void setNome(String nome){
        this.nome = nome;
    }
    public void setQuantidade(int quantidade){
        this.quantidade = quantidade;
    }
    public void setValidade(String validade){
        this.validade = validade;
    }
}

