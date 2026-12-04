/*
 * Projeto: Urna Eletronica Simplificada com Firebase
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: FirestoreUrnaRepositorio.java
 */
package br.gov.justicaeleitoral.urna.persistencia;

import br.gov.justicaeleitoral.urna.modelo.Candidato;
import br.gov.justicaeleitoral.urna.modelo.CargoEleitoral;
import br.gov.justicaeleitoral.urna.modelo.Partido;
import br.gov.justicaeleitoral.urna.modelo.ResultadoCargo;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.FieldValue;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.SetOptions;
import com.google.cloud.firestore.WriteBatch;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

/**
 * Implementacao do repositorio da urna eletronica utilizando o Firebase Firestore.
 */
public class FirestoreUrnaRepositorio implements UrnaRepositorio {
    /* Colecoes e campos utilizados no banco de dados */
    private static final String COLECAO_PARTIDOS = "partidos";
    private static final String COLECAO_CANDIDATOS = "candidatos";
    private static final String COLECAO_APURACAO = "apuracao";
    private static final String CAMPO_VOTOS = "votos";
    private static final String CAMPO_VOTOS_BRANCOS = "votosBrancos";
    private static final String CAMPO_VOTOS_NULOS = "votosNulos";

    /* Banco de dados e cache local de consulta (o cadastro nao muda durante a votacao) */
    private final Firestore bancoDados;
    private final Map<String, Partido> mapaPartidos;
    private final Map<String, Candidato> mapaCandidatos;

    public FirestoreUrnaRepositorio(Firestore bancoDados) {
        this.bancoDados = bancoDados;
        this.mapaPartidos = new LinkedHashMap<>();
        this.mapaCandidatos = new LinkedHashMap<>();
    }

    // --- Funcionalidade: Carga inicial e reinicializacao (Zeresima) ---

    @Override
    public void carregarCandidatosIniciais(List<Candidato> candidatosIniciais) {
        mapaPartidos.clear();
        mapaCandidatos.clear();
        WriteBatch lote = bancoDados.batch();

        for (Candidato candidato : candidatosIniciais) {
            mapaCandidatos.put(candidato.gerarIdentificadorUnico(), candidato);

            Partido partido = candidato.obterPartido();
            if (partido != null && !mapaPartidos.containsKey(partido.obterNumeroLegenda())) {
                mapaPartidos.put(partido.obterNumeroLegenda(), partido);
                lote.set(referenciarPartido(partido.obterNumeroLegenda()), converterPartidoParaMapa(partido));
            }
            /* Com merge e increment(0), o campo de votos e criado com 0 ou preservado se ja existir */
            lote.set(referenciarCandidato(candidato.gerarIdentificadorUnico()),
                    converterCandidatoParaMapa(candidato), SetOptions.merge());
        }
        for (CargoEleitoral cargo : CargoEleitoral.values()) {
            lote.set(referenciarApuracao(cargo), Map.of(
                    CAMPO_VOTOS_BRANCOS, FieldValue.increment(0),
                    CAMPO_VOTOS_NULOS, FieldValue.increment(0)), SetOptions.merge());
        }
        aguardarResposta(lote.commit());
    }

    @Override
    public void zerarTodosOsVotos() {
        WriteBatch lote = bancoDados.batch();
        for (Candidato candidato : mapaCandidatos.values()) {
            lote.update(referenciarCandidato(candidato.gerarIdentificadorUnico()), CAMPO_VOTOS, 0);
        }
        for (CargoEleitoral cargo : CargoEleitoral.values()) {
            lote.set(referenciarApuracao(cargo), Map.of(CAMPO_VOTOS_BRANCOS, 0, CAMPO_VOTOS_NULOS, 0));
        }
        aguardarResposta(lote.commit());
    }

    // --- Funcionalidade: Consulta de partidos e candidatos (cache local) ---

