package GUI;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import javax.swing.text.StyleContext;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import controlador.Controlador;
import enums.AlgoritmoEnum;
import enums.PaletaEnum;
import enums.SaidaEnum;
import enums.TamanhosEnum;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Locale;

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
        painelImagem.setLayout(new BorderLayout());
        painelImagem.add(scrollImagem, BorderLayout.CENTER);
        painelPaletaCores.setLayout(new BorderLayout());
        painelPaletaCores.add(painelPaleta, BorderLayout.CENTER);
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
                selecionarPaleta();
            }
        });
        fatorDeSombreamentoCheckBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selecionarPaleta();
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
                new ComponentAdapter() {
                    @Override
                    public void componentResized(ComponentEvent e) {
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
        importarTerrenoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                importarArquivos(null);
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

    private void importarArquivos(File arquivo) {
        JFileChooser seletorArquivo = new JFileChooser();
        seletorArquivo.setDialogTitle("Importar um terreno");
        seletorArquivo.setSelectedFile(arquivo);
        int resp = seletorArquivo.showOpenDialog(this);
        if (resp != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File arq = seletorArquivo.getSelectedFile();
        try {
            BufferedImage imagemImportada = controlador.importarTerreno(arq.toPath());
            exibirImagem(imagemImportada);
            JOptionPane.showMessageDialog(this, "Terreno importado com sucesso!");
        } catch (RuntimeException err) {
            JOptionPane.showMessageDialog(
                    this, "Não foi possível importar o terreno: " + err.getMessage(), "Erro na importação",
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

    public void selecionarPaleta() {
        PaletaEnum paletaSelecionada = (PaletaEnum) seletorPaleta.getSelectedItem();

        if (paletaSelecionada == PaletaEnum.CINZA) {
            fatorDeSombreamentoCheckBox.setEnabled(false);
            fatorDeSombreamentoCheckBox.setSelected(false);
        } else {
            fatorDeSombreamentoCheckBox.setEnabled(true);
        }

        boolean sombra = fatorDeSombreamentoCheckBox.isSelected();

        if (paletaSelecionada == null) {
            return;
        }
        try {
            controlador.atualizarPaleta(paletaSelecionada, sombra);
            atualizarPainelCores();
            BufferedImage imagemAtualizada = controlador.atualizarImagemImportada();
            if (imagemAtualizada != null) {
                exibirImagem(imagemAtualizada);
            }
        } catch (IOException err) {
            JOptionPane.showMessageDialog(painelMain, "Não foi possível carregar a paleta selecionada!");
        }
    }

    public void atualizarPainelCores() {
        painelPaleta.setPaleta(controlador.obterPaleta());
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
            BufferedImage imagem = controlador.gerarImagem(algoritmo, seed, altura_min, altura_max, altura, largura);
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
            if (tamanhos == TamanhosEnum.PEQUENA_17) {
                BufferedImage imagem = controlador.gerarImagem(algoritmo, seed, altura_min, altura_max, 17, 17);
                exibirImagem(imagem);
            } else if (tamanhos == TamanhosEnum.MEDIA_65) {
                BufferedImage imagem = controlador.gerarImagem(algoritmo, seed, altura_min, altura_max, 65, 65);
                exibirImagem(imagem);
            } else if (tamanhos == TamanhosEnum.GRANDE_257) {
                BufferedImage imagem = controlador.gerarImagem(algoritmo, seed, altura_min, altura_max, 257, 257);
                exibirImagem(imagem);
            } else if (tamanhos == TamanhosEnum.GIGANTE_513) {
                BufferedImage imagem = controlador.gerarImagem(algoritmo, seed, altura_min, altura_max, 513, 513);
                exibirImagem(imagem);
            } else if (tamanhos == TamanhosEnum.ENORME_1025) {
                BufferedImage imagem = controlador.gerarImagem(algoritmo, seed, altura_min, altura_max, 1025, 1025);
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

    {
        // GUI initializer generated by IntelliJ IDEA GUI Designer
        // >>> IMPORTANT!! <<<
        // DO NOT EDIT OR ADD ANY CODE HERE!
        $$$setupUI$$$();
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        painelMain = new JPanel();
        painelMain.setLayout(new GridLayoutManager(3, 5, new Insets(0, 0, 0, 0), -1, -1));
        final Spacer spacer1 = new Spacer();
        painelMain.add(spacer1,
                new GridConstraints(1, 2, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_VERTICAL, 1,
                        GridConstraints.SIZEPOLICY_WANT_GROW, new Dimension(10, 10), new Dimension(10, 10),
                        new Dimension(10, 10), 0, false));
        final Spacer spacer2 = new Spacer();
        painelMain.add(spacer2,
                new GridConstraints(0, 1, 1, 3, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_WANT_GROW, 1, new Dimension(20, 20), new Dimension(20, 20),
                        new Dimension(20, 20), 0, false));
        final Spacer spacer3 = new Spacer();
        painelMain.add(spacer3,
                new GridConstraints(2, 1, 1, 3, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_WANT_GROW, 1, new Dimension(20, 20), new Dimension(20, 20),
                        new Dimension(20, 20), 0, false));
        final Spacer spacer4 = new Spacer();
        painelMain.add(spacer4,
                new GridConstraints(0, 0, 3, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_VERTICAL, 1,
                        GridConstraints.SIZEPOLICY_WANT_GROW, new Dimension(20, 20), new Dimension(20, 20),
                        new Dimension(20, 20), 0, false));
        final Spacer spacer5 = new Spacer();
        painelMain.add(spacer5,
                new GridConstraints(1, 4, 2, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_VERTICAL, 1,
                        GridConstraints.SIZEPOLICY_WANT_GROW, new Dimension(20, 20), new Dimension(20, 20),
                        new Dimension(20, 20), 0, false));
        painelConfiguracoes = new JPanel();
        painelConfiguracoes.setLayout(new GridLayoutManager(26, 2, new Insets(0, 0, 0, 0), -1, -1));
        painelMain.add(painelConfiguracoes,
                new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                        GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label1 = new JLabel();
        Font label1Font = this.$$$getFont$$$("Verdana", -1, -1, label1.getFont());
        if (label1Font != null)
            label1.setFont(label1Font);
        label1.setText("Algoritmo do gerador de terreno");
        painelConfiguracoes.add(label1,
                new GridConstraints(0, 0, 1, 2, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE,
                        GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        seletorAlgoritmo = new JComboBox();
        Font seletorAlgoritmoFont = this.$$$getFont$$$("Verdana", -1, -1, seletorAlgoritmo.getFont());
        if (seletorAlgoritmoFont != null)
            seletorAlgoritmo.setFont(seletorAlgoritmoFont);
        painelConfiguracoes.add(seletorAlgoritmo,
                new GridConstraints(1, 0, 1, 2, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        final Spacer spacer6 = new Spacer();
        painelConfiguracoes.add(spacer6,
                new GridConstraints(2, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_WANT_GROW, 1, new Dimension(20, 20), new Dimension(20, 20),
                        new Dimension(20, 20), 0, false));
        final JLabel label2 = new JLabel();
        Font label2Font = this.$$$getFont$$$("Verdana", -1, -1, label2.getFont());
        if (label2Font != null)
            label2.setFont(label2Font);
        label2.setText("Semente de geração do terreno (seed)");
        painelConfiguracoes.add(label2,
                new GridConstraints(3, 0, 1, 2, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE,
                        GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        campoSemente = new JTextField();
        Font campoSementeFont = this.$$$getFont$$$("Verdana", -1, -1, campoSemente.getFont());
        if (campoSementeFont != null)
            campoSemente.setFont(campoSementeFont);
        painelConfiguracoes.add(campoSemente,
                new GridConstraints(4, 0, 1, 2, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        final Spacer spacer7 = new Spacer();
        painelConfiguracoes.add(spacer7,
                new GridConstraints(5, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_WANT_GROW, 1, new Dimension(20, 20), new Dimension(20, 20),
                        new Dimension(20, 20), 0, false));
        final JLabel label3 = new JLabel();
        Font label3Font = this.$$$getFont$$$("Verdana", -1, -1, label3.getFont());
        if (label3Font != null)
            label3.setFont(label3Font);
        label3.setText("Altura das altitudes do terreno");
        painelConfiguracoes.add(label3,
                new GridConstraints(6, 0, 1, 2, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE,
                        GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        final JLabel label4 = new JLabel();
        Font label4Font = this.$$$getFont$$$("Verdana", -1, 10, label4.getFont());
        if (label4Font != null)
            label4.setFont(label4Font);
        label4.setText("Máxima");
        painelConfiguracoes.add(label4,
                new GridConstraints(7, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE,
                        GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        final JLabel label5 = new JLabel();
        Font label5Font = this.$$$getFont$$$("Verdana", -1, 10, label5.getFont());
        if (label5Font != null)
            label5.setFont(label5Font);
        label5.setText("Mínima");
        painelConfiguracoes.add(label5,
                new GridConstraints(7, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE,
                        GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        campoAltMaxima = new JTextField();
        Font campoAltMaximaFont = this.$$$getFont$$$("Verdana", -1, -1, campoAltMaxima.getFont());
        if (campoAltMaximaFont != null)
            campoAltMaxima.setFont(campoAltMaximaFont);
        painelConfiguracoes.add(campoAltMaxima,
                new GridConstraints(8, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        campoAltMinima = new JTextField();
        Font campoAltMinimaFont = this.$$$getFont$$$("Verdana", -1, -1, campoAltMinima.getFont());
        if (campoAltMinimaFont != null)
            campoAltMinima.setFont(campoAltMinimaFont);
        painelConfiguracoes.add(campoAltMinima,
                new GridConstraints(8, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        final Spacer spacer8 = new Spacer();
        painelConfiguracoes.add(spacer8,
                new GridConstraints(9, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_WANT_GROW, 1, new Dimension(20, 20), new Dimension(20, 20),
                        new Dimension(20, 20), 0, false));
        final JLabel label6 = new JLabel();
        Font label6Font = this.$$$getFont$$$("Verdana", -1, -1, label6.getFont());
        if (label6Font != null)
            label6.setFont(label6Font);
        label6.setText("Tamanho da matriz");
        painelConfiguracoes.add(label6,
                new GridConstraints(10, 0, 1, 2, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE,
                        GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        painelOpcoesTamanho = new JPanel();
        painelOpcoesTamanho.setLayout(new GridLayoutManager(1, 2, new Insets(0, 0, 0, 0), -1, -1));
        painelConfiguracoes.add(painelOpcoesTamanho,
                new GridConstraints(11, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                        GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        painelValueNoise = new JPanel();
        painelValueNoise.setLayout(new GridLayoutManager(2, 2, new Insets(0, 0, 0, 0), -1, -1));
        painelOpcoesTamanho.add(painelValueNoise,
                new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                        GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label7 = new JLabel();
        Font label7Font = this.$$$getFont$$$("Verdana", -1, 10, label7.getFont());
        if (label7Font != null)
            label7.setFont(label7Font);
        label7.setText("Largura");
        painelValueNoise.add(label7,
                new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE,
                        GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        campoTamLargura = new JTextField();
        Font campoTamLarguraFont = this.$$$getFont$$$("Verdana", -1, -1, campoTamLargura.getFont());
        if (campoTamLarguraFont != null)
            campoTamLargura.setFont(campoTamLarguraFont);
        painelValueNoise.add(campoTamLargura,
                new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        final JLabel label8 = new JLabel();
        Font label8Font = this.$$$getFont$$$("Verdana", -1, 10, label8.getFont());
        if (label8Font != null)
            label8.setFont(label8Font);
        label8.setText("Altura");
        painelValueNoise.add(label8,
                new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE,
                        GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        campoTamAltura = new JTextField();
        Font campoTamAlturaFont = this.$$$getFont$$$("Verdana", -1, -1, campoTamAltura.getFont());
        if (campoTamAlturaFont != null)
            campoTamAltura.setFont(campoTamAlturaFont);
        painelValueNoise.add(campoTamAltura,
                new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        painelDiamondSquare = new JPanel();
        painelDiamondSquare.setLayout(new GridLayoutManager(1, 1, new Insets(0, 0, 0, 0), -1, -1));
        painelOpcoesTamanho.add(painelDiamondSquare,
                new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                        GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        seletorTamanhosMatriz = new JComboBox();
        Font seletorTamanhosMatrizFont = this.$$$getFont$$$("Verdana", -1, -1, seletorTamanhosMatriz.getFont());
        if (seletorTamanhosMatrizFont != null)
            seletorTamanhosMatriz.setFont(seletorTamanhosMatrizFont);
        painelDiamondSquare.add(seletorTamanhosMatriz,
                new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        final Spacer spacer9 = new Spacer();
        painelConfiguracoes.add(spacer9,
                new GridConstraints(12, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_WANT_GROW, 1, new Dimension(20, 20), new Dimension(20, 20),
                        new Dimension(20, 20), 0, false));
        final JLabel label9 = new JLabel();
        Font label9Font = this.$$$getFont$$$("Verdana", -1, -1, label9.getFont());
        if (label9Font != null)
            label9.setFont(label9Font);
        label9.setText("Paleta de cores");
        painelConfiguracoes.add(label9,
                new GridConstraints(13, 0, 1, 2, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE,
                        GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        seletorPaleta = new JComboBox();
        Font seletorPaletaFont = this.$$$getFont$$$("Verdana", -1, -1, seletorPaleta.getFont());
        if (seletorPaletaFont != null)
            seletorPaleta.setFont(seletorPaletaFont);
        painelConfiguracoes.add(seletorPaleta,
                new GridConstraints(14, 0, 1, 2, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0,
                        false));
        final Spacer spacer10 = new Spacer();
        painelConfiguracoes.add(spacer10,
                new GridConstraints(15, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_WANT_GROW, 1, new Dimension(20, 20), new Dimension(20, 20),
                        new Dimension(20, 20), 0, false));
        painelPaletaCores = new JPanel();
        painelPaletaCores.setLayout(new GridLayoutManager(1, 1, new Insets(0, 0, 0, 0), -1, -1));
        painelConfiguracoes.add(painelPaletaCores,
                new GridConstraints(16, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null,
                        0, false));
        fatorDeSombreamentoCheckBox = new JCheckBox();
        Font fatorDeSombreamentoCheckBoxFont = this.$$$getFont$$$("Verdana", -1, -1,
                fatorDeSombreamentoCheckBox.getFont());
        if (fatorDeSombreamentoCheckBoxFont != null)
            fatorDeSombreamentoCheckBox.setFont(fatorDeSombreamentoCheckBoxFont);
        fatorDeSombreamentoCheckBox.setText("Fator de sombreamento?");
        painelConfiguracoes.add(fatorDeSombreamentoCheckBox,
                new GridConstraints(17, 0, 1, 2, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                        GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer11 = new Spacer();
        painelConfiguracoes.add(spacer11,
                new GridConstraints(18, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_WANT_GROW, 1, new Dimension(20, 20), new Dimension(20, 20),
                        new Dimension(20, 20), 0, false));
        gerarTerrenoButton = new JButton();
        Font gerarTerrenoButtonFont = this.$$$getFont$$$("Verdana", -1, -1, gerarTerrenoButton.getFont());
        if (gerarTerrenoButtonFont != null)
            gerarTerrenoButton.setFont(gerarTerrenoButtonFont);
        gerarTerrenoButton.setText("Gerar terreno");
        painelConfiguracoes.add(gerarTerrenoButton,
                new GridConstraints(19, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                        GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer12 = new Spacer();
        painelConfiguracoes.add(spacer12,
                new GridConstraints(20, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_WANT_GROW, 1, new Dimension(5, 5), new Dimension(5, 5),
                        new Dimension(5, 5), 0, false));
        exportarImagemButton = new JButton();
        Font exportarImagemButtonFont = this.$$$getFont$$$("Verdana", -1, -1, exportarImagemButton.getFont());
        if (exportarImagemButtonFont != null)
            exportarImagemButton.setFont(exportarImagemButtonFont);
        exportarImagemButton.setText("Exportar imagem");
        painelConfiguracoes.add(exportarImagemButton,
                new GridConstraints(21, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                        GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        exportarTerrenoButton = new JButton();
        Font exportarTerrenoButtonFont = this.$$$getFont$$$("Verdana", -1, -1, exportarTerrenoButton.getFont());
        if (exportarTerrenoButtonFont != null)
            exportarTerrenoButton.setFont(exportarTerrenoButtonFont);
        exportarTerrenoButton.setText(" Exportar terreno");
        painelConfiguracoes.add(exportarTerrenoButton,
                new GridConstraints(23, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                        GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer13 = new Spacer();
        painelConfiguracoes.add(spacer13,
                new GridConstraints(22, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_WANT_GROW, 1, new Dimension(5, 5), new Dimension(5, 5),
                        new Dimension(5, 5), 0, false));
        importarTerrenoButton = new JButton();
        Font importarTerrenoButtonFont = this.$$$getFont$$$("Verdana", -1, -1, importarTerrenoButton.getFont());
        if (importarTerrenoButtonFont != null)
            importarTerrenoButton.setFont(importarTerrenoButtonFont);
        importarTerrenoButton.setText("Importar terreno");
        importarTerrenoButton.setVisible(true);
        painelConfiguracoes.add(importarTerrenoButton,
                new GridConstraints(25, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                        GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer14 = new Spacer();
        painelConfiguracoes.add(spacer14,
                new GridConstraints(24, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                        GridConstraints.SIZEPOLICY_WANT_GROW, 1, new Dimension(5, 5), new Dimension(5, 5),
                        new Dimension(5, 5), 0, false));
        painelVisualizacao = new JPanel();
        painelVisualizacao.setLayout(new GridLayoutManager(1, 1, new Insets(0, 0, 0, 0), -1, -1));
        painelMain.add(painelVisualizacao,
                new GridConstraints(1, 3, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null,
                        0, false));
        painelImagem = new JPanel();
        painelImagem.setLayout(new GridLayoutManager(1, 1, new Insets(0, 0, 0, 0), -1, -1));
        painelVisualizacao.add(painelImagem,
                new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                        GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null,
                        0, true));
    }

    /**
     * @noinspection ALL
     */
    private Font $$$getFont$$$(String fontName, int style, int size, Font currentFont) {
        if (currentFont == null)
            return null;
        String resultName;
        if (fontName == null) {
            resultName = currentFont.getName();
        } else {
            Font testFont = new Font(fontName, Font.PLAIN, 10);
            if (testFont.canDisplay('a') && testFont.canDisplay('1')) {
                resultName = fontName;
            } else {
                resultName = currentFont.getName();
            }
        }
        Font font = new Font(resultName, style >= 0 ? style : currentFont.getStyle(),
                size >= 0 ? size : currentFont.getSize());
        boolean isMac = System.getProperty("os.name", "").toLowerCase(Locale.ENGLISH).startsWith("mac");
        Font fontWithFallback = isMac ? new Font(font.getFamily(), font.getStyle(), font.getSize())
                : new StyleContext().getFont(font.getFamily(), font.getStyle(), font.getSize());
        return fontWithFallback instanceof FontUIResource ? fontWithFallback : new FontUIResource(fontWithFallback);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return painelMain;
    }
}