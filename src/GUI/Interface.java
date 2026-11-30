package GUI;

import javax.swing.*;

import enums.AlgoritmoEnum;
import enums.TamanhosEnum;
import renderizador.Paleta;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class Interface extends JFrame {

    private JButton exportarImagemButton;
    private JButton exportarTerrenoButton;
    private JButton gerarTerrenoButton;
    private JComboBox<AlgoritmoEnum> seletorAlgoritmo;
    private JComboBox<Paleta> seletorPaleta;
    private JComboBox<TamanhosEnum> seletorTamanhosMatriz;
    private JTextField campoAltMaxima;
    private JTextField campoAltMinima;
    private JTextField campoTamAltura;
    private JTextField campoTamLargura;
    private JPanel painelMain;
    private JPanel painelValueNoise;
    private JPanel painelDiamondSquare;
    private JPanel painelOpcoesTamanho;
    private JPanel painelPaletaCores;
    private JTextField campoSemente;
    private PainelPaleta painelPaleta;

    public Interface() {
        setContentPane(painelMain);
        setTitle("Gerador de terreno");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        seletorAlgoritmo.setModel(new DefaultComboBoxModel<>(AlgoritmoEnum.values()));
        seletorAlgoritmo.setSelectedItem(AlgoritmoEnum.VALUE_NOISE);
        seletorTamanhosMatriz.setModel(new DefaultComboBoxModel<>(TamanhosEnum.values()));
        seletorTamanhosMatriz.setSelectedItem(TamanhosEnum.PEQUENO_17);
        painelPaleta = new PainelPaleta();
        painelPaletaCores.setLayout(new java.awt.BorderLayout());
        painelPaletaCores.add(painelPaleta, java.awt.BorderLayout.CENTER);
        gerarTerrenoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (seletorAlgoritmo.getSelectedItem() == AlgoritmoEnum.VALUE_NOISE) {
                    gerarTerrenoButtonValueNoise();
                } else {
                    gerarTerrenoButtonDiamondSquare();
                }
            }
        });
        seletorAlgoritmo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                atualizarPainelAlg();
            }
        });
        seletorPaleta.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Paleta paletaSelecionada = (Paleta) seletorPaleta.getSelectedItem();
                painelPaleta.setPaleta(paletaSelecionada);
            }
        });
        atualizarPainelAlg();
        exibirOpcoesPaleta();
        setVisible(true);
    }

    public void atualizarPainelAlg() {
        AlgoritmoEnum algoritmo = (AlgoritmoEnum) seletorAlgoritmo.getSelectedItem();
        boolean value_noise = algoritmo == AlgoritmoEnum.VALUE_NOISE;
        painelValueNoise.setVisible(value_noise);
        painelDiamondSquare.setVisible(!value_noise);
        painelOpcoesTamanho.revalidate();
        painelOpcoesTamanho.repaint();
    }

    void exibirOpcoesPaleta() {
        Path pastaPaletas = Path.of("terreno-lp2", "src", "renderizador", "paletas");
        File[] paletas = pastaPaletas.toFile().listFiles();

        if (paletas == null) {
            JOptionPane.showMessageDialog(painelMain,
                    "Não foi possível abrir a pasta das paletas!");
            return;
        }
        for (File paleta : paletas) {
            if (paleta.isFile() && paleta.getName().endsWith(".hex")) {
                try {
                    Paleta p = new Paleta(Path.of(paleta.getPath()));
                    seletorPaleta.addItem(p);
                } catch (IOException err) {
                    JOptionPane.showMessageDialog(painelMain, "Não foi possível ler a paleta" + paleta.getName());
                }
            }
        }
    }

    public void gerarTerrenoButtonValueNoise() {
        int seed;
        int altura_min;
        int altura_max;
        int largura;
        int altura;
        if (campoSemente.getText().trim().isEmpty() || campoAltMinima.getText().trim().isEmpty()
                || campoAltMaxima.getText().trim().isEmpty()
                || campoTamLargura.getText().trim().isEmpty()
                || campoTamAltura.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(painelMain, "Nenhum dos campos podem estar vazios!");
            return;
        }
        try {
            AlgoritmoEnum algoritmo = (AlgoritmoEnum) seletorAlgoritmo.getSelectedItem();
            seed = Integer.parseInt(campoSemente.getText().trim());
            altura_min = Integer.parseInt(campoAltMinima.getText().trim());
            altura_max = Integer.parseInt(campoAltMaxima.getText().trim());
            largura = Integer.parseInt(campoTamLargura.getText().trim());
            altura = Integer.parseInt(campoTamAltura.getText().trim());

            if (largura <= 0 || altura <= 0) {
                JOptionPane.showMessageDialog(painelMain,
                        "A altura e/ou largura da matriz deve(m) ser maior(es) que zero!");
                return;
            }
            if (altura_min > altura_max) {
                JOptionPane.showMessageDialog(painelMain,
                        "A altura mínima não podem ser maior que a altura máxima!");
                return;
            }

            System.out.println("Algoritmo: " + algoritmo + "\n" + "Semente: " + Integer.toString(seed) + "\n" +
                    "Altura mínima: " + Integer.toString(altura_min) + "\n" +
                    "Altura máxima: " + Integer.toString(altura_max) + "\n" +
                    "Largura da matriz: " + Integer.toString(largura) + "\n" +
                    "Altura da matriz: " + Integer.toString(altura));
        } catch (NumberFormatException erro) {
            JOptionPane.showMessageDialog(painelMain, "Os campos não aceitam valores que não sejam inteiros!");
            return;
        }
    }

    public void gerarTerrenoButtonDiamondSquare() {
        int seed;
        int altura_min;
        int altura_max;
        if (campoSemente.getText().trim().isEmpty() || campoAltMinima.getText().trim().isEmpty()
                || campoAltMaxima.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(painelMain, "Nenhum dos campos podem estar vazios!");
            return;
        }
        try {
            AlgoritmoEnum algoritmo = (AlgoritmoEnum) seletorAlgoritmo.getSelectedItem();
            seed = Integer.parseInt(campoSemente.getText().trim());
            altura_min = Integer.parseInt(campoAltMinima.getText().trim());
            altura_max = Integer.parseInt(campoAltMaxima.getText().trim());
            TamanhosEnum tamanhos = (TamanhosEnum) seletorTamanhosMatriz.getSelectedItem();

            if (altura_min > altura_max) {
                JOptionPane.showMessageDialog(painelMain,
                        "A altura mínima não podem ser maior que a altura máxima!");
                return;
            }

            System.out.println("Algoritmo: " + algoritmo + "\n" + "Semente: " + Integer.toString(seed) + "\n" +
                    "Altura mínima: " + Integer.toString(altura_min) + "\n" +
                    "Altura máxima: " + Integer.toString(altura_max) + "\n" +
                    "Tamanho da matriz: " + tamanhos);
        } catch (NumberFormatException erro) {
            JOptionPane.showMessageDialog(painelMain, "Os campos não aceitam valores que não sejam números inteiros!");
            return;
        }
    }

    public static void main(String[] args) {
        new Interface();
    }
}
