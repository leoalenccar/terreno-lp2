package saida;

import java.awt.image.BufferedImage;
import java.nio.file.Path;

public class SaidaImagem implements ISaida{
    @Override
    public void exportar(DadosSaida dados, Path caminho) {
        if (dados == null){
            throw new IllegalArgumentException("Os dados de saída não podem ser null");
        }
        if (caminho == null){
            throw new IllegalArgumentException("O caminho não pode ser null");
        }
        BufferedImage imagem = dados.getImagem();
        if (imagem == null){
            throw new IllegalArgumentException("Não há imagem para exportar");
        }
    }


}
