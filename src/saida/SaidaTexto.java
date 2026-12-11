package saida;

import terreno.Terreno;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class SaidaTexto implements ISaida {
    @Override
    public void exportar(DadosSaida dados, Path caminho) {
        if (dados == null) {
            throw new IllegalArgumentException("Os dados de saída não podem ser null");
        }
        if (caminho == null) {
            throw new IllegalArgumentException("O caminho não pode ser null");
        }
        Terreno terreno = dados.getTerreno();
        if (terreno == null) {
            throw new IllegalArgumentException("Não há terreno para exportar");
        }

        String texto = serializar(terreno);

        try {
            Path pasta = caminho.toAbsolutePath().getParent();
            if (pasta != null) {
                Files.createDirectories(pasta);
            }
            Files.writeString(caminho, texto);
        } catch (IOException err) {
            throw new RuntimeException("Não foi possível exportar o terreno para essa pasta/diretório: " + caminho,
                    err);
        }
    }

    private String serializar(Terreno terreno) {

        int linhas = terreno.getLinhas();
        int colunas = terreno.getColunas();
        String texto = "Tamanho: " + linhas + " x " + colunas + "\nMatriz:\n\n";
        for (int ii = 0; ii < linhas; ii++) {
            for (int jj = 0; jj < colunas; jj++) {
                String espaco = " ";
                if (jj == colunas - 1) {
                    espaco = "\n";
                }
                texto = texto.concat(Integer.toString(terreno.getAltitude(ii, jj)) + espaco);
            }
        }
        return texto;
    }
}