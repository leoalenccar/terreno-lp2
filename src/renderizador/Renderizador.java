package renderizador;

import java.awt.Color;
import java.awt.image.BufferedImage;

import terreno.Terreno;

public class Renderizador {
    private static double fatorSombra = 0.7;
    private static double nivelAgua = 0.28;

    private Paleta paleta;
    private int min;
    private int max;
    private boolean usarSombra;

    public Renderizador(Paleta paleta, int min, int max, boolean usarSombra) {
        if (paleta == null) {
            throw new IllegalArgumentException("Paleta não pode ser null");
        }
        if (min >= max) {
            throw new IllegalArgumentException("min deve ser menor que max");
        }
        this.paleta = paleta;
        this.min = min;
        this.max = max;
        this.usarSombra = usarSombra;
    }

    private Color corAltitude(int altitude) {
        double t = (double) (altitude - min) / (max - min);
        int n = paleta.obterTamanho();
        int indice = (int) (t * (n - 1));
        indice = Math.max(0, Math.min(n - 1, indice));

        return paleta.obterCor(indice);
    }

    private boolean emSombra(Terreno t, int lin, int col, int dist) {
        int atual = t.getAltitude(lin, col);
        int limiteAgua = min + (int) ((max - min) * nivelAgua);

        if (lin - dist < 0 || col - dist < 0 || atual <= limiteAgua) {
            return false;
        }

        return atual < t.getAltitude(lin - dist, col - dist);
    }

    private Color escurecer(Color c) {
        return new Color((int) (c.getRed() * fatorSombra), (int) (c.getGreen() * fatorSombra),
                (int) (c.getBlue() * fatorSombra));
    }

    public BufferedImage renderizar(Terreno t) {
        BufferedImage imagem = new BufferedImage(t.getColunas(), t.getLinhas(), BufferedImage.TYPE_INT_RGB);
        int maior = Math.max(t.getLinhas(), t.getColunas());
        int dist = 2;
        if (maior > 513) {
            dist = 3;
        }

        for (int lin = 0; lin < t.getLinhas(); lin++) {
            for (int col = 0; col < t.getColunas(); col++) {
                Color cor = corAltitude(t.getAltitude(lin, col));
                if (usarSombra && emSombra(t, lin, col, dist)) {
                    cor = escurecer(cor);
                }
                imagem.setRGB(col, lin, cor.getRGB());
            }
        }
        return imagem;
    }
}
