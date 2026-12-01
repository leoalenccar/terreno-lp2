package enums;

public enum TamanhosEnum {
    PEQUENA_17("Matriz pequena (17x17)"),
    MEDIA_65("Matriz média (65x65)"),
    GRANDE_257("Matriz grande (257x257)"),
    GIGANTE_513("Matriz gigante (513x513)"),
    ENORME_1025("Matriz enorme (1025x1025)");

    private final String exibicao;

    TamanhosEnum(String exibicao) {
        this.exibicao = exibicao;
    }

    @Override
    public String toString() {
        return exibicao;
    }
}
