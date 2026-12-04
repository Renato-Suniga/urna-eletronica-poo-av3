/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: ServicoEleitoralImplementacao.java
 */
package br.gov.justicaeleitoral.urna.negocio;

import br.gov.justicaeleitoral.urna.modelo.Candidato;
import br.gov.justicaeleitoral.urna.modelo.CargoEleitoral;
import br.gov.justicaeleitoral.urna.modelo.Partido;
import br.gov.justicaeleitoral.urna.modelo.ResultadoCargo;
import br.gov.justicaeleitoral.urna.persistencia.UrnaRepositorio;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacao das regras de negocio da urna eletronica (4 Prefeitos e 8 Vereadores).
 */
public class ServicoEleitoralImplementacao implements ServicoEleitoral {
    /* Senha oficial exigida para iniciar e encerrar a votacao */
    private static final String SENHA_OFICIAL_MESARIO = "99999";

    /* Dependencia da camada de persistencia em memoria */
    private final UrnaRepositorio urnaRepositorio;

    public ServicoEleitoralImplementacao(UrnaRepositorio urnaRepositorio) {
        this.urnaRepositorio = urnaRepositorio;
    }

    // --- Funcionalidade: Seguranca e inicializacao da eleicao ---

    @Override
    public boolean validarSenhaMesario(String senhaDigitada) {
        return SENHA_OFICIAL_MESARIO.equals(senhaDigitada);
    }

    @Override
    public void prepararSistemaEleitoral() {
        urnaRepositorio.carregarCandidatosIniciais(criarListaCandidatosOficiais());
    }

    @Override
    public List<Candidato> listarCandidatosPorCargo(CargoEleitoral cargo) {
        return urnaRepositorio.listarCandidatosPorCargo(cargo);
    }

    @Override
    public List<ResultadoCargo> iniciarVotacaoComZeresima() {
        urnaRepositorio.zerarTodosOsVotos();
        return consultarRelatorioTodosCargos(false);
    }

    // --- Funcionalidade: Consulta de partidos, candidatos e registro de votos ---

    @Override
    public Optional<Partido> buscarPartidoPorNumero(String numeroLegenda) {
        return urnaRepositorio.buscarPartidoPorNumero(numeroLegenda);
    }

    @Override
    public Optional<Candidato> buscarCandidato(CargoEleitoral cargo, String numeroDigitado) {
        return urnaRepositorio.buscarCandidatoPorCargoENumero(cargo, numeroDigitado);
    }

    @Override
    public void confirmarVotosCompletosEleitor(
            String numeroVereadorDigitado,
            boolean vereadorBranco,
            String numeroPrefeitoDigitado,
            boolean prefeitoBranco) {
        urnaRepositorio.registrarVotoEleitor(
                CargoEleitoral.VEREADOR,
                numeroVereadorDigitado,
                vereadorBranco,
                CargoEleitoral.PREFEITO,
                numeroPrefeitoDigitado,
                prefeitoBranco);
    }

    @Override
    public List<ResultadoCargo> finalizarVotacaoEGerarApuracao() {
        return consultarRelatorioTodosCargos(true);
    }

    // --- Funcionalidade: Montagem do relatorio e cadastro oficial dos candidatos ---

    private List<ResultadoCargo> consultarRelatorioTodosCargos(boolean ordenarPorVotos) {
        List<ResultadoCargo> resultados = new ArrayList<>();
        resultados.add(urnaRepositorio.consultarResultadoPorCargo(CargoEleitoral.VEREADOR, ordenarPorVotos));
        resultados.add(urnaRepositorio.consultarResultadoPorCargo(CargoEleitoral.PREFEITO, ordenarPorVotos));
        return resultados;
    }

    private List<Candidato> criarListaCandidatosOficiais() {
        List<Candidato> lista = new ArrayList<>();

        /* 4 Partidos Politicos (legenda de 2 digitos) */
        Partido partidoPBT = new Partido("11", "PBT", "Partido Basquetudo");
        Partido partidoLV = new Partido("26", "LV", "Libertadores do Verdão");
        Partido partidoPRC = new Partido("29", "PRC", "Partido dos Rápidos e Calmos");
        Partido partidoPE = new Partido("35", "PE", "Partido dos Estudiosos");

        /* ================================================================
         * 4 CANDIDATOS A PREFEITO (2 digitos)
         * Fotos na pasta 'fotos-candidatos/':
         *   11.jpeg, 26.jpeg, 29.jpeg, 35.jpeg
         * ================================================================ */
        lista.add(new Candidato("11", "Bruno Abraão", CargoEleitoral.PREFEITO, partidoPBT, "#E65100", 0));
        lista.add(new Candidato("26", "Renato Suniga", CargoEleitoral.PREFEITO, partidoLV, "#1B5E20", 0));
        lista.add(new Candidato("29", "José Ricardo", CargoEleitoral.PREFEITO, partidoPRC, "#0D47A1", 0));
        lista.add(new Candidato("35", "Gabriel Victor", CargoEleitoral.PREFEITO, partidoPE, "#283593", 0));

        /* ================================================================
         * 8 CANDIDATOS A VEREADOR (5 digitos - 2 por partido)
         * ================================================================ */
        lista.add(new Candidato("11001", "Lebron James", CargoEleitoral.VEREADOR, partidoPBT, "#EF6C00", 0));
        lista.add(new Candidato("11002", "Michael Jordan", CargoEleitoral.VEREADOR, partidoPBT, "#F57C00", 0));

        lista.add(new Candidato("26126", "Carlos Miguel", CargoEleitoral.VEREADOR, partidoLV, "#2E7D32", 0));
        lista.add(new Candidato("26191", "Ramón Sosa", CargoEleitoral.VEREADOR, partidoLV, "#388E3C", 0));

        lista.add(new Candidato("29347", "Gabriel Bortoleto", CargoEleitoral.VEREADOR, partidoPRC, "#1565C0", 0));
        lista.add(new Candidato("29387", "Ayrton Senna", CargoEleitoral.VEREADOR, partidoPRC, "#1E88E5", 0));

        lista.add(new Candidato("35001", "Nikolas Tesla", CargoEleitoral.VEREADOR, partidoPE, "#303F9F", 0));
        lista.add(new Candidato("35003", "Albert Einstein", CargoEleitoral.VEREADOR, partidoPE, "#3F51B5", 0));

        return lista;
    }
}
