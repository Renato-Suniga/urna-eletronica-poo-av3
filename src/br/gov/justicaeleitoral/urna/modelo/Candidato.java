/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: Candidato.java
 */
package br.gov.justicaeleitoral.urna.modelo;

/**
 * Classe de modelo que representa um candidato registrado na eleicao.
 */
public class Candidato {
    /* Atributos de identificacao, filiacao e contabilizacao do candidato */
    private final String numero;
    private final String nome;
    private final CargoEleitoral cargo;
    private final Partido partido;
    private final String corAvatarHexadecimal;
    private int quantidadeVotos;

    public Candidato(
            String numero,
            String nome,
            CargoEleitoral cargo,
            Partido partido,
            String corAvatarHexadecimal,
            int quantidadeVotos) {
        this.numero = numero;
        this.nome = nome;
        this.cargo = cargo;
        this.partido = partido;
        this.corAvatarHexadecimal = corAvatarHexadecimal;
        this.quantidadeVotos = quantidadeVotos;
    }

    // --- Funcionalidade: Acesso e atualizacao de dados do candidato ---

    public String obterNumero() {
        return numero;
    }

    public String obterNome() {
        return nome;
    }

    public CargoEleitoral obterCargo() {
        return cargo;
    }

    public Partido obterPartido() {
        return partido;
    }

    public String obterCorAvatarHexadecimal() {
        return corAvatarHexadecimal;
    }

    public int obterQuantidadeVotos() {
        return quantidadeVotos;
    }

    public void adicionarUmVoto() {
        this.quantidadeVotos++;
    }

    public void zerarVotos() {
        this.quantidadeVotos = 0;
    }

    public String gerarIdentificadorUnico() {
        return cargo.name() + "_" + numero;
    }
}
