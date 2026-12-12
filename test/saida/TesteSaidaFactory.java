package saida;

import enums.SaidaEnum;

public class TesteSaidaFactory {
    private static void testaCriarTexto() {
        ISaida saida = new SaidaFactory().criar(SaidaEnum.TEXTO);
        assert saida instanceof SaidaTexto : "TEXTO deveria criar SaidaTexto";
    }

    private static void testaCriarImagem() {
        ISaida saida = new SaidaFactory().criar(SaidaEnum.IMAGEM);
        assert saida instanceof SaidaImagem : "IMAGEM deveria criar SaidaImagem";
    }

    private static void testaTodosOsTipos() {
        SaidaFactory fabrica = new SaidaFactory();
        for (SaidaEnum tipo : SaidaEnum.values()) {
            assert fabrica.criar(tipo) != null : "tipo " + tipo + " não deveria devolver null";
        }
    }

    public static void main(String[] args) {
        testaCriarTexto();
        testaCriarImagem();
        testaTodosOsTipos();
    }
}