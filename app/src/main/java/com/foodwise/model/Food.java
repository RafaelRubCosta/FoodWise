package com.foodwise.model;

public class Food {

    private int id;
    private String nome;
    private int quantidade;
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

