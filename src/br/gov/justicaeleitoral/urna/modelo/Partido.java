/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: Partido.java
 */
package br.gov.justicaeleitoral.urna.modelo;

/**
 * Classe de modelo que representa um partido politico.
 */
public class Partido {
    /* Dados de identificacao do partido */
    private final String numeroLegenda;
    private final String sigla;
    private final String nomeCompleto;

    public Partido(String numeroLegenda, String sigla, String nomeCompleto) {
        this.numeroLegenda = numeroLegenda;
        this.sigla = sigla;
        this.nomeCompleto = nomeCompleto;
    }

    // --- Funcionalidade: Acesso aos dados do partido ---

    public String obterNumeroLegenda() {
        return numeroLegenda;
    }

    public String obterSigla() {
        return sigla;
    }

    public String obterNomeCompleto() {
        return nomeCompleto;
    }
}
