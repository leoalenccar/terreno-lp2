package renderizador;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.awt.Color;
import java.io.IOException;

public class Paleta {
    private int tamanho;
    private final String nome;
    private final List<Color> paleta;

    public Paleta(Path arquivo) throws IOException {
        this.paleta = new ArrayList<>();
        this.nome = arquivo.getFileName().toString();
        List<String> linhas = Files.readAllLines(arquivo);
        for (String linha : linhas) {
            if (linha.length() != 7 || !linha.startsWith("#") || linha.isEmpty()) {
                continue;
            }
            paleta.add(Color.decode(linha));
            tamanho++;
        }
    }

    public int obterTamanho() {
        return tamanho;
    }

    public Color obterCor(int indice) {
        if (indice < 0 || indice >= tamanho) {
            return Color.BLACK;
        }
        return paleta.get(indice);
    }

    public void listarCores() {
        int n = 0;
        for (Color cor : paleta) {
            System.out.println("Índice " + Integer.toString(n) + ": " + cor + "\n");
            n++;
        }
    }

    @Override
    public String toString() {
        return nome;
    }
}