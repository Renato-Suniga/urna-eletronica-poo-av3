/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: EstadoUrna.java
 */
package br.gov.justicaeleitoral.urna.modelo;

/**
 * Enumeracao que controla os estados operacionais da urna eletronica.
 */
public enum EstadoUrna {
    AGUARDANDO_INICIO,
    VOTANDO_VEREADOR,
    VOTANDO_PREFEITO,
    FINALIZANDO_ELEITOR,
    ENCERRADA
}
