/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: CargoEleitoral.java
 */
package br.gov.justicaeleitoral.urna.modelo;

/**
 * Enumeracao que representa os cargos eletivos disponiveis na votacao.
 */
public enum CargoEleitoral {
    VEREADOR("Vereador", 5),
    PREFEITO("Prefeito", 2);

    /* Atributos constantes de cada cargo eleitoral */
    private final String descricao;
    private final int quantidadeDigitos;

    CargoEleitoral(String descricao, int quantidadeDigitos) {
        this.descricao = descricao;
        this.quantidadeDigitos = quantidadeDigitos;
    }

    // --- Funcionalidade: Consulta de propriedades do cargo ---

    public String obterDescricao() {
        return descricao;
    }

    public int obterQuantidadeDigitos() {
        return quantidadeDigitos;
    }
}
