package model;

public class Aluno {
    public final String id;
    public final String nome;
    public final String fotoPath; // relativo ou absoluto

    public Aluno(String id, String nome, String fotoPath) {
        this.id = id;
        this.nome = nome;
        this.fotoPath = fotoPath;
    }
}
