package gerador;

import terreno.Terreno;

public class TesteValueNoise {
    private static boolean iguais(Terreno a, Terreno b) {
        if (a.getLinhas() != b.getLinhas() || a.getColunas() != b.getColunas())
            return false;

        for (int lin = 0; lin < a.getLinhas(); lin++) {
            for (int col = 0; col < a.getColunas(); col++) {
                if (a.getAltitude(lin, col) != b.getAltitude(lin, col))
                    return false;
            }
        }
        return true;
    }

    public static void main(String[] args) {
        // mesma seed gera o mesmo mapa
        Terreno t1 = new ValueNoise(13, 0, 100).gerar(65, 65);
        Terreno t2 = new ValueNoise(13, 0, 100).gerar(65, 65);
        assert iguais(t1, t2) : "mesma seed deveria gerar o mesmo mapa";

        // o mesmo gerador chamado duas vezes gera o mesmo mapa
        ValueNoise gerador = new ValueNoise(13, 0, 100);
        assert iguais(gerador.gerar(30, 30), gerador.gerar(30, 30)) : "gerar duas vezes deveria dar o mesmo mapa";

        // seeds diferentes geram mapas diferentes
        Terreno t3 = new ValueNoise(14, 0, 100).gerar(65, 65);
        assert !iguais(t1, t3) : "seeds diferentes deveriam gerar mapas diferentes";

        // testa gerar altitudes dentro do intervalo [min, max]
        int min = 10, max = 30, tamanho = 65;
        Terreno t4 = new ValueNoise(85, min, max).gerar(tamanho, tamanho);
        for (int lin = 0; lin < tamanho; lin++) {
            for (int col = 0; col < tamanho; col++) {
                int alt = t4.getAltitude(lin, col);
                assert alt >= min && alt <= max : "altitude fora do intervalo [10, 30]: " + alt;
            }
        }

        // testa se o mapa usa todo o intervalo (menor valor = min e maior valor = max)
        int[] limites = t4.getLimites();
        assert limites[0] == min : "menor altitude deveria ser " + min + ", mas foi " + limites[0];
        assert limites[1] == max : "maior altitude deveria ser " + max + ", mas foi " + limites[1];

        // testa intervalo com valores negativos
        Terreno t5 = new ValueNoise(3, -50, 50).gerar(40, 40);
        int[] limitesNeg = t5.getLimites();
        assert limitesNeg[0] == -50 : "menor altitude deveria ser -50, mas foi " + limitesNeg[0];
        assert limitesNeg[1] == 50 : "maior altitude deveria ser 50, mas foi " + limitesNeg[1];

        // testa terreno com tamanho pedido (inclusive não quadrado)
        Terreno t6 = new ValueNoise(11, 0, 10).gerar(7, 20);
        assert t6.getLinhas() == 7 : "número de linhas deveria ser 7";
        assert t6.getColunas() == 20 : "número de colunas deveria ser 20";

        // testa que funciona para tamanhos variados, sem lançar exceção
        int[][] tamanhos = { { 1, 1 }, { 2, 3 }, { 4, 4 }, { 17, 17 }, { 100, 37 }, { 257, 257 } };
        for (int[] tam : tamanhos) {
            Terreno t = new ValueNoise(5, 0, 255).gerar(tam[0], tam[1]);
            assert t.getLinhas() == tam[0] && t.getColunas() == tam[1] :
                    "tamanho " + tam[0] + "x" + tam[1] + " não foi respeitado";
            for (int lin = 0; lin < t.getLinhas(); lin++) {
                for (int col = 0; col < t.getColunas(); col++) {
                    int alt = t.getAltitude(lin, col);
                    assert alt >= 0 && alt <= 255 : "altitude fora do intervalo [0, 255]: " + alt;
                }
            }
        }

        // testa que o terreno é suave (altitudes vizinhas parecidas, diferente de ruído branco)
        int faixa = 1000;
        Terreno t7 = new ValueNoise(21, 0, faixa).gerar(129, 129);
        long somaDif = 0;
        int pares = 0;
        for (int lin = 0; lin < t7.getLinhas(); lin++) {
            for (int col = 0; col < t7.getColunas() - 1; col++) {
                somaDif += Math.abs(t7.getAltitude(lin, col) - t7.getAltitude(lin, col + 1));
                pares++;
            }
        }
        double mediaDif = (double) somaDif / pares;
        assert mediaDif < faixa * 0.05 : "diferença média entre vizinhos muito alta: " + mediaDif;

        // testa min = max lança exceção
        boolean lancouIgual = false;
        try {
            new ValueNoise(13, 10, 10);
        } catch (IllegalArgumentException e) {
            lancouIgual = true;
        }
        assert lancouIgual : "min = max deveria lançar exceção";

        // min maior que max lança exceção
        boolean lancouMaior = false;
        try {
            new ValueNoise(16, 10, 5);
        } catch (IllegalArgumentException e) {
            lancouMaior = true;
        }
        assert lancouMaior : "min > max deveria lançar exceção";

        // testa tamanho inválido lança exceção
        boolean lancouTamanho = false;
        try {
            new ValueNoise(1, 0, 10).gerar(0, 5);
        } catch (IllegalArgumentException e) {
            lancouTamanho = true;
        }
        assert lancouTamanho : "tamanho 0 deveria lançar exceção";
    }
}