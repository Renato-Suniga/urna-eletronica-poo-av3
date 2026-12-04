/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: UrnaControle.java
 */
package br.gov.justicaeleitoral.urna.controle;

import br.gov.justicaeleitoral.urna.modelo.Candidato;
import br.gov.justicaeleitoral.urna.modelo.CargoEleitoral;
import br.gov.justicaeleitoral.urna.modelo.EstadoUrna;
import br.gov.justicaeleitoral.urna.modelo.Partido;
import br.gov.justicaeleitoral.urna.modelo.ResultadoCargo;
import br.gov.justicaeleitoral.urna.negocio.ServicoEleitoral;
import br.gov.justicaeleitoral.urna.persistencia.FalhaPersistenciaException;
import br.gov.justicaeleitoral.urna.visao.RelatorioEleicaoJanela;
import br.gov.justicaeleitoral.urna.visao.SintetizadorSomUrna;
import br.gov.justicaeleitoral.urna.visao.UrnaJanelaPrincipal;
import java.util.List;
import java.util.Optional;
import javax.swing.Timer;

/**
 * Controlador MVC responsavel por mediar as acoes da interface Swing e a camada de negocio.
 */
public class UrnaControle {
    /* Constantes de controle de fluxo e temporizacao */
    private static final int TAMANHO_SENHA_MESARIO = 5;
    private static final int TEMPO_EXIBICAO_FIM_MILISSEGUNDOS = 2400;

    /* Atributos de estado e referencias para visao e negocio */
    private final ServicoEleitoral servicoEleitoral;
    private final UrnaJanelaPrincipal janelaPrincipal;
    private EstadoUrna estadoAtual;
    private StringBuilder digitosAtuais;
    private boolean votoBrancoSelecionado;
    private String numeroVereadorRegistrado;
    private boolean vereadorVotadoEmBranco;

    public UrnaControle(ServicoEleitoral servicoEleitoral, UrnaJanelaPrincipal janelaPrincipal) {
        this.servicoEleitoral = servicoEleitoral;
        this.janelaPrincipal = janelaPrincipal;
        this.estadoAtual = EstadoUrna.AGUARDANDO_INICIO;
        this.digitosAtuais = new StringBuilder();
        this.votoBrancoSelecionado = false;
    }

    // --- Funcionalidade: Inicializacao da interface e carga da cola eleitoral ---

    public void iniciarInterfaceUrna() {
        janelaPrincipal.vincularControle(this);
        janelaPrincipal.carregarListaCandidatosNaTela(
                servicoEleitoral.listarCandidatosPorCargo(CargoEleitoral.VEREADOR),
                servicoEleitoral.listarCandidatosPorCargo(CargoEleitoral.PREFEITO));
        atualizarVisorConformeEstado();
        janelaPrincipal.setVisible(true);
    }

    // --- Funcionalidade: Manipulacao do teclado da urna (Digitos, Branco, Corrige) ---

    public void registrarDigitoNumerico(String digito) {
        if (estadoAtual == EstadoUrna.FINALIZANDO_ELEITOR || estadoAtual == EstadoUrna.ENCERRADA) {
            return;
        }
        if (votoBrancoSelecionado) {
            return;
        }

        int limiteDigitos = obterLimiteDigitosEstadoAtual();
        if (digitosAtuais.length() < limiteDigitos) {
            SintetizadorSomUrna.reproduzirToqueTecla();
            digitosAtuais.append(digito);
            atualizarVisorConformeEstado();
        }
    }

    public void selecionarVotoBranco() {
        if (estadoAtual != EstadoUrna.VOTANDO_VEREADOR && estadoAtual != EstadoUrna.VOTANDO_PREFEITO) {
            return;
        }
        SintetizadorSomUrna.reproduzirToqueTecla();
        digitosAtuais.setLength(0);
        votoBrancoSelecionado = true;
        atualizarVisorConformeEstado();
    }

    public void corrigirEntradaAtual() {
        if (estadoAtual == EstadoUrna.FINALIZANDO_ELEITOR || estadoAtual == EstadoUrna.ENCERRADA) {
            return;
        }
        SintetizadorSomUrna.reproduzirToqueTecla();
        digitosAtuais.setLength(0);
        votoBrancoSelecionado = false;
        atualizarVisorConformeEstado();
    }

