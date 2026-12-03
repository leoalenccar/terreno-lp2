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
        Path caminho = Path.of("resources/cores_30.hex");
        if (cor == PaletaEnum.CORES_30ALT) {
            caminho = Path.of("resources/cores_30alt.hex");
        } else if (cor == PaletaEnum.CORES_60) {
            caminho = Path.of("resources/cores_60.hex");
        } else if (cor == PaletaEnum.CINZA) {
            caminho = Path.of("resources/escala_cinza.hex");
        }
        paleta = new Paleta(caminho);
    }

    public BufferedImage gerarImagem(AlgoritmoEnum algoritmo, long seed, int min, int max, int linhas, int colunas,
                                     boolean sombra) {
        Terreno novoTerreno = gerarTerreno(algoritmo, seed, min, max, linhas, colunas);
        BufferedImage novaImagem = renderizarImagem(novoTerreno, sombra);

        this.terreno = novoTerreno;
        this.imagem = novaImagem;

        return imagem;
    }

    private BufferedImage renderizarImagem(Terreno terreno, boolean sombra) {
        return new Renderizador(paleta, sombra).renderizar(terreno);
    }

    private Terreno gerarTerreno(AlgoritmoEnum algoritmo, long seed, int min, int max, int linhas, int colunas) {
        GeradorAltitude gerador = new GeradorFactory().criar(algoritmo, seed, min, max);
        return gerador.gerar(linhas, colunas);
    }

    public void exportarArquivo(SaidaEnum tipoSaida, Path caminho) {
        if (terreno == null || imagem == null) {
            throw new IllegalArgumentException("Gere a imagem antes de exportar");
        }
        ISaida saida = new SaidaFactory().criar(tipoSaida);
        saida.exportar(new DadosSaida(terreno, imagem), caminho);
    }

    public Paleta obterPaleta() {
        return paleta;
    }
}