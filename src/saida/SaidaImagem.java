package saida;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class SaidaImagem implements ISaida {
    private static final String FORMATO = "png";

    @Override
    public void exportar(DadosSaida dados, Path caminho) {
        if (dados == null) {
            throw new IllegalArgumentException("Os dados de saída não podem ser null");
        }
        if (caminho == null) {
            throw new IllegalArgumentException("O caminho não pode ser null");
        }
        BufferedImage imagem = dados.getImagem();
        if (imagem == null) {
            throw new IllegalArgumentException("Não há imagem para exportar");
        }

        try {
            Path pasta = caminho.toAbsolutePath().getParent();
            if (pasta != null) {
                Files.createDirectories(pasta);
            }
            try (OutputStream out = Files.newOutputStream(caminho)) {
                ImageIO.write(imagem, FORMATO, out);
            }
        } catch (IOException e) {
            try {
                Files.deleteIfExists(caminho);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
            throw new RuntimeException("Não foi possível gravar a imagem no caminho: " + caminho);
        }
    }

}
