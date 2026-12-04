/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: UrnaJanelaPrincipal.java
 */
package br.gov.justicaeleitoral.urna.visao;

import br.gov.justicaeleitoral.urna.controle.UrnaControle;
import br.gov.justicaeleitoral.urna.modelo.Candidato;
import br.gov.justicaeleitoral.urna.modelo.CargoEleitoral;
import br.gov.justicaeleitoral.urna.modelo.Partido;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

/**
 * Janela principal que exibe a Urna Eletronica e a lista visual de candidatos a Vereador e Prefeito.
 */
public class UrnaJanelaPrincipal extends JFrame {
    /* Constante de serializacao */
    private static final long serialVersionUID = 1L;

    /* Referencia ao controlador e componentes graficos da tela */
    private UrnaControle urnaControle;
    private JLabel rotuloCabecalhoVoto;
    private JLabel rotuloCargoAtual;
    private JPanel painelCaixasDigitos;
    private JLabel rotuloNomeCandidato;
    private JLabel rotuloPartidoCandidato;
    private JLabel rotuloAvisoEspecial;
    private JLabel rotuloFotoCandidato;
    private JLabel rotuloInstrucoesRodape;
    private JTabbedPane abasCandidatos;
    private JPanel painelListaVereadores;
    private JPanel painelListaPrefeitos;

    public UrnaJanelaPrincipal() {
        configurarJanelaPrincipal();
        construirComponentesInterface();
        configurarAtalhosTecladoFisico();
    }

    // --- Funcionalidade: Vinculacao com controlador e montagem da interface Swing ---

    public void vincularControle(UrnaControle urnaControle) {
        this.urnaControle = urnaControle;
    }

    private void configurarJanelaPrincipal() {
        setTitle("TSE - Simulador de Urna Eletrônica (Vereador e Prefeito)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1260, 610);
        setResizable(false);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(210, 215, 224));
        setLayout(new BorderLayout());
    }

    private void construirComponentesInterface() {
        JPanel painelPrincipal = new JPanel(new BorderLayout(18, 0));
        painelPrincipal.setBackground(new Color(210, 215, 224));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        /* Gabinete fisico da Urna Eletronica (Visor + Teclado) */
        JPanel painelGabineteUrna = new JPanel(new BorderLayout(16, 0));
        painelGabineteUrna.setBackground(new Color(232, 235, 240));
        painelGabineteUrna.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(145, 152, 162), 2),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        painelGabineteUrna.add(criarPainelVisorEsquerdo(), BorderLayout.CENTER);
        painelGabineteUrna.add(criarPainelTecladoDireito(), BorderLayout.EAST);

        painelPrincipal.add(painelGabineteUrna, BorderLayout.CENTER);
        painelPrincipal.add(criarPainelColaCandidatos(), BorderLayout.EAST);

