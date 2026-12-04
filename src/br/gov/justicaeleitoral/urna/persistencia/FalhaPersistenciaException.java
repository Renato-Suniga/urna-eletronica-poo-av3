/*
 * Projeto: Urna Eletronica Simplificada com Firebase
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: FalhaPersistenciaException.java
 */
package br.gov.justicaeleitoral.urna.persistencia;

/**
 * Indica falha ao ler ou gravar dados no banco de dados.
 */
public class FalhaPersistenciaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public FalhaPersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
