package saida;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import terreno.Terreno;

public class TesteSaidaImagem {
    private static final int[][] CORES = { { 0xFF0000, 0x00FF00, 0x0000FF }, { 0x000000, 0xFFFFFF, 0x123456 } };

    private static void apagar(Path pasta) throws IOException {
        try (Stream<Path> arquivos = Files.walk(pasta)) {
            arquivos.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        }
    }

    private static BufferedImage imagemExemplo() {
        BufferedImage img = new BufferedImage(3, 2, BufferedImage.TYPE_INT_RGB);
        for (int lin = 0; lin < 2; lin++) {
            for (int col = 0; col < 3; col++) {
                img.setRGB(col, lin, CORES[lin][col]);
            }
        }
        return img;
    }

    private static void testaConteudo(Path pasta) throws IOException {
        Path arq = pasta.resolve("conteudo.png");
        new SaidaImagem().exportar(new DadosSaida(null, imagemExemplo()), arq);
        assert Files.exists(arq) : "arquivo deveria ter sido criado";

        BufferedImage lida = ImageIO.read(arq.toFile());
        assert lida != null : "arquivo gravado deveria ser uma imagem válida";
        assert lida.getWidth() == 3 : "largura deveria ser 3";
        assert lida.getHeight() == 2 : "altura deveria ser 2";
        for (int lin = 0; lin < 2; lin++) {
            for (int col = 0; col < 3; col++) {
                int rgb = lida.getRGB(col, lin) & 0xFFFFFF;
                assert rgb == CORES[lin][col] : "cor errada em (" + lin + ", " + col + "): " + Integer.toHexString(rgb);
            }
        }
    }

    private static void testaFormatoPng(Path pasta) throws IOException {
        Path arq = pasta.resolve("formato.png");
        new SaidaImagem().exportar(new DadosSaida(null, imagemExemplo()), arq);
        byte[] bytes = Files.readAllBytes(arq);
        assert bytes.length > 8 : "arquivo PNG muito pequeno";
        assert (bytes[0] & 0xFF) == 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G' :
                "arquivo deveria ser PNG";
    }

    private static void testaComTerrenoNosDados(Path pasta) {
        Path arq = pasta.resolve("com-terreno.png");
        new SaidaImagem().exportar(new DadosSaida(new Terreno(2, 2), imagemExemplo()), arq);
        assert Files.exists(arq) : "deveria exportar a imagem com terreno nos dados";
    }

    private static void testaCriaPastas(Path pasta) {
        Path arq = pasta.resolve("a").resolve("b").resolve("pastas.png");
        new SaidaImagem().exportar(new DadosSaida(null, imagemExemplo()), arq);
        assert Files.exists(arq) : "deveria criar as pastas que não existem";
    }

    private static void testaSobrescreve(Path pasta) throws IOException {
        SaidaImagem saida = new SaidaImagem();
        Path arq = pasta.resolve("sobrescreve.png");
        saida.exportar(new DadosSaida(null, imagemExemplo()), arq);
        saida.exportar(new DadosSaida(null, new BufferedImage(5, 4, BufferedImage.TYPE_INT_RGB)), arq);
        BufferedImage lida = ImageIO.read(arq.toFile());
        assert lida.getWidth() == 5 && lida.getHeight() == 4 : "deveria sobrescrever o arquivo existente";
    }

    private static void testaDadosNull(Path pasta) {
        boolean lancou = false;
        try {
            new SaidaImagem().exportar(null, pasta.resolve("dados-null.png"));
        } catch (IllegalArgumentException e) {
            lancou = true;
        }
        assert lancou : "dados null deveria lançar exceção";
    }

    private static void testaCaminhoNull() {
        boolean lancou = false;
        try {
            new SaidaImagem().exportar(new DadosSaida(null, imagemExemplo()), null);
        } catch (IllegalArgumentException e) {
            lancou = true;
        }
        assert lancou : "caminho null deveria lançar exceção";
    }

    private static void testaSemImagem(Path pasta) {
        Path arq = pasta.resolve("sem-imagem.png");
        boolean lancou = false;
        try {
            new SaidaImagem().exportar(new DadosSaida(new Terreno(2, 2), null), arq);
        } catch (IllegalArgumentException e) {
            lancou = true;
        }
        assert lancou : "imagem null deveria lançar exceção";
        assert !Files.exists(arq) : "não deveria criar arquivo quando não há imagem";
    }

    private static void testaCaminhoInvalido(Path pasta) throws IOException {
        Path arquivo = pasta.resolve("arquivo-comum.txt");
        Files.writeString(arquivo, "qualquer coisa");
        boolean lancou = false;
        try {
            new SaidaImagem().exportar(new DadosSaida(null, imagemExemplo()), arquivo.resolve("invalido.png"));
        } catch (RuntimeException e) {
            lancou = true;
        }
        assert lancou : "caminho inválido deveria lançar exceção";
    }

    public static void main(String[] args) throws IOException {
        Path pasta = Files.createTempDirectory("teste-saida-imagem");
        try {
            testaConteudo(pasta);
            testaFormatoPng(pasta);
            testaComTerrenoNosDados(pasta);
            testaCriaPastas(pasta);
            testaSobrescreve(pasta);
            testaDadosNull(pasta);
            testaCaminhoNull();
            testaSemImagem(pasta);
            testaCaminhoInvalido(pasta);
        } finally {
            apagar(pasta);
        }
    }
}