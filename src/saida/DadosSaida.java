package saida;

import terreno.Terreno;

import java.awt.image.BufferedImage;

public class DadosSaida {
    private final Terreno terreno;
    private final BufferedImage imagem;

    public DadosSaida (Terreno terreno, BufferedImage imagem){
        this.terreno = terreno;
        this.imagem = imagem;
    }

    public Terreno getTerreno() {
        return terreno;
    }

    public BufferedImage getImagem() {
        return imagem;
    }

}