        add(painelPrincipal, BorderLayout.CENTER);
    }

    private void configurarAtalhosTecladoFisico() {
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent eventoTeclado) {
                if (urnaControle == null) {
                    return;
                }
                char caractere = eventoTeclado.getKeyChar();
                if (caractere >= '0' && caractere <= '9') {
                    urnaControle.registrarDigitoNumerico(String.valueOf(caractere));
                } else if (eventoTeclado.getKeyCode() == KeyEvent.VK_BACK_SPACE
                        || eventoTeclado.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    urnaControle.corrigirEntradaAtual();
                } else if (eventoTeclado.getKeyCode() == KeyEvent.VK_ENTER) {
                    urnaControle.confirmarOperacaoAtual();
                }
            }
        });
    }

    private JPanel criarPainelVisorEsquerdo() {
        JPanel painelVisor = new JPanel(new BorderLayout(10, 10));
        painelVisor.setBackground(new Color(248, 250, 252));
        painelVisor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(105, 112, 122), 3),
                BorderFactory.createEmptyBorder(16, 20, 12, 20)));

        /* Topo do visor */
        JPanel painelTopo = new JPanel(new GridLayout(2, 1, 0, 4));
        painelTopo.setOpaque(false);

        rotuloCabecalhoVoto = new JLabel("SEU VOTO PARA");
        rotuloCabecalhoVoto.setFont(new Font("SansSerif", Font.BOLD, 14));
        rotuloCabecalhoVoto.setForeground(new Color(70, 76, 84));

        rotuloCargoAtual = new JLabel("VEREADOR");
        rotuloCargoAtual.setFont(new Font("SansSerif", Font.BOLD, 28));
        rotuloCargoAtual.setForeground(new Color(22, 28, 36));

        painelTopo.add(rotuloCabecalhoVoto);
        painelTopo.add(rotuloCargoAtual);
        painelVisor.add(painelTopo, BorderLayout.NORTH);

        /* Centro do visor: caixas numericas, dados e foto */
        JPanel painelCentral = new JPanel(new BorderLayout(12, 0));
        painelCentral.setOpaque(false);

        JPanel painelDadosEsquerda = new JPanel(new GridLayout(4, 1, 0, 8));
        painelDadosEsquerda.setOpaque(false);

        painelCaixasDigitos = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 4));
        painelCaixasDigitos.setOpaque(false);

        rotuloNomeCandidato = new JLabel("");
        rotuloNomeCandidato.setFont(new Font("SansSerif", Font.BOLD, 16));
        rotuloNomeCandidato.setForeground(new Color(20, 25, 32));

        rotuloPartidoCandidato = new JLabel("");
        rotuloPartidoCandidato.setFont(new Font("SansSerif", Font.BOLD, 15));
        rotuloPartidoCandidato.setForeground(new Color(24, 62, 114));

        rotuloAvisoEspecial = new JLabel("");
        rotuloAvisoEspecial.setFont(new Font("SansSerif", Font.BOLD, 20));

        painelDadosEsquerda.add(painelCaixasDigitos);
        painelDadosEsquerda.add(rotuloNomeCandidato);
        painelDadosEsquerda.add(rotuloPartidoCandidato);
        painelDadosEsquerda.add(rotuloAvisoEspecial);

        rotuloFotoCandidato = new JLabel("", SwingConstants.CENTER);
        rotuloFotoCandidato.setPreferredSize(new Dimension(142, 172));
        rotuloFotoCandidato.setBorder(BorderFactory.createLineBorder(new Color(175, 182, 192), 2));
        rotuloFotoCandidato.setVisible(false);

        painelCentral.add(painelDadosEsquerda, BorderLayout.CENTER);
        painelCentral.add(rotuloFotoCandidato, BorderLayout.EAST);
        painelVisor.add(painelCentral, BorderLayout.CENTER);

        /* Rodape de instrucoes da urna */
        rotuloInstrucoesRodape = new JLabel("<html>Aperte a tecla:<br>CONFIRMA para CONFIRMAR este voto<br>CORRIGE para REINICIAR este voto</html>");
        rotuloInstrucoesRodape.setFont(new Font("SansSerif", Font.PLAIN, 13));
        rotuloInstrucoesRodape.setForeground(new Color(35, 40, 46));
        rotuloInstrucoesRodape.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(95, 102, 112)),
                BorderFactory.createEmptyBorder(8, 2, 2, 2)));
        painelVisor.add(rotuloInstrucoesRodape, BorderLayout.SOUTH);

        return painelVisor;
    }

    private JPanel criarPainelTecladoDireito() {
        JPanel painelLateral = new JPanel(new BorderLayout(0, 12));
        painelLateral.setPreferredSize(new Dimension(326, 0));
        painelLateral.setOpaque(false);

        /* Cabecalho vetorial da Justica Eleitoral */
        painelLateral.add(new PainelBrasaoEleitoral(), BorderLayout.NORTH);

        /* Bloco escuro do teclado numerico e teclas de acao */
        JPanel painelTecladoEscuro = new JPanel(new BorderLayout(0, 14));
        painelTecladoEscuro.setBackground(new Color(44, 46, 52));
        painelTecladoEscuro.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(28, 30, 34), 2),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));

        JPanel gradeNumeros = new JPanel(new GridBagLayout());
        gradeNumeros.setOpaque(false);
        GridBagConstraints restricoes = new GridBagConstraints();
        restricoes.insets = new Insets(6, 8, 6, 8);
        restricoes.fill = GridBagConstraints.BOTH;
        restricoes.weightx = 1.0;
        restricoes.weighty = 1.0;

        int numeroAtual = 1;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                String textoDigito = String.valueOf(numeroAtual);
                restricoes.gridx = j;
                restricoes.gridy = i;
                gradeNumeros.add(criarBotaoNumerico(textoDigito), restricoes);
                numeroAtual++;
            }
        }

        restricoes.gridx = 1;
        restricoes.gridy = 3;
        gradeNumeros.add(criarBotaoNumerico("0"), restricoes);

        painelTecladoEscuro.add(gradeNumeros, BorderLayout.CENTER);

        /* Teclas BRANCO, CORRIGE e CONFIRMA */
        JPanel painelAcoes = new JPanel(new GridLayout(1, 3, 10, 0));
        painelAcoes.setOpaque(false);
        painelAcoes.setPreferredSize(new Dimension(0, 56));

        BotaoTeclaUrna botaoBranco = new BotaoTeclaUrna("BRANCO", new Color(245, 246, 248), Color.BLACK, false);
        botaoBranco.addActionListener(evento -> {
            if (urnaControle != null) {
                urnaControle.selecionarVotoBranco();
            }
            requestFocusInWindow();
        });

        BotaoTeclaUrna botaoCorrige = new BotaoTeclaUrna("CORRIGE", new Color(235, 115, 35), Color.BLACK, false);
        botaoCorrige.addActionListener(evento -> {
            if (urnaControle != null) {
                urnaControle.corrigirEntradaAtual();
            }
            requestFocusInWindow();
        });

        BotaoTeclaUrna botaoConfirma = new BotaoTeclaUrna("CONFIRMA", new Color(46, 168, 74), Color.BLACK, false);
        botaoConfirma.addActionListener(evento -> {
            if (urnaControle != null) {
                urnaControle.confirmarOperacaoAtual();
            }
            requestFocusInWindow();
        });

        painelAcoes.add(botaoBranco);
        painelAcoes.add(botaoCorrige);
        painelAcoes.add(botaoConfirma);
        painelTecladoEscuro.add(painelAcoes, BorderLayout.SOUTH);

        painelLateral.add(painelTecladoEscuro, BorderLayout.CENTER);
        return painelLateral;
    }

    private JPanel criarPainelColaCandidatos() {
        JPanel painelDireito = new JPanel(new BorderLayout(0, 8));
        painelDireito.setPreferredSize(new Dimension(350, 0));
        painelDireito.setBackground(Color.WHITE);
        painelDireito.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(145, 152, 162), 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel rotuloTituloCola = new JLabel("CANDIDATOS REGISTRADOS", SwingConstants.CENTER);
        rotuloTituloCola.setFont(new Font("SansSerif", Font.BOLD, 15));
        rotuloTituloCola.setOpaque(true);
        rotuloTituloCola.setBackground(new Color(22, 56, 99));
        rotuloTituloCola.setForeground(Color.WHITE);
        rotuloTituloCola.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
        painelDireito.add(rotuloTituloCola, BorderLayout.NORTH);

        painelListaVereadores = new JPanel();
        painelListaVereadores.setLayout(new BoxLayout(painelListaVereadores, BoxLayout.Y_AXIS));
        painelListaVereadores.setBackground(new Color(245, 247, 250));

        painelListaPrefeitos = new JPanel();
        painelListaPrefeitos.setLayout(new BoxLayout(painelListaPrefeitos, BoxLayout.Y_AXIS));
        painelListaPrefeitos.setBackground(new Color(245, 247, 250));

        JScrollPane rolagemVereadores = new JScrollPane(painelListaVereadores);
        rolagemVereadores.getVerticalScrollBar().setUnitIncrement(16);
        rolagemVereadores.setBorder(BorderFactory.createEmptyBorder());

        JScrollPane rolagemPrefeitos = new JScrollPane(painelListaPrefeitos);
        rolagemPrefeitos.getVerticalScrollBar().setUnitIncrement(16);
        rolagemPrefeitos.setBorder(BorderFactory.createEmptyBorder());

        abasCandidatos = new JTabbedPane();
        abasCandidatos.setFont(new Font("SansSerif", Font.BOLD, 12));
        abasCandidatos.addTab("Vereadores (8)", rolagemVereadores);
        abasCandidatos.addTab("Prefeitos (4)", rolagemPrefeitos);

        painelDireito.add(abasCandidatos, BorderLayout.CENTER);

        JLabel rotuloDicaSenha = new JLabel(
                "<html><center>Senha Mesário (Iniciar / Encerrar): <b>99999</b><br><i>Fotos dos prefeitos na pasta: <b>fotos-candidatos/</b></i></center></html>",
                SwingConstants.CENTER);
        rotuloDicaSenha.setFont(new Font("SansSerif", Font.PLAIN, 11));
        rotuloDicaSenha.setForeground(new Color(65, 70, 78));
        rotuloDicaSenha.setBorder(BorderFactory.createEmptyBorder(4, 4, 2, 4));
        painelDireito.add(rotuloDicaSenha, BorderLayout.SOUTH);

        return painelDireito;
    }

    private BotaoTeclaUrna criarBotaoNumerico(String digito) {
        BotaoTeclaUrna botao = new BotaoTeclaUrna(digito, new Color(24, 26, 30), Color.WHITE, true);
        botao.addActionListener(evento -> {
            if (urnaControle != null) {
                urnaControle.registrarDigitoNumerico(digito);
            }
            requestFocusInWindow();
        });
        return botao;
    }

    // --- Funcionalidade: Preenchimento da lista visual de candidatos ---

    public void carregarListaCandidatosNaTela(
            List<Candidato> vereadores,
            List<Candidato> prefeitos) {
        abasCandidatos.setTitleAt(0, "Vereadores (" + vereadores.size() + ")");
        abasCandidatos.setTitleAt(1, "Prefeitos (" + prefeitos.size() + ")");
        preencherPainelComCartoesCandidatos(painelListaVereadores, vereadores);
        preencherPainelComCartoesCandidatos(painelListaPrefeitos, prefeitos);
    }

    public void selecionarAbaCargoNaCola(CargoEleitoral cargo) {
        if (cargo == CargoEleitoral.VEREADOR) {
            abasCandidatos.setSelectedIndex(0);
        } else {
            abasCandidatos.setSelectedIndex(1);
        }
    }

    private void preencherPainelComCartoesCandidatos(
            JPanel painelDestino,
            List<Candidato> candidatos) {
        painelDestino.removeAll();
        painelDestino.add(Box.createVerticalStrut(6));

        for (int i = 0; i < candidatos.size(); i++) {
            Candidato candidato = candidatos.get(i);
            painelDestino.add(criarCartaoCandidato(candidato));
            painelDestino.add(Box.createVerticalStrut(6));
        }

        painelDestino.revalidate();
        painelDestino.repaint();
    }

    private JPanel criarCartaoCandidato(Candidato candidato) {
        JPanel cartao = new JPanel(new BorderLayout(10, 0));
        cartao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        cartao.setBackground(Color.WHITE);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(208, 214, 222), 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));

        JLabel rotuloMiniatura = new JLabel(GeradorAvatarCandidato.criarMiniaturaCandidato(candidato));
        cartao.add(rotuloMiniatura, BorderLayout.WEST);

        JPanel painelInformacoes = new JPanel(new GridLayout(3, 1));
        painelInformacoes.setOpaque(false);

        JLabel rotuloNumero = new JLabel("Número: " + candidato.obterNumero());
        rotuloNumero.setFont(new Font("SansSerif", Font.BOLD, 13));
        rotuloNumero.setForeground(new Color(20, 62, 114));

        JLabel rotuloNome = new JLabel(candidato.obterNome());
        rotuloNome.setFont(new Font("SansSerif", Font.BOLD, 12));
        rotuloNome.setForeground(new Color(28, 34, 42));

        JLabel rotuloPartido = new JLabel(
                candidato.obterPartido().obterSigla() + " - " + candidato.obterPartido().obterNomeCompleto());
        rotuloPartido.setFont(new Font("SansSerif", Font.PLAIN, 11));
        rotuloPartido.setForeground(new Color(92, 98, 108));

        painelInformacoes.add(rotuloNumero);
        painelInformacoes.add(rotuloNome);
        painelInformacoes.add(rotuloPartido);

        cartao.add(painelInformacoes, BorderLayout.CENTER);
        return cartao;
    }

    // --- Funcionalidade: Atualizacao dos estados visuais do visor ---

    public void exibirTelaAguardandoSenha(String senhaDigitada, int totalDigitos) {
        rotuloCabecalhoVoto.setText("CONTROLE DO MESÁRIO");
        rotuloCargoAtual.setText("INICIAR VOTAÇÃO");
        desenharCaixasDigitos(senhaDigitada, totalDigitos, true);
        rotuloNomeCandidato.setText("Digite a senha de liberação: 99999");
        rotuloPartidoCandidato.setForeground(new Color(55, 62, 70));
        rotuloPartidoCandidato.setText("Ao confirmar, a Zerésima será exibida.");
        rotuloAvisoEspecial.setText("");
        rotuloFotoCandidato.setVisible(false);
        rotuloInstrucoesRodape.setText(
                "<html>Digite <b>99999</b> e pressione a tecla verde <b>CONFIRMA</b> para iniciar.</html>");
    }

    public void exibirTelaDigitacaoEmAndamento(
            CargoEleitoral cargo,
            String digitosDigitados,
            int totalDigitos,
            Partido partidoIdentificado) {
        rotuloCabecalhoVoto.setText("SEU VOTO PARA");
        rotuloCargoAtual.setText(cargo.obterDescricao().toUpperCase());
        desenharCaixasDigitos(digitosDigitados, totalDigitos, false);
        rotuloNomeCandidato.setText("");
        rotuloAvisoEspecial.setText("");
        rotuloFotoCandidato.setVisible(false);

        if (partidoIdentificado != null) {
            rotuloPartidoCandidato.setForeground(new Color(20, 62, 114));
            rotuloPartidoCandidato.setText(
                    "Partido: " + partidoIdentificado.obterSigla()
                            + " - " + partidoIdentificado.obterNomeCompleto());
        } else if (digitosDigitados.length() >= 2 && !digitosDigitados.startsWith("99")) {
            rotuloPartidoCandidato.setForeground(new Color(185, 28, 28));
            rotuloPartidoCandidato.setText("Partido: INEXISTENTE");
        } else {
            rotuloPartidoCandidato.setForeground(new Color(55, 62, 70));
            rotuloPartidoCandidato.setText("");
        }

        if (cargo == CargoEleitoral.VEREADOR) {
            rotuloInstrucoesRodape.setText(
                    "<html>Digite o número do candidato (ou <b>99999</b> para encerrar a eleição).<br>Aperte <b>BRANCO</b> para votar em branco ou <b>CORRIGE</b> para limpar.</html>");
        } else {
            rotuloInstrucoesRodape.setText(
                    "<html>Digite o número do candidato.<br>Aperte <b>BRANCO</b> para votar em branco ou <b>CORRIGE</b> para limpar.</html>");
        }
    }

    public void exibirTelaCandidatoValido(
            CargoEleitoral cargo,
            String numeroDigitado,
            Candidato candidato) {
        rotuloCabecalhoVoto.setText("SEU VOTO PARA");
        rotuloCargoAtual.setText(cargo.obterDescricao().toUpperCase());
        desenharCaixasDigitos(numeroDigitado, cargo.obterQuantidadeDigitos(), false);

        rotuloNomeCandidato.setText("Nome: " + candidato.obterNome());
        rotuloPartidoCandidato.setForeground(new Color(20, 62, 114));
        rotuloPartidoCandidato.setText(
                "Partido: " + candidato.obterPartido().obterSigla()
                        + " - " + candidato.obterPartido().obterNomeCompleto());
        rotuloAvisoEspecial.setText("");

        rotuloFotoCandidato.setIcon(GeradorAvatarCandidato.criarFotoCandidato(candidato));
        rotuloFotoCandidato.setVisible(true);

        rotuloInstrucoesRodape.setText(
                "<html>Aperte a tecla:<br><b>CONFIRMA</b> para CONFIRMAR este voto<br><b>CORRIGE</b> para REINICIAR este voto</html>");
    }

    public void exibirTelaNumeroErradoNulo(CargoEleitoral cargo, String numeroDigitado) {
        rotuloCabecalhoVoto.setText("SEU VOTO PARA");
        rotuloCargoAtual.setText(cargo.obterDescricao().toUpperCase());
        desenharCaixasDigitos(numeroDigitado, cargo.obterQuantidadeDigitos(), false);

        rotuloNomeCandidato.setText("NÚMERO ERRADO");
        rotuloPartidoCandidato.setForeground(new Color(55, 62, 70));
        rotuloPartidoCandidato.setText("Candidato inexistente no cadastro eleitoral.");
        rotuloAvisoEspecial.setForeground(new Color(185, 28, 28));
        rotuloAvisoEspecial.setText("VOTO NULO");
        rotuloFotoCandidato.setVisible(false);

        rotuloInstrucoesRodape.setText(
                "<html>Aperte a tecla:<br><b>CONFIRMA</b> para CONFIRMAR o voto NULO<br><b>CORRIGE</b> para REINICIAR este voto</html>");
    }

    public void exibirTelaVotoBranco(CargoEleitoral cargo) {
        rotuloCabecalhoVoto.setText("SEU VOTO PARA");
        rotuloCargoAtual.setText(cargo.obterDescricao().toUpperCase());
        painelCaixasDigitos.removeAll();
        painelCaixasDigitos.revalidate();
        painelCaixasDigitos.repaint();

        rotuloNomeCandidato.setText("");
        rotuloPartidoCandidato.setText("");
        rotuloAvisoEspecial.setForeground(new Color(30, 35, 40));
        rotuloAvisoEspecial.setText("VOTO EM BRANCO");
        rotuloFotoCandidato.setVisible(false);

        rotuloInstrucoesRodape.setText(
                "<html>Aperte a tecla:<br><b>CONFIRMA</b> para CONFIRMAR o voto em BRANCO<br><b>CORRIGE</b> para REINICIAR este voto</html>");
    }

    public void exibirTelaSenhaEncerramentoDigitada(String senhaDigitada) {
        rotuloCabecalhoVoto.setText("CONTROLE DO MESÁRIO");
        rotuloCargoAtual.setText("ENCERRAR VOTAÇÃO");
        desenharCaixasDigitos(senhaDigitada, 5, true);
        rotuloNomeCandidato.setText("Senha de encerramento reconhecida.");
        rotuloPartidoCandidato.setText("");
        rotuloAvisoEspecial.setForeground(new Color(24, 90, 150));
        rotuloAvisoEspecial.setText("CONFIRME PARA APURAR");
        rotuloFotoCandidato.setVisible(false);
        rotuloInstrucoesRodape.setText(
                "<html>Aperte <b>CONFIRMA</b> para finalizar a votação e abrir o relatório final.</html>");
    }

    public void exibirTelaFimVotacao() {
        rotuloCabecalhoVoto.setText("");
        rotuloCargoAtual.setText("FIM");
        rotuloCargoAtual.setFont(new Font("SansSerif", Font.BOLD, 68));
        painelCaixasDigitos.removeAll();
        painelCaixasDigitos.revalidate();
        painelCaixasDigitos.repaint();

        rotuloNomeCandidato.setText("VOTO REGISTRADO COM SUCESSO!");
        rotuloPartidoCandidato.setForeground(new Color(55, 62, 70));
        rotuloPartidoCandidato.setText("Aguarde a liberação para o próximo eleitor...");
        rotuloAvisoEspecial.setText("");
        rotuloFotoCandidato.setVisible(false);
        rotuloInstrucoesRodape.setText("Votação concluída.");
    }

    public void exibirTelaUrnaEncerrada() {
        rotuloCabecalhoVoto.setText("JUSTIÇA ELEITORAL");
        rotuloCargoAtual.setFont(new Font("SansSerif", Font.BOLD, 28));
        rotuloCargoAtual.setText("VOTAÇÃO ENCERRADA");
        painelCaixasDigitos.removeAll();
        painelCaixasDigitos.revalidate();
        painelCaixasDigitos.repaint();

        rotuloNomeCandidato.setText("Apuração finalizada.");
        rotuloPartidoCandidato.setForeground(new Color(55, 62, 70));
        rotuloPartidoCandidato.setText("Confira o relatório na janela de resultados.");
        rotuloAvisoEspecial.setText("");
        rotuloFotoCandidato.setVisible(false);
        rotuloInstrucoesRodape.setText("Urna bloqueada após encerramento.");
    }

    public void exibirMensagemAlerta(String mensagem) {
        rotuloAvisoEspecial.setForeground(new Color(185, 28, 28));
        rotuloAvisoEspecial.setText(mensagem);
    }

    private void desenharCaixasDigitos(String digitos, int quantidadeCaixas, boolean ocultarComAsterisco) {
        rotuloCargoAtual.setFont(new Font("SansSerif", Font.BOLD, 28));
        painelCaixasDigitos.removeAll();

        for (int i = 0; i < quantidadeCaixas; i++) {
            String caractere = "";
            if (i < digitos.length()) {
                caractere = ocultarComAsterisco ? "*" : String.valueOf(digitos.charAt(i));
            }
            JLabel caixa = new JLabel(caractere, SwingConstants.CENTER);
            caixa.setPreferredSize(new Dimension(40, 48));
            caixa.setFont(new Font("SansSerif", Font.BOLD, 24));
            caixa.setOpaque(true);
            caixa.setBackground(Color.WHITE);
            caixa.setBorder(BorderFactory.createLineBorder(new Color(28, 32, 38), 2));
            painelCaixasDigitos.add(caixa);
        }

        painelCaixasDigitos.revalidate();
        painelCaixasDigitos.repaint();
    }
}
