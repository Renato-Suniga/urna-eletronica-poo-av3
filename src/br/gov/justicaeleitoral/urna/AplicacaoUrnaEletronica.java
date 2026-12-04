/*
 * Projeto: Urna Eletronica Simplificada com Firebase
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: AplicacaoUrnaEletronica.java
 */
package br.gov.justicaeleitoral.urna;

import br.gov.justicaeleitoral.urna.controle.UrnaControle;
import br.gov.justicaeleitoral.urna.negocio.ServicoEleitoral;
import br.gov.justicaeleitoral.urna.negocio.ServicoEleitoralImplementacao;
import br.gov.justicaeleitoral.urna.persistencia.ConexaoFirebase;
import br.gov.justicaeleitoral.urna.persistencia.FalhaPersistenciaException;
import br.gov.justicaeleitoral.urna.persistencia.FirestoreUrnaRepositorio;
import br.gov.justicaeleitoral.urna.persistencia.UrnaRepositorio;
import br.gov.justicaeleitoral.urna.visao.UrnaJanelaPrincipal;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Classe principal responsavel por inicializar as dependencias e iniciar a Urna Eletronica.
 */
public class AplicacaoUrnaEletronica {

    // --- Funcionalidade: Ponto de entrada da aplicacao ---

    public static void main(String[] argumentos) {
        aplicarVisualModernoInterface();

        SwingUtilities.invokeLater(() -> {
            ServicoEleitoral servicoEleitoral;
            try {
                UrnaRepositorio urnaRepositorio = new FirestoreUrnaRepositorio(ConexaoFirebase.obterBancoDados());
                servicoEleitoral = new ServicoEleitoralImplementacao(urnaRepositorio);
                servicoEleitoral.prepararSistemaEleitoral();
            } catch (IOException | FalhaPersistenciaException excecao) {
                JOptionPane.showMessageDialog(
                        null,
                        "Nao foi possivel conectar ao Firebase.\n"
                                + "Verifique a internet e o arquivo firebase-chave.json.",
                        "Erro de conexao",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
                return;
            }

            UrnaJanelaPrincipal janelaPrincipal = new UrnaJanelaPrincipal();
            UrnaControle urnaControle = new UrnaControle(servicoEleitoral, janelaPrincipal);
            urnaControle.iniciarInterfaceUrna();
        });
    }

    private static void aplicarVisualModernoInterface() {
        try {
            UIManager.LookAndFeelInfo[] temas = UIManager.getInstalledLookAndFeels();
            for (int i = 0; i < temas.length; i++) {
                if ("Nimbus".equals(temas[i].getName())) {
                    UIManager.setLookAndFeel(temas[i].getClassName());
                    break;
                }
            }
        } catch (Exception excecao) {
            /* Mantem o tema padrao caso Nimbus nao esteja disponivel */
        }
    }
}
