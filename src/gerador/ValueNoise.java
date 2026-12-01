package gerador;

import terreno.Terreno;

import java.util.Random;

public class ValueNoise extends GeradorAltitude {
    static final int DIVISOES_BASE = 4;
    static final double MIN_CELULA = 4.0;
    static final int OITAVAS = 6;
    static final double PERSISTENCIA = 0.5;

    protected ValueNoise(long seed, int min, int max) {
        super(seed, min, max);
    }

    // fórmula da interpolação linear
    private static double interpolar(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static double[][] oitava(Random random, int linhas, int colunas, double celula) {
        int divLinhas = (int) Math.ceil(linhas / celula);
        int divColunas = (int) Math.ceil(colunas / celula);

        double[][] malha = new double[divLinhas + 2][divColunas + 2];
        for (int ii = 0; ii < malha.length; ii++) {
            for (int jj = 0; jj < malha[ii].length; jj++) {
                malha[ii][jj] = random.nextDouble();
            }
        }

        double[][] valores = new double[linhas][colunas];
        for (int linha = 0; linha < linhas; linha++) {
            for (int coluna = 0; coluna < colunas; coluna++) {
                double y = linha / celula;
                double x = coluna / celula;

                int y0 = (int) y;
                int x0 = (int) x;

                double fy = y - y0;
                double fx = x - x0;

                fy = fy * fy * (3 - 2 * fy);
                fx = fx * fx * (3 - 2 * fx);

                double topo = interpolar(malha[y0][x0], malha[y0][x0 + 1], fx);
                double base = interpolar(malha[y0 + 1][x0], malha[y0 + 1][x0 + 1], fx);
                valores[linha][coluna] = interpolar(topo, base, fy);
            }
        }
        return valores;
    }

    @Override
    protected void preencher(Terreno terreno, Random random) {
        int linhas = terreno.getLinhas();
        int colunas = terreno.getColunas();

        // O tamanho da célula da imagem é dado pela maior dimensão dividido por uma
        // constante de divisão,
        // ou por um tamanho mínimo de célula, se ele for maior que o resultado da
        // divisão
        double celula = Math.max(MIN_CELULA, Math.max(linhas, colunas) / (double) DIVISOES_BASE);
        double[][] soma = new double[linhas][colunas];
        double amplitude = 1.0;

        for (int ii = 0; ii < OITAVAS && celula >= MIN_CELULA; ii++) {
            double[][] camada = oitava(random, linhas, colunas, celula);
            for (int jj = 0; jj < linhas; jj++) {
                for (int kk = 0; kk < colunas; kk++) {
                    soma[jj][kk] += amplitude * camada[jj][kk];
                }
            }
            amplitude *= PERSISTENCIA;
            celula /= 2;
        }

        double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
        for (double[] linha : soma) {
            for (double v : linha) {
                lo = Math.min(lo, v);
                hi = Math.max(hi, v);
            }
        }
        double amplitudeTotal = (hi > lo) ? hi - lo : 1.0;

        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                double valor = (soma[i][j] - lo) / amplitudeTotal;
                terreno.setAltitude(i, j, (int) Math.round(min + valor * (max - min)));
            }
        }

    }
}
