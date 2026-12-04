/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: UrnaRepositorio.java
 */
package br.gov.justicaeleitoral.urna.persistencia;

import br.gov.justicaeleitoral.urna.modelo.Candidato;
import br.gov.justicaeleitoral.urna.modelo.CargoEleitoral;
import br.gov.justicaeleitoral.urna.modelo.Partido;
import br.gov.justicaeleitoral.urna.modelo.ResultadoCargo;
import java.util.List;
import java.util.Optional;

/**
 * Interface que define o contrato de armazenamento e consulta dos dados eleitorais.
 */
public interface UrnaRepositorio {

    void carregarCandidatosIniciais(List<Candidato> candidatosIniciais);

    void zerarTodosOsVotos();

    Optional<Partido> buscarPartidoPorNumero(String numeroLegenda);

    Optional<Candidato> buscarCandidatoPorCargoENumero(CargoEleitoral cargo, String numero);

    List<Candidato> listarCandidatosPorCargo(CargoEleitoral cargo);

    void registrarVotoEleitor(
            CargoEleitoral primeiroCargo,
            String numeroPrimeiroCandidato,
            boolean primeiroVotoBranco,
            CargoEleitoral segundoCargo,
            String numeroSegundoCandidato,
            boolean segundoVotoBranco);

    ResultadoCargo consultarResultadoPorCargo(CargoEleitoral cargo, boolean ordenarPorVotos);
}
