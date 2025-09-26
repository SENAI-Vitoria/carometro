package repository;

import model.Aluno;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class AlunoRepository {
    private final List<Aluno> alunos;

    private AlunoRepository(List<Aluno> alunos) {
        this.alunos = alunos;
    }

    public static AlunoRepository fromCsv(Path csvPath) throws IOException {
    if (!Files.exists(csvPath)) {
        throw new FileNotFoundException("CSV não encontrado: " + csvPath.toAbsolutePath());
    }

    List<Aluno> list = new ArrayList<>();
    IOException lastEx = null;

    // Tentativas de encodings mais comuns (UTF-8 e Windows-1252)
    for (java.nio.charset.Charset cs : new java.nio.charset.Charset[]{ 
            java.nio.charset.StandardCharsets.UTF_8, 
            java.nio.charset.Charset.forName("windows-1252") }) {
        try (BufferedReader br = Files.newBufferedReader(csvPath, cs)) {
            list.clear();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(";", -1); // id;nome;foto
                if (parts.length < 2) continue;
                String id   = parts[0].trim();
                String nome = parts[1].trim();
                String foto = (parts.length >= 3) ? parts[2].trim() : "";
                list.add(new Aluno(id, nome, foto));
            }
            // se chegou aqui, deu certo com esse charset
            return new AlunoRepository(list);
        } catch (IOException ex) {
            lastEx = ex; // tenta o próximo charset
        }
    }

    // se falhou com todos, reporta a última exceção
    throw new IOException("Falha lendo CSV (tente salvar como UTF-8): " + csvPath.toAbsolutePath(), lastEx);
}


    public List<Aluno> getAll() {
        return Collections.unmodifiableList(alunos);
    }
}
