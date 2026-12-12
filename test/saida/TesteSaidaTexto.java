package saida;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

import terreno.Terreno;

public class TesteSaidaTexto {
    private static final String ESPERADO_EXEMPLO = "Tamanho: 2 x 3\nMatriz:\n\n1 2 3\n40 50 60\n";

    private static void apagar(Path pasta) throws IOException {
        try (Stream<Path> arquivos = Files.walk(pasta)) {
            arquivos.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        }
    }

    // terreno 2x3 usado em vários testes (texto esperado em ESPERADO_EXEMPLO)
    private static Terreno terrenoExemplo() {
        Terreno t = new Terreno(2, 3);
        t.setAltitude(0, 0, 1);
        t.setAltitude(0, 1, 2);
        t.setAltitude(0, 2, 3);
        t.setAltitude(1, 0, 40);
        t.setAltitude(1, 1, 50);
        t.setAltitude(1, 2, 60);
        return t;
    }

    private static void testaConteudo(Path pasta) throws IOException {
        Path arq = pasta.resolve("conteudo.txt");
        new SaidaTexto().exportar(new DadosSaida(terrenoExemplo(), null), arq);
        assert Files.exists(arq) : "arquivo deveria ter sido criado";
        assert Files.readString(arq).equals(ESPERADO_EXEMPLO) : "conteúdo diferente do esperado: " + Files.readString(arq);
    }

    private static void testaAltitudeNegativa(Path pasta) throws IOException {
        Terreno t = new Terreno(1, 2);
        t.setAltitude(0, 0, -5);
        t.setAltitude(0, 1, 7);
        Path arq = pasta.resolve("negativa.txt");
        new SaidaTexto().exportar(new DadosSaida(t, null), arq);
        assert Files.readString(arq).equals("Tamanho: 1 x 2\nMatriz:\n\n-5 7\n") : "altitude negativa não foi exportada";
    }

    private static void testaUmaColuna(Path pasta) throws IOException {
        Terreno t = new Terreno(3, 1);
        t.setAltitude(0, 0, 9);
        t.setAltitude(1, 0, 8);
        t.setAltitude(2, 0, 7);
        Path arq = pasta.resolve("coluna.txt");
        new SaidaTexto().exportar(new DadosSaida(t, null), arq);
        assert Files.readString(arq).equals("Tamanho: 3 x 1\nMatriz:\n\n9\n8\n7\n") : "terreno de uma coluna exportado errado";
    }

    private static void testaNumeroDeLinhas(Path pasta) throws IOException {
        Path arq = pasta.resolve("linhas.txt");
        new SaidaTexto().exportar(new DadosSaida(new Terreno(10, 4), null), arq);
        assert Files.readAllLines(arq).size() == 13 : "número de linhas do arquivo deveria ser 13";
    }

    private static void testaCriaPastas(Path pasta) {
        Path arq = pasta.resolve("a").resolve("b").resolve("pastas.txt");
        new SaidaTexto().exportar(new DadosSaida(terrenoExemplo(), null), arq);
        assert Files.exists(arq) : "deveria criar as pastas que não existem";
    }

    private static void testaSobrescreve(Path pasta) throws IOException {
        SaidaTexto saida = new SaidaTexto();
        Path arq = pasta.resolve("sobrescreve.txt");
        saida.exportar(new DadosSaida(new Terreno(10, 4), null), arq);
        saida.exportar(new DadosSaida(terrenoExemplo(), null), arq);
        assert Files.readString(arq).equals(ESPERADO_EXEMPLO) : "deveria sobrescrever o arquivo existente";
    }

    private static void testaDadosNull(Path pasta) {
        boolean lancou = false;
        try {
            new SaidaTexto().exportar(null, pasta.resolve("dados-null.txt"));
        } catch (IllegalArgumentException e) {
            lancou = true;
        }
        assert lancou : "dados null deveria lançar exceção";
    }

    private static void testaCaminhoNull() {
        boolean lancou = false;
        try {
            new SaidaTexto().exportar(new DadosSaida(terrenoExemplo(), null), null);
        } catch (IllegalArgumentException e) {
            lancou = true;
        }
        assert lancou : "caminho null deveria lançar exceção";
    }

    private static void testaSemTerreno(Path pasta) {
        Path arq = pasta.resolve("sem-terreno.txt");
        boolean lancou = false;
        try {
            new SaidaTexto().exportar(new DadosSaida(null, null), arq);
        } catch (IllegalArgumentException e) {
            lancou = true;
        }
        assert lancou : "terreno null deveria lançar exceção";
        assert !Files.exists(arq) : "não deveria criar arquivo quando não há terreno";
    }

    private static void testaCaminhoInvalido(Path pasta) throws IOException {
        Path arquivo = pasta.resolve("arquivo-comum.txt");
        Files.writeString(arquivo, "qualquer coisa");
        boolean lancou = false;
        try {
            new SaidaTexto().exportar(new DadosSaida(terrenoExemplo(), null), arquivo.resolve("invalido.txt"));
        } catch (RuntimeException e) {
            lancou = true;
        }
        assert lancou : "caminho inválido deveria lançar exceção";
    }

    public static void main(String[] args) throws IOException {
        Path pasta = Files.createTempDirectory("teste-saida-texto");
        try {
            testaConteudo(pasta);
            testaAltitudeNegativa(pasta);
            testaUmaColuna(pasta);
            testaNumeroDeLinhas(pasta);
            testaCriaPastas(pasta);
            testaSobrescreve(pasta);
            testaDadosNull(pasta);
            testaCaminhoNull();
            testaSemTerreno(pasta);
            testaCaminhoInvalido(pasta);
        } finally {
            apagar(pasta);
        }
    }
}