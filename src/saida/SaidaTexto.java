package saida;

import terreno.Terreno;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

public class SaidaTexto implements ISaida {
    //TODO: A interface deve permitir que o usuário selecione o caminho do arquivo
    static final Path ARQUIVO = Path.of("terreno.txt");

    @Override
    public void exportar(DadosSaida dados, Path caminho) {
        if (dados == null){
            throw new IllegalArgumentException("Os dados de saída não podem ser null");
        }
        if (caminho == null){
            throw new IllegalArgumentException("O caminho não pode ser null");
        }
        Terreno terreno = dados.getTerreno();
        if (terreno == null){
            throw new IllegalArgumentException("Não há imagem para exportar");
        }

        String texto = serializar(terreno);

        try{
            if (!Files.exists(caminho)){
                Files.createFile(caminho);
            }
            Files.writeString(caminho, texto);
        }catch (Exception e){
            //TODO: tratar exception de erro de arquivo
            System.out.println(e);
        }
    }

    private String serializar(Terreno terreno) {

        int linhas = terreno.getLinhas();
        int colunas = terreno.getColunas();
        String texto = "Tamanho: "+ linhas +" x " + colunas + "\nMatriz:\n\n";
        for (int ii = 0; ii < linhas; ii++) {
            for (int jj = 0; jj < colunas; jj++) {
                String espaco = " ";
                if (jj == colunas-1){
                    espaco = "\n"
                }
                texto = texto.concat(Integer.toString(terreno.getAltitude(ii,jj))+espaco);
            }
            texto = texto.concat("\n");
        }
        return texto;
    }
}
