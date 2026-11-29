package gerador;

import terreno.Terreno;

import java.util.Random;

public class ValueNoise extends GeradorAltitude {
    static final int DIVISOES_BASE = 32;
    static final double MIN_CELULA = 4.0;


    protected ValueNoise(long seed, int min, int max) {
        super(seed, min, max);
    }

    private static double interpolar(double a, double b, double t) {
        return a + (b - a) * t;
    }


    @Override
    protected void preencher(Terreno terreno, Random random) {
        int linhas = terreno.getLinhas();
        int colunas = terreno.getColunas();

        //TODO: implementar oitavas

        //O tamanho da célula da imagem é dado pela maior dimensão dividido por uma constante de divisão,
        // ou por um tamanho mínimo de célula, se ele for maior que o resultado da divisão
        double celula = Math.max(MIN_CELULA, Math.max(linhas, colunas) / (double) DIVISOES_BASE);

        int divLinhas = (int) Math.ceil(linhas / celula);
        int divColunas = (int) Math.ceil(colunas / celula);

        double[][] malha = new double[divLinhas + 2][divColunas + 2];

        for (int ii = 0; ii < malha.length; ii++) {
            for (int jj = 0; jj < malha[ii].length; jj++) {
                malha[ii][jj] = random.nextDouble();
            }
        }

        for (int linha = 0; linha < linhas; linha++) {
            for (int coluna = 0; coluna < colunas; coluna++) {
                double y = linha / celula;
                double x = coluna / celula;

                int y0 = (int) y;
                int x0 = (int) x;

                double fy = y - y0;
                double fx = x - x0;

                fy = Math.pow(fy, 2) * (3 - 2 * fy);
                fx = Math.pow(fx, 2) * (3 - 2 * fx);

                double topo = interpolar(malha[y0][x0], malha[y0][x0 + 1], fx);
                double base = interpolar(malha[y0 + 1][x0], malha[y0 + 1][x0 + 1], fx);
                double valor = interpolar(topo, base, fy);
                terreno.setAltitude(linha, coluna, (int) Math.round(min + valor * (max - min)));
            }
        }

    }
}
