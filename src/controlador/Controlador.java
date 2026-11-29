package controlador;

import enums.AlgoritmoEnum;
import enums.PaletaEnum;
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
import java.nio.file.Path;
import java.util.concurrent.ExecutionException;

public class Controlador {


    Terreno terreno;
    DadosSaida dados;
    BufferedImage imagem;
    Paleta paleta;


    public Controlador() {
        this.terreno = null;
        this.imagem = null;
    }

    private void atualizarDados() {
        dados.setImagem(this.imagem);
        dados.setTerreno(this.terreno);
    }

    public void selecionarPaleta(PaletaEnum cor) throws IOException {
        Path caminho = Path.of("resources/cores.hex");
        if (cor == PaletaEnum.CINZA) {
            caminho = Path.of("resources/cinza.hex");
        }
        paleta = new Paleta(caminho);
    }

    public void gerarImagem(AlgoritmoEnum algoritmo, long seed, int min, int max, int linhas, int colunas, PaletaEnum cor, boolean sombra) {
        GeradorAltitude gerador = new GeradorFactory().criar(algoritmo, seed, min, max);
        this.terreno = gerador.gerar(linhas, colunas);
        try {
            selecionarPaleta(cor);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Renderizador renderizador = new Renderizador(paleta, max, min,sombra);
        this.imagem = renderizador.renderizar(this.terreno);
        atualizarDados();
    }

    public void exportarArquivo(SaidaEnum tipoSaida, Path caminho) {
        ISaida saida = new SaidaFactory().criar(tipoSaida);
        saida.exportar(dados, caminho);
    }

}
