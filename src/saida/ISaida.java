package saida;

import java.nio.file.Path;

public interface ISaida {
    void exportar(DadosSaida dados, Path caminho);
}
