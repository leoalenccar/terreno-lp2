package controlador;

import enums.AlgoritmoEnum;
import enums.SaidaEnum;
import gerador.GeradorAltitude;
import gerador.GeradorFactory;
import renderizador.Paleta;
import renderizador.Renderizador;
import saida.DadosSaida;
import saida.ISaida;
import saida.SaidaFactory;
import terreno.Terreno;

import java.awt.image.BufferedImage;
import java.io.IOException;

public class Controlador {
    Terreno terreno;
    DadosSaida dados;
    BufferedImage imagem;
    Paleta paleta = new Paleta(null);
    // Renderizador renderizador = new Renderizador(null, 0, 0);

    public Controlador() throws IOException {
        this.terreno = null;
        this.imagem = null;
    }

    private void atualizarDados() {
        dados.setImagem(this.imagem);
        dados.setTerreno(this.terreno);
    }

    public void alterarPaleta() {

    }

    public void gerarImagem(AlgoritmoEnum algoritmo, long seed, int min, int max, int linhas, int colunas) {
        GeradorAltitude gerador = new GeradorFactory().criar(algoritmo, seed, min, max);
        this.terreno = gerador.gerar(linhas, colunas);

        // Falta a classe Renderizador pra gerar a imagem
        atualizarDados();
    }

    public void exportarArquivo(SaidaEnum tipoSaida) {
        ISaida saida = new SaidaFactory().criar(tipoSaida);
        saida.exportar(dados);
    }

}
