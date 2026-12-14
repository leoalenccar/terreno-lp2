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
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Controlador {

    Terreno terreno;
    BufferedImage imagem;
    Paleta paleta;
    boolean sombreamento = false;
    boolean terrenoImportado = false;

    public void atualizarPaleta(PaletaEnum cor, boolean sombra) throws IOException {
        Path caminho = Path.of("resources/cores_30.hex");
        if (cor == PaletaEnum.CORES_30ALT) {
            caminho = Path.of("resources/cores_30alt.hex");
        } else if (cor == PaletaEnum.CORES_60) {
            caminho = Path.of("resources/cores_60.hex");
        } else if (cor == PaletaEnum.CINZA) {
            caminho = Path.of("resources/escala_cinza.hex");
        }
        this.paleta = new Paleta(caminho);
        this.sombreamento = sombra;
    }

    public BufferedImage gerarImagem(AlgoritmoEnum algoritmo, long seed, int min, int max, int linhas, int colunas) {
        Terreno novoTerreno = gerarTerreno(algoritmo, seed, min, max, linhas, colunas);
        BufferedImage novaImagem = renderizarImagem(novoTerreno);

        this.terreno = novoTerreno;
        this.imagem = novaImagem;
        this.terrenoImportado = false;

        return imagem;
    }

    public BufferedImage importarTerreno(Path caminho) {
        Terreno terrenoImportado = desserializar(caminho);
        BufferedImage novaImagem = renderizarImagem(terrenoImportado);

        this.terreno = terrenoImportado;
        this.imagem = novaImagem;
        this.terrenoImportado = true;

        return imagem;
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

    public BufferedImage atualizarImagemImportada() {
        if (!terrenoImportado || terreno == null) {
            return null;
        }

        this.imagem = renderizarImagem(terreno);
        return imagem;
    }

    private BufferedImage renderizarImagem(Terreno terreno) {
        return new Renderizador(paleta, sombreamento).renderizar(terreno);
    }

    private Terreno gerarTerreno(AlgoritmoEnum algoritmo, long seed, int min, int max, int linhas, int colunas) {
        GeradorAltitude gerador = new GeradorFactory().criar(algoritmo, seed, min, max);
        return gerador.gerar(linhas, colunas);
    }

    private Terreno desserializar(Path caminho) {
        try (BufferedReader br = Files.newBufferedReader(caminho)) {

            // Linha 1: "Tamanho: L x C"
            String linhaTamanho = br.readLine();
            if (linhaTamanho == null || !linhaTamanho.startsWith("Tamanho:")) {
                throw new IOException("Formato inválido: cabeçalho 'Tamanho' não encontrado.");
            }
            String[] dimensoes = linhaTamanho.substring("Tamanho:".length()).trim().split("x");
            if (dimensoes.length != 2) {
                throw new IOException("Formato inválido: dimensões malformadas.");
            }

            int linhas, colunas;
            try {
                linhas = Integer.parseInt(dimensoes[0].trim());
                colunas = Integer.parseInt(dimensoes[1].trim());
            } catch (NumberFormatException e) {
                throw new IOException("Formato inválido: dimensões não numéricas.", e);
            }

            // Linha 2: "Matriz:" e linha 3: em branco
            br.readLine();
            br.readLine();

            Terreno terreno = new Terreno(linhas, colunas);

            for (int ii = 0; ii < linhas; ii++) {
                String linha = br.readLine();
                if (linha == null) {
                    throw new IOException("Formato inválido: linha " + ii + " da matriz ausente.");
                }

                String[] valores = linha.trim().split("\\s+");
                if (valores.length != colunas) {
                    throw new IOException("Formato inválido: linha " + ii + " com número incorreto de colunas.");
                }

                for (int jj = 0; jj < colunas; jj++) {
                    try {
                        terreno.setAltitude(ii, jj, Integer.parseInt(valores[jj]));
                    } catch (NumberFormatException e) {
                        throw new IOException("Formato inválido: valor '" + valores[jj]
                                + "' na posição (" + ii + ", " + jj + ").", e);
                    }
                }
            }

            return terreno;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}