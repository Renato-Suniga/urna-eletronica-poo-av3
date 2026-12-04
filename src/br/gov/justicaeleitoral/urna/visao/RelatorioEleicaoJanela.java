/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: RelatorioEleicaoJanela.java
 */
package br.gov.justicaeleitoral.urna.visao;

import br.gov.justicaeleitoral.urna.modelo.Candidato;
import br.gov.justicaeleitoral.urna.modelo.ResultadoCargo;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/**
 * Janela responsavel por exibir a Zeresima e o Relatorio Final da eleicao separado por cargo.
 */
public class RelatorioEleicaoJanela extends JDialog {
    /* Constante de serializacao */
    private static final long serialVersionUID = 1L;

    public RelatorioEleicaoJanela(
            Frame janelaPai,
            String tituloRelatorio,
            List<ResultadoCargo> resultadosPorCargo) {
        super(janelaPai, tituloRelatorio, true);
        construirInterfaceRelatorio(tituloRelatorio, resultadosPorCargo);
    }

    // --- Funcionalidade: Construcao e formatacao visual do relatorio ---

    private void construirInterfaceRelatorio(
            String tituloRelatorio,
            List<ResultadoCargo> resultadosPorCargo) {
        setSize(640, 580);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(12, 12));

        JLabel rotuloCabecalho = new JLabel(tituloRelatorio, SwingConstants.CENTER);
        rotuloCabecalho.setFont(new Font("SansSerif", Font.BOLD, 16));
        rotuloCabecalho.setOpaque(true);
        rotuloCabecalho.setBackground(new Color(22, 56, 99));
        rotuloCabecalho.setForeground(Color.WHITE);
        rotuloCabecalho.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
        add(rotuloCabecalho, BorderLayout.NORTH);

        JTextArea areaTextoRelatorio = new JTextArea();
        areaTextoRelatorio.setEditable(false);
        areaTextoRelatorio.setFont(new Font("Monospaced", Font.PLAIN, 14));
        areaTextoRelatorio.setBackground(new Color(252, 253, 255));
        areaTextoRelatorio.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        areaTextoRelatorio.setText(formatarTextoApuracao(resultadosPorCargo));
        areaTextoRelatorio.setCaretPosition(0);

        JScrollPane painelRolagem = new JScrollPane(areaTextoRelatorio);
        painelRolagem.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        add(painelRolagem, BorderLayout.CENTER);

        JPanel painelRodape = new JPanel();
        JButton botaoFechar = new JButton("Fechar Relatório");
        botaoFechar.setFont(new Font("SansSerif", Font.BOLD, 13));
        botaoFechar.addActionListener(evento -> dispose());
        painelRodape.add(botaoFechar);
        add(painelRodape, BorderLayout.SOUTH);
    }

    private String formatarTextoApuracao(List<ResultadoCargo> resultadosPorCargo) {
        StringBuilder construtorTexto = new StringBuilder();

        for (int i = 0; i < resultadosPorCargo.size(); i++) {
            ResultadoCargo resultado = resultadosPorCargo.get(i);
            construtorTexto.append("==========================================================\n");
            construtorTexto.append("CARGO: ")
                    .append(resultado.obterCargo().obterDescricao().toUpperCase())
                    .append("\n");
            construtorTexto.append("==========================================================\n");

            List<Candidato> candidatos = resultado.obterCandidatos();
            for (int j = 0; j < candidatos.size(); j++) {
                Candidato candidato = candidatos.get(j);
                int votos = candidato.obterQuantidadeVotos();
                int percentual = resultado.calcularPercentualVotos(votos);

                construtorTexto.append(String.format(
                        "%s (%s): %d%% (%d votos)%n",
                        candidato.obterNome(),
                        candidato.obterNumero(),
                        percentual,
                        votos));
            }

            int brancos = resultado.obterVotosBrancos();
            int percentualBrancos = resultado.calcularPercentualVotos(brancos);
            construtorTexto.append(String.format(
                    "Votos Brancos: %d%% (%d votos)%n",
                    percentualBrancos,
                    brancos));

            int nulos = resultado.obterVotosNulos();
            int percentualNulos = resultado.calcularPercentualVotos(nulos);
            construtorTexto.append(String.format(
                    "Votos Nulos: %d%% (%d votos)%n%n",
                    percentualNulos,
                    nulos));
        }

        return construtorTexto.toString();
    }
}
