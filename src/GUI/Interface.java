package GUI;

import javax.swing.*;

import controlador.Controlador;
import enums.AlgoritmoEnum;
import enums.PaletaEnum;
import enums.SaidaEnum;
import enums.TamanhosEnum;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Interface extends JFrame {
    private JButton exportarImagemButton;
    private JButton exportarTerrenoButton;
    private JButton gerarTerrenoButton;
    private JButton importarTerrenoButton;
    private JCheckBox fatorDeSombreamentoCheckBox;
    private JComboBox<AlgoritmoEnum> seletorAlgoritmo;
    private JComboBox<PaletaEnum> seletorPaleta;
    private JComboBox<TamanhosEnum> seletorTamanhosMatriz;
    private JTextField campoAltMaxima;
    private JTextField campoAltMinima;
    private JTextField campoSemente;
    private JTextField campoTamAltura;
    private JTextField campoTamLargura;
    private JPanel painelConfiguracoes;
    private JPanel painelDiamondSquare;
    private JPanel painelImagem;
    private JPanel painelMain;
    private JPanel painelOpcoesTamanho;
    private JPanel painelPaletaCores;
    private JPanel painelValueNoise;
    private JPanel painelVisualizacao;
    private final Controlador controlador;
    private final JScrollPane scrollImagem;
    private final PainelImagem painelExibicaoImagem;
    private final PainelPaleta painelPaleta;

    public Interface() {
        setContentPane(painelMain);
        setTitle("Gerador de terreno");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(850, 650);
        setLocationRelativeTo(null);
        controlador = new Controlador();
        painelPaleta = new PainelPaleta();
        painelExibicaoImagem = new PainelImagem();
        scrollImagem = new JScrollPane(painelExibicaoImagem, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollImagem.setPreferredSize(new Dimension(600, 450));
        scrollImagem.setMinimumSize(new Dimension(0, 0));
        seletorAlgoritmo.setModel(new DefaultComboBoxModel<>(AlgoritmoEnum.values()));
        seletorAlgoritmo.setSelectedItem(AlgoritmoEnum.VALUE_NOISE);
        seletorTamanhosMatriz.setModel(new DefaultComboBoxModel<>(TamanhosEnum.values()));
        seletorTamanhosMatriz.setSelectedItem(TamanhosEnum.PEQUENA_17);
        seletorPaleta.setModel(new DefaultComboBoxModel<>(PaletaEnum.values()));
        seletorPaleta.setSelectedItem(PaletaEnum.CORES_30);
        painelImagem.setMinimumSize(new Dimension(0, 0));
        painelImagem.setLayout(new java.awt.BorderLayout());
        painelImagem.add(scrollImagem, java.awt.BorderLayout.CENTER);
        painelPaletaCores.setLayout(new java.awt.BorderLayout());
        painelPaletaCores.add(painelPaleta, java.awt.BorderLayout.CENTER);
        painelOpcoesTamanho.setLayout(new BorderLayout());
        seletorAlgoritmo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                atualizarPainelAlg();
            }
        });
        seletorPaleta.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                atualizarPainelCores();
                if (seletorPaleta.getSelectedItem() == PaletaEnum.CINZA) {
                    fatorDeSombreamentoCheckBox.setEnabled(false);
                    fatorDeSombreamentoCheckBox.setSelected(false);
                } else {
                    fatorDeSombreamentoCheckBox.setEnabled(true);
                }
            }
        });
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
        scrollImagem.getViewport().addComponentListener(
                new java.awt.event.ComponentAdapter() {
                    @Override
                    public void componentResized(java.awt.event.ComponentEvent e) {
                        painelExibicaoImagem.atualizarEscalaImagem(scrollImagem.getViewport().getExtentSize());
                    }
                });
        exportarImagemButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportarArquivos(SaidaEnum.IMAGEM, "png");
            }
        });
        exportarTerrenoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportarArquivos(SaidaEnum.TEXTO, "txt");
            }
        });
        atualizarPainelAlg();
        atualizarPainelCores();
        fatorDeSombreamentoCheckBox.setEnabled(true);
        setVisible(true);
    }

    private void exportarArquivos(SaidaEnum tipo_saida, String extensao) {
        JFileChooser seletorArquivo = new JFileChooser();
        seletorArquivo.setDialogTitle("Exportar um arquivo");
        seletorArquivo.setSelectedFile(new File("terreno." + extensao));
        int resp = seletorArquivo.showSaveDialog(this);
        if (resp != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File arq = seletorArquivo.getSelectedFile();
        String nm = arq.getName();
        if (!nm.toLowerCase().endsWith("." + extensao)) {
            arq = new File(arq.getParentFile(), nm + "." + extensao);
        }
        if (arq.exists()) {
            int confirmacao = JOptionPane.showConfirmDialog(this,
                    "O arquivo digitado já existe! Deseja sobrescrever o arquivo antigo?", "Confirmação de arquivo",
                    JOptionPane.YES_NO_OPTION);
            if (confirmacao != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try {
            controlador.exportarArquivo(tipo_saida, arq.toPath());
            JOptionPane.showMessageDialog(this, "Sucesso! Arquivo exportado com êxito.");
        } catch (RuntimeException err) {
            JOptionPane.showMessageDialog(
                    this, "Não foi possível exportar o arquivo: " + err.getMessage(), "Erro na exportação",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exibirImagem(BufferedImage img) {
        painelExibicaoImagem.setImagem(img, scrollImagem.getViewport().getExtentSize());
    }

    public void atualizarPainelAlg() {
        AlgoritmoEnum algoritmo = (AlgoritmoEnum) seletorAlgoritmo.getSelectedItem();
        boolean value_noise = algoritmo == AlgoritmoEnum.VALUE_NOISE;
        painelOpcoesTamanho.removeAll();
        if (value_noise) {
            painelOpcoesTamanho.add(
                    painelValueNoise,
                    BorderLayout.NORTH);
        } else {
            painelOpcoesTamanho.add(
                    painelDiamondSquare,
                    BorderLayout.NORTH);
        }
        painelOpcoesTamanho.revalidate();
        painelOpcoesTamanho.repaint();
    }

    public void atualizarPainelCores() {
        PaletaEnum paletaSelecionada = (PaletaEnum) seletorPaleta.getSelectedItem();
        if (paletaSelecionada == null) {
            return;
        }
        try {
            controlador.selecionarPaleta(paletaSelecionada);
            painelPaleta.setPaleta(controlador.obterPaleta());
        } catch (IOException err) {
            JOptionPane.showMessageDialog(painelMain, "Não foi possível carregar a paleta selecionada!");
        }
    }

    public void gerarTerrenoButtonValueNoise() {
        long seed;
        int altura_min;
        int altura_max;
        int altura;
        int largura;
        if (campoSemente.getText().trim().isEmpty() || campoAltMinima.getText().trim().isEmpty()
                || campoAltMaxima.getText().trim().isEmpty()
                || campoTamAltura.getText().trim().isEmpty()
                || campoTamLargura.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(painelMain, "Nenhum dos campos podem estar vazios!");
            return;
        }
        try {
            AlgoritmoEnum algoritmo = (AlgoritmoEnum) seletorAlgoritmo.getSelectedItem();
            seed = Long.parseLong(campoSemente.getText().trim());
            altura_min = Integer.parseInt(campoAltMinima.getText().trim());
            altura_max = Integer.parseInt(campoAltMaxima.getText().trim());
            altura = Integer.parseInt(campoTamAltura.getText().trim());
            largura = Integer.parseInt(campoTamLargura.getText().trim());

            if (largura <= 0 || altura <= 0) {
                JOptionPane.showMessageDialog(painelMain,
                        "A altura e/ou largura da matriz deve(m) ser maior(es) que zero!");
                return;
            }
            if (altura_min >= altura_max) {
                JOptionPane.showMessageDialog(painelMain,
                        "A altura mínima não podem ser maior ou igual que a altura máxima!");
                return;
            }
            boolean sombra = fatorDeSombreamentoCheckBox.isSelected();
            BufferedImage imagem = controlador.gerarImagem(algoritmo, seed, altura_min, altura_max, altura, largura,
                    sombra);
            exibirImagem(imagem);
        } catch (NumberFormatException erro) {
            JOptionPane.showMessageDialog(painelMain, "Os campos não aceitam valores que não sejam inteiros!");
            return;
        }
    }

    public void gerarTerrenoButtonDiamondSquare() {
        long seed;
        int altura_min;
        int altura_max;
        if (campoSemente.getText().trim().isEmpty() || campoAltMinima.getText().trim().isEmpty()
                || campoAltMaxima.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(painelMain, "Nenhum dos campos podem estar vazios!");
            return;
        }
        try {
            AlgoritmoEnum algoritmo = (AlgoritmoEnum) seletorAlgoritmo.getSelectedItem();
            seed = Long.parseLong(campoSemente.getText().trim());
            altura_min = Integer.parseInt(campoAltMinima.getText().trim());
            altura_max = Integer.parseInt(campoAltMaxima.getText().trim());
            TamanhosEnum tamanhos = (TamanhosEnum) seletorTamanhosMatriz.getSelectedItem();

            if (altura_min > altura_max) {
                JOptionPane.showMessageDialog(painelMain,
                        "A altura mínima não podem ser maior que a altura máxima!");
                return;
            }
            boolean sombra = fatorDeSombreamentoCheckBox.isSelected();
            if (tamanhos == TamanhosEnum.PEQUENA_17) {
                BufferedImage imagem = controlador.gerarImagem(algoritmo, seed, altura_min, altura_max, 17, 17, sombra);
                exibirImagem(imagem);
            } else if (tamanhos == TamanhosEnum.MEDIA_65) {
                BufferedImage imagem = controlador.gerarImagem(algoritmo, seed, altura_min, altura_max, 65, 65, sombra);
                exibirImagem(imagem);
            } else if (tamanhos == TamanhosEnum.GRANDE_257) {
                BufferedImage imagem = controlador.gerarImagem(algoritmo, seed, altura_min, altura_max, 257, 257,
                        sombra);
                exibirImagem(imagem);
            } else if (tamanhos == TamanhosEnum.GIGANTE_513) {
                BufferedImage imagem = controlador.gerarImagem(algoritmo, seed, altura_min, altura_max, 513, 513,
                        sombra);
                exibirImagem(imagem);
            } else if (tamanhos == TamanhosEnum.ENORME_1025) {
                BufferedImage imagem = controlador.gerarImagem(algoritmo, seed, altura_min, altura_max, 1025, 1025,
                        sombra);
                exibirImagem(imagem);
            }
        } catch (NumberFormatException erro) {
            JOptionPane.showMessageDialog(painelMain, "Os campos não aceitam valores que não sejam números inteiros!");
            return;
        }
    }

    public static void main(String[] args) {
        new Interface();
    }
}