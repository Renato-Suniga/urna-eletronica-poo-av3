/*
 * Projeto: Urna Eletronica Simplificada com Firebase
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: ConexaoFirebase.java
 */
package br.gov.justicaeleitoral.urna.persistencia;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * Responsavel por abrir e fornecer a conexao unica com o Firestore.
 */
public class ConexaoFirebase {
    /* Arquivo de chave da conta de servico, baixado do console do Firebase */
    private static final String CAMINHO_CHAVE_SERVICO = "firebase-chave.json";

    private static Firestore bancoDados;

    private ConexaoFirebase() {
    }

    // --- Funcionalidade: Abertura e consulta da conexao ---

    public static synchronized Firestore obterBancoDados() throws IOException {
        if (bancoDados == null) {
            try (FileInputStream chaveServico = new FileInputStream(CAMINHO_CHAVE_SERVICO)) {
                FirebaseOptions opcoes = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(chaveServico))
                        .build();
                FirebaseApp.initializeApp(opcoes);
            }
            bancoDados = FirestoreClient.getFirestore();
        }
        return bancoDados;
    }
}
