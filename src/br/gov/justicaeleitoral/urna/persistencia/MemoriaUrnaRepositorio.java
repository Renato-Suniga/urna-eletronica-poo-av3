/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: MemoriaUrnaRepositorio.java
 */
package br.gov.justicaeleitoral.urna.persistencia;

import br.gov.justicaeleitoral.urna.modelo.Candidato;
import br.gov.justicaeleitoral.urna.modelo.CargoEleitoral;
import br.gov.justicaeleitoral.urna.modelo.Partido;
import br.gov.justicaeleitoral.urna.modelo.ResultadoCargo;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementacao em memoria do repositorio de partidos, candidatos e votos da urna eletronica.
 */
public class MemoriaUrnaRepositorio implements UrnaRepositorio {
    /* Estruturas de armazenamento em memoria principal */
    private final Map<String, Partido> mapaPartidos;
    private final Map<String, Candidato> mapaCandidatos;
    private final Map<CargoEleitoral, Integer> mapaVotosBrancos;
    private final Map<CargoEleitoral, Integer> mapaVotosNulos;

    public MemoriaUrnaRepositorio() {
        this.mapaPartidos = new LinkedHashMap<>();
        this.mapaCandidatos = new LinkedHashMap<>();
        this.mapaVotosBrancos = new EnumMap<>(CargoEleitoral.class);
        this.mapaVotosNulos = new EnumMap<>(CargoEleitoral.class);
    }

    // --- Funcionalidade: Carga inicial e reinicializacao (Zeresima) ---

    @Override
    public void carregarCandidatosIniciais(List<Candidato> candidatosIniciais) {
        mapaPartidos.clear();
        mapaCandidatos.clear();

        for (int i = 0; i < candidatosIniciais.size(); i++) {
            Candidato candidato = candidatosIniciais.get(i);
            candidato.zerarVotos();
            mapaCandidatos.put(candidato.gerarIdentificadorUnico(), candidato);

            Partido partido = candidato.obterPartido();
            if (partido != null) {
                mapaPartidos.putIfAbsent(partido.obterNumeroLegenda(), partido);
            }
        }
        zerarContadoresBrancosENulos();
    }

    @Override
    public void zerarTodosOsVotos() {
        for (Candidato candidato : mapaCandidatos.values()) {
            candidato.zerarVotos();
        }
        zerarContadoresBrancosENulos();
    }

    private void zerarContadoresBrancosENulos() {
        CargoEleitoral[] cargos = CargoEleitoral.values();
        for (int i = 0; i < cargos.length; i++) {
            mapaVotosBrancos.put(cargos[i], 0);
            mapaVotosNulos.put(cargos[i], 0);
        }
    }

    // --- Funcionalidade: Consulta de partidos e candidatos ---

    @Override
    public Optional<Partido> buscarPartidoPorNumero(String numeroLegenda) {
        if (numeroLegenda == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(mapaPartidos.get(numeroLegenda.trim()));
    }

    @Override
    public Optional<Candidato> buscarCandidatoPorCargoENumero(CargoEleitoral cargo, String numero) {
        String chave = cargo.name() + "_" + numero;
        return Optional.ofNullable(mapaCandidatos.get(chave));
    }

    @Override
    public List<Candidato> listarCandidatosPorCargo(CargoEleitoral cargo) {
        List<Candidato> resultado = new ArrayList<>();
        for (Candidato candidato : mapaCandidatos.values()) {
            if (candidato.obterCargo() == cargo) {
                resultado.add(candidato);
            }
        }
        resultado.sort(Comparator.comparing(Candidato::obterNumero));
        return resultado;
    }

    // --- Funcionalidade: Registro e apuracao de votos ---

    @Override
    public void registrarVotoEleitor(
            CargoEleitoral primeiroCargo,
            String numeroPrimeiroCandidato,
            boolean primeiroVotoBranco,
            CargoEleitoral segundoCargo,
            String numeroSegundoCandidato,
            boolean segundoVotoBranco) {
        computarVotoIndividual(primeiroCargo, numeroPrimeiroCandidato, primeiroVotoBranco);
        computarVotoIndividual(segundoCargo, numeroSegundoCandidato, segundoVotoBranco);
    }

    private void computarVotoIndividual(
            CargoEleitoral cargo,
            String numeroCandidato,
            boolean votoBranco) {
        if (votoBranco) {
            int atual = mapaVotosBrancos.getOrDefault(cargo, 0);
            mapaVotosBrancos.put(cargo, atual + 1);
            return;
        }

        Optional<Candidato> candidatoEncontrado = buscarCandidatoPorCargoENumero(cargo, numeroCandidato);
        if (candidatoEncontrado.isPresent()) {
            candidatoEncontrado.get().adicionarUmVoto();
        } else {
            int atualNulos = mapaVotosNulos.getOrDefault(cargo, 0);
            mapaVotosNulos.put(cargo, atualNulos + 1);
        }
    }

    @Override
    public ResultadoCargo consultarResultadoPorCargo(CargoEleitoral cargo, boolean ordenarPorVotos) {
        List<Candidato> candidatos = listarCandidatosPorCargo(cargo);
        if (ordenarPorVotos) {
            candidatos.sort((primeiro, segundo) ->
                    Integer.compare(segundo.obterQuantidadeVotos(), primeiro.obterQuantidadeVotos()));
        }
        int brancos = mapaVotosBrancos.getOrDefault(cargo, 0);
        int nulos = mapaVotosNulos.getOrDefault(cargo, 0);
        return new ResultadoCargo(cargo, candidatos, brancos, nulos);
    }
}
