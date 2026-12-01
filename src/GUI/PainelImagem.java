package GUI;

import javax.swing.JPanel;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class PainelImagem extends JPanel {

    private BufferedImage imagem;
    private double escala = 1.0;

    public void setImagem(BufferedImage img, Dimension areaImagem) {
        this.imagem = img;
        atualizarEscalaImagem(areaImagem);
    }

    public void atualizarEscalaImagem(Dimension areaImagem) {
        if (imagem == null || areaImagem == null || areaImagem.width <= 0 || areaImagem.height <= 0) {
            escala = 1.0;
            setPreferredSize(new Dimension(0, 0));
            revalidate();
            repaint();
            return;
        }

        if (imagem.getWidth() > areaImagem.width || imagem.getHeight() > areaImagem.height) {
            escala = 1.0;
        } else {
            double escalaLargura = (double) areaImagem.width / imagem.getWidth();
            double escalaAltura = (double) areaImagem.height / imagem.getHeight();
            escala = Math.max(escalaLargura, escalaAltura);
        }

        int larguraExibicao = (int) Math.ceil(imagem.getWidth() * escala);
        int alturaExibicao = (int) Math.ceil(imagem.getHeight() * escala);

        setPreferredSize(new Dimension(larguraExibicao, alturaExibicao));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (imagem == null) {
            return;
        }

        int larguraExibicao = (int) Math.ceil(imagem.getWidth() * escala);
        int alturaExibicao = (int) Math.ceil(imagem.getHeight() * escala);

        g.drawImage(imagem, 0, 0, larguraExibicao, alturaExibicao, this);
    }
}