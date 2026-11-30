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

public class Controlador {


    Terreno terreno;
    BufferedImage imagem;
    Paleta paleta;


    public Controlador() {
        this.terreno = null;
        this.imagem = null;
    }

    public void selecionarPaleta(PaletaEnum cor) throws IOException {
        Path caminho = Path.of("resources/cores.hex");
        if (cor == PaletaEnum.CINZA) {
            caminho = Path.of("resources/cinza.hex");
        }
        paleta = new Paleta(caminho);
    }

    public void gerarImagem(AlgoritmoEnum algoritmo, long seed, int min, int max, int linhas, int colunas, boolean sombra) {
        GeradorAltitude gerador = new GeradorFactory().criar(algoritmo, seed, min, max);
        Terreno novoTerreno = gerador.gerar(linhas, colunas);
        BufferedImage novaImagem = new Renderizador(paleta, max, min, sombra).renderizar(novoTerreno);

        this.terreno = novoTerreno;
        this.imagem = novaImagem;
    }

    public void exportarArquivo(SaidaEnum tipoSaida, Path caminho) {
        if (terreno == null || imagem == null) {
            throw new IllegalArgumentException("Gere a imagem antes de exportar");
        }
        ISaida saida = new SaidaFactory().criar(tipoSaida);
        saida.exportar(new DadosSaida(terreno, imagem), caminho);
    }

    public BufferedImage getImagem() {
        return imagem;
    }

}
