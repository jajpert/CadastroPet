package com.example.cadastropet.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "pets")
public class Pet {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String nome;

    private String fotoUri;

    private int userId;

    public Pet(String nome, String fotoUri, int userId) {
        this.nome = nome;
        this.fotoUri = fotoUri;
        this.userId = userId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getFotoUri() { return fotoUri; }
    public void setFotoUri(String fotoUri) { this.fotoUri = fotoUri; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
}