    @Override
    public Optional<Partido> buscarPartidoPorNumero(String numeroLegenda) {
        if (numeroLegenda == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(mapaPartidos.get(numeroLegenda.trim()));
    }

    @Override
    public Optional<Candidato> buscarCandidatoPorCargoENumero(CargoEleitoral cargo, String numero) {
        return Optional.ofNullable(mapaCandidatos.get(cargo.name() + "_" + numero));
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
        /* Os dois votos do eleitor sao gravados juntos: ou grava os dois ou nenhum */
        WriteBatch lote = bancoDados.batch();
        adicionarVotoAoLote(lote, primeiroCargo, numeroPrimeiroCandidato, primeiroVotoBranco);
        adicionarVotoAoLote(lote, segundoCargo, numeroSegundoCandidato, segundoVotoBranco);
        aguardarResposta(lote.commit());
    }

    private void adicionarVotoAoLote(
            WriteBatch lote,
            CargoEleitoral cargo,
            String numeroCandidato,
            boolean votoBranco) {
        if (votoBranco) {
            lote.update(referenciarApuracao(cargo), CAMPO_VOTOS_BRANCOS, FieldValue.increment(1));
            return;
        }

        Optional<Candidato> candidatoEncontrado = buscarCandidatoPorCargoENumero(cargo, numeroCandidato);
        if (candidatoEncontrado.isPresent()) {
            lote.update(referenciarCandidato(candidatoEncontrado.get().gerarIdentificadorUnico()),
                    CAMPO_VOTOS, FieldValue.increment(1));
        } else {
            lote.update(referenciarApuracao(cargo), CAMPO_VOTOS_NULOS, FieldValue.increment(1));
        }
    }

    @Override
    public ResultadoCargo consultarResultadoPorCargo(CargoEleitoral cargo, boolean ordenarPorVotos) {
        List<Candidato> candidatos = new ArrayList<>();
        List<QueryDocumentSnapshot> documentos = aguardarResposta(
                bancoDados.collection(COLECAO_CANDIDATOS)
                        .whereEqualTo("cargo", cargo.name()).get()).getDocuments();
        for (QueryDocumentSnapshot documento : documentos) {
            candidatos.add(converterDocumentoParaCandidato(documento, cargo));
        }

        if (ordenarPorVotos) {
            candidatos.sort((primeiro, segundo) ->
                    Integer.compare(segundo.obterQuantidadeVotos(), primeiro.obterQuantidadeVotos()));
        } else {
            candidatos.sort(Comparator.comparing(Candidato::obterNumero));
        }

        DocumentSnapshot apuracao = aguardarResposta(referenciarApuracao(cargo).get());
        return new ResultadoCargo(
                cargo,
                candidatos,
                obterInteiro(apuracao, CAMPO_VOTOS_BRANCOS),
                obterInteiro(apuracao, CAMPO_VOTOS_NULOS));
    }

    // --- Funcionalidade: Referencias e conversao entre modelo e documentos do Firestore ---

    private DocumentReference referenciarPartido(String numeroLegenda) {
        return bancoDados.collection(COLECAO_PARTIDOS).document(numeroLegenda);
    }

    private DocumentReference referenciarCandidato(String identificador) {
        return bancoDados.collection(COLECAO_CANDIDATOS).document(identificador);
    }

    private DocumentReference referenciarApuracao(CargoEleitoral cargo) {
        return bancoDados.collection(COLECAO_APURACAO).document(cargo.name());
    }

    private Map<String, Object> converterPartidoParaMapa(Partido partido) {
        return Map.of(
                "numeroLegenda", partido.obterNumeroLegenda(),
                "sigla", partido.obterSigla(),
                "nomeCompleto", partido.obterNomeCompleto());
    }

    private Map<String, Object> converterCandidatoParaMapa(Candidato candidato) {
        return Map.of(
                "numero", candidato.obterNumero(),
                "nome", candidato.obterNome(),
                "cargo", candidato.obterCargo().name(),
                "numeroPartido", candidato.obterPartido().obterNumeroLegenda(),
                "corAvatar", candidato.obterCorAvatarHexadecimal(),
                CAMPO_VOTOS, FieldValue.increment(0));
    }

    private Candidato converterDocumentoParaCandidato(DocumentSnapshot documento, CargoEleitoral cargo) {
        return new Candidato(
                documento.getString("numero"),
                documento.getString("nome"),
                cargo,
                mapaPartidos.get(documento.getString("numeroPartido")),
                documento.getString("corAvatar"),
                obterInteiro(documento, CAMPO_VOTOS));
    }

    private int obterInteiro(DocumentSnapshot documento, String campo) {
        Long valor = documento.getLong(campo);
        return valor == null ? 0 : valor.intValue();
    }

    private <T> T aguardarResposta(ApiFuture<T> futuro) {
        try {
            return futuro.get();
        } catch (InterruptedException excecao) {
            Thread.currentThread().interrupt();
            throw new FalhaPersistenciaException("Operacao com o banco de dados interrompida.", excecao);
        } catch (ExecutionException excecao) {
            throw new FalhaPersistenciaException("Falha ao acessar o Firebase.", excecao);
        }
    }
}