    // --- Funcionalidade: Confirmacao de senha e registro de votos ---

    public void confirmarOperacaoAtual() {
        if (estadoAtual == EstadoUrna.FINALIZANDO_ELEITOR || estadoAtual == EstadoUrna.ENCERRADA) {
            return;
        }

        if (estadoAtual == EstadoUrna.AGUARDANDO_INICIO) {
            processarInicioVotacao();
            return;
        }

        if (estadoAtual == EstadoUrna.VOTANDO_VEREADOR) {
            processarConfirmacaoVereador();
            return;
        }

        if (estadoAtual == EstadoUrna.VOTANDO_PREFEITO) {
            processarConfirmacaoPrefeito();
        }
    }

    private void processarInicioVotacao() {
        String senhaDigitada = digitosAtuais.toString();
        if (!servicoEleitoral.validarSenhaMesario(senhaDigitada)) {
            janelaPrincipal.exibirMensagemAlerta("SENHA INVÁLIDA! Digite 99999 e aperte CONFIRMA.");
            digitosAtuais.setLength(0);
            return;
        }

        SintetizadorSomUrna.reproduzirSomConfirmacaoCurto();
        List<ResultadoCargo> relatorioZeresima;
        try {
            relatorioZeresima = servicoEleitoral.iniciarVotacaoComZeresima();
        } catch (FalhaPersistenciaException excecao) {
            exibirAlertaFalhaBancoDados();
            return;
        }
        digitosAtuais.setLength(0);
        votoBrancoSelecionado = false;
        estadoAtual = EstadoUrna.VOTANDO_VEREADOR;
        janelaPrincipal.selecionarAbaCargoNaCola(CargoEleitoral.VEREADOR);
        atualizarVisorConformeEstado();

        RelatorioEleicaoJanela janelaZeresima = new RelatorioEleicaoJanela(
                janelaPrincipal,
                "RELATÓRIO INICIAL (ZERÉSIMA) - INÍCIO DA VOTAÇÃO",
                relatorioZeresima);
        janelaZeresima.setVisible(true);
    }

    private void processarConfirmacaoVereador() {
        String entrada = digitosAtuais.toString();

        /* Verifica se o mesario digitou a senha 99999 para encerrar a eleicao */
        if (!votoBrancoSelecionado && servicoEleitoral.validarSenhaMesario(entrada)) {
            processarEncerramentoVotacao();
            return;
        }

        if (!votoBrancoSelecionado && entrada.length() < CargoEleitoral.VEREADOR.obterQuantidadeDigitos()) {
            janelaPrincipal.exibirMensagemAlerta("Digite os 5 números ou selecione BRANCO.");
            return;
        }

        SintetizadorSomUrna.reproduzirSomConfirmacaoFim();
        numeroVereadorRegistrado = entrada;
        vereadorVotadoEmBranco = votoBrancoSelecionado;

        digitosAtuais.setLength(0);
        votoBrancoSelecionado = false;
        estadoAtual = EstadoUrna.VOTANDO_PREFEITO;
        janelaPrincipal.selecionarAbaCargoNaCola(CargoEleitoral.PREFEITO);
        atualizarVisorConformeEstado();
    }

    private void processarConfirmacaoPrefeito() {
        String entradaPrefeito = digitosAtuais.toString();

        if (!votoBrancoSelecionado && entradaPrefeito.length() < CargoEleitoral.PREFEITO.obterQuantidadeDigitos()) {
            janelaPrincipal.exibirMensagemAlerta("Digite os 2 números ou selecione BRANCO.");
            return;
        }

        try {
            servicoEleitoral.confirmarVotosCompletosEleitor(
                    numeroVereadorRegistrado,
                    vereadorVotadoEmBranco,
                    entradaPrefeito,
                    votoBrancoSelecionado);
        } catch (FalhaPersistenciaException excecao) {
            /* Voto nao foi gravado: o eleitor pode apertar CONFIRMA novamente */
            exibirAlertaFalhaBancoDados();
            return;
        }
        SintetizadorSomUrna.reproduzirSomConfirmacaoFim();

        estadoAtual = EstadoUrna.FINALIZANDO_ELEITOR;
        janelaPrincipal.exibirTelaFimVotacao();

        Timer temporizadorProximoEleitor = new Timer(TEMPO_EXIBICAO_FIM_MILISSEGUNDOS, evento -> {
            digitosAtuais.setLength(0);
            votoBrancoSelecionado = false;
            numeroVereadorRegistrado = null;
            vereadorVotadoEmBranco = false;
            estadoAtual = EstadoUrna.VOTANDO_VEREADOR;
            janelaPrincipal.selecionarAbaCargoNaCola(CargoEleitoral.VEREADOR);
            atualizarVisorConformeEstado();
        });
        temporizadorProximoEleitor.setRepeats(false);
        temporizadorProximoEleitor.start();
    }

