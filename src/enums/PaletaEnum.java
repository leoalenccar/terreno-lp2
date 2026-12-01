package enums;

public enum PaletaEnum {
    CORES_30("Paleta com 30 cores"),
    CORES_30ALT("Paleta com 30 cores (versão alternativa)"),
    CORES_60("Paleta com 60 cores"),
    CINZA("Escala de cinza");

    private final String exibicao;

    PaletaEnum(String exibicao) {
        this.exibicao = exibicao;
    }

    @Override
    public String toString() {
        return exibicao;
    }
}
