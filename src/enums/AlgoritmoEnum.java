package enums;

public enum AlgoritmoEnum {
    DIAMOND_SQUARE("Diamond-Square"),
    VALUE_NOISE("Value Noise");

    private final String exibicao;

    AlgoritmoEnum(String exibicao) {
        this.exibicao = exibicao;
    }

    @Override
    public String toString() {
        return exibicao;
    }
}