    private void processarEncerramentoVotacao() {
        List<ResultadoCargo> relatorioFinal;
        try {
            relatorioFinal = servicoEleitoral.finalizarVotacaoEGerarApuracao();
        } catch (FalhaPersistenciaException excecao) {
            exibirAlertaFalhaBancoDados();
            return;
        }
        SintetizadorSomUrna.reproduzirSomConfirmacaoFim();
        estadoAtual = EstadoUrna.ENCERRADA;
        janelaPrincipal.exibirTelaUrnaEncerrada();

        RelatorioEleicaoJanela janelaRelatorioFinal = new RelatorioEleicaoJanela(
                janelaPrincipal,
                "RELATÓRIO FINAL DA ELEIÇÃO - RESULTADO POR CARGO",
                relatorioFinal);
        janelaRelatorioFinal.setVisible(true);
    }

    private void exibirAlertaFalhaBancoDados() {
        janelaPrincipal.exibirMensagemAlerta(
                "FALHA AO ACESSAR O BANCO DE DADOS! Verifique a internet e aperte CONFIRMA novamente.");
    }

    // --- Funcionalidade: Atualizacao visual do visor conforme estado ---

    private int obterLimiteDigitosEstadoAtual() {
        if (estadoAtual == EstadoUrna.AGUARDANDO_INICIO) {
            return TAMANHO_SENHA_MESARIO;
        }
        if (estadoAtual == EstadoUrna.VOTANDO_VEREADOR) {
            return CargoEleitoral.VEREADOR.obterQuantidadeDigitos();
        }
        if (estadoAtual == EstadoUrna.VOTANDO_PREFEITO) {
            return CargoEleitoral.PREFEITO.obterQuantidadeDigitos();
        }
        return 0;
    }

    private void atualizarVisorConformeEstado() {
        String textoDigitado = digitosAtuais.toString();

        if (estadoAtual == EstadoUrna.AGUARDANDO_INICIO) {
            janelaPrincipal.exibirTelaAguardandoSenha(textoDigitado, TAMANHO_SENHA_MESARIO);
            return;
        }

        CargoEleitoral cargoAtual = (estadoAtual == EstadoUrna.VOTANDO_VEREADOR)
                ? CargoEleitoral.VEREADOR
                : CargoEleitoral.PREFEITO;

        if (votoBrancoSelecionado) {
            janelaPrincipal.exibirTelaVotoBranco(cargoAtual);
            return;
        }

        int quantidadeEsperada = cargoAtual.obterQuantidadeDigitos();
        if (textoDigitado.length() < quantidadeEsperada) {
            Partido partidoIdentificado = null;
            if (textoDigitado.length() >= 2) {
                String legendaPartido = textoDigitado.substring(0, 2);
                partidoIdentificado = servicoEleitoral.buscarPartidoPorNumero(legendaPartido).orElse(null);
            }
            janelaPrincipal.exibirTelaDigitacaoEmAndamento(
                    cargoAtual,
                    textoDigitado,
                    quantidadeEsperada,
                    partidoIdentificado);
            return;
        }

        if (cargoAtual == CargoEleitoral.VEREADOR && servicoEleitoral.validarSenhaMesario(textoDigitado)) {
            janelaPrincipal.exibirTelaSenhaEncerramentoDigitada(textoDigitado);
            return;
        }

        Optional<Candidato> candidatoEncontrado = servicoEleitoral.buscarCandidato(cargoAtual, textoDigitado);
        if (candidatoEncontrado.isPresent()) {
            janelaPrincipal.exibirTelaCandidatoValido(cargoAtual, textoDigitado, candidatoEncontrado.get());
        } else {
            janelaPrincipal.exibirTelaNumeroErradoNulo(cargoAtual, textoDigitado);
        }
    }
}
