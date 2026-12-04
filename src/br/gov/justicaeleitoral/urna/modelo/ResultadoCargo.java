/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: ResultadoCargo.java
 */
package br.gov.justicaeleitoral.urna.modelo;

import java.util.Collections;
import java.util.List;

/**
 * Classe de modelo que consolida a apuracao de votos de um cargo eleitoral.
 */
public class ResultadoCargo {
    /* Dados consolidados da apuracao do cargo */
    private final CargoEleitoral cargo;
    private final List<Candidato> candidatos;
    private final int votosBrancos;
    private final int votosNulos;

    public ResultadoCargo(
            CargoEleitoral cargo,
            List<Candidato> candidatos,
            int votosBrancos,
            int votosNulos) {
        this.cargo = cargo;
        this.candidatos = Collections.unmodifiableList(candidatos);
        this.votosBrancos = votosBrancos;
        this.votosNulos = votosNulos;
    }

    // --- Funcionalidade: Calculos e consulta de resultados ---

    public CargoEleitoral obterCargo() {
        return cargo;
    }

    public List<Candidato> obterCandidatos() {
        return candidatos;
    }

    public int obterVotosBrancos() {
        return votosBrancos;
    }

    public int obterVotosNulos() {
        return votosNulos;
    }

    public int calcularTotalGeralVotos() {
        int totalCandidatos = 0;
        for (int i = 0; i < candidatos.size(); i++) {
            totalCandidatos += candidatos.get(i).obterQuantidadeVotos();
        }
        return totalCandidatos + votosBrancos + votosNulos;
    }

    public int calcularPercentualVotos(int quantidadeVotos) {
        int totalGeral = calcularTotalGeralVotos();
        if (totalGeral == 0) {
            return 0;
        }
        return (int) Math.round((quantidadeVotos * 100.0) / totalGeral);
    }
}
