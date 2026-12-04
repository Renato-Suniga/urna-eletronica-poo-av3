/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: ServicoEleitoral.java
 */
package br.gov.justicaeleitoral.urna.negocio;

import br.gov.justicaeleitoral.urna.modelo.Candidato;
import br.gov.justicaeleitoral.urna.modelo.CargoEleitoral;
import br.gov.justicaeleitoral.urna.modelo.Partido;
import br.gov.justicaeleitoral.urna.modelo.ResultadoCargo;
import java.util.List;
import java.util.Optional;

/**
 * Interface uniforme da camada de negocio para operacoes da eleicao.
 */
public interface ServicoEleitoral {

    boolean validarSenhaMesario(String senhaDigitada);

    void prepararSistemaEleitoral();

    List<Candidato> listarCandidatosPorCargo(CargoEleitoral cargo);

    List<ResultadoCargo> iniciarVotacaoComZeresima();

    Optional<Partido> buscarPartidoPorNumero(String numeroLegenda);

    Optional<Candidato> buscarCandidato(CargoEleitoral cargo, String numeroDigitado);

    void confirmarVotosCompletosEleitor(
            String numeroVereadorDigitado,
            boolean vereadorBranco,
            String numeroPrefeitoDigitado,
            boolean prefeitoBranco);

    List<ResultadoCargo> finalizarVotacaoEGerarApuracao();
}
