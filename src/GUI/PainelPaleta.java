package GUI;

import javax.swing.JPanel;

import java.awt.Color;
import java.awt.Graphics;

import renderizador.Paleta;

public class PainelPaleta extends JPanel {
    private Paleta paleta;

    public void setPaleta(Paleta paleta) {
        this.paleta = paleta;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (paleta == null || paleta.obterTamanho() == 0) {
            return;
        }

        int quantidade = paleta.obterTamanho();
        int largura = getWidth();
        int altura = getHeight();

        for (int i = 0; i < quantidade; i++) {
            int ini = i * largura / quantidade;
            int fim = (i + 1) * largura / quantidade;
            Color cor = paleta.obterCor(i);
            g.setColor(cor);
            g.fillRect(ini, 0, fim, altura);
        }
    }

}
