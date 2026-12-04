/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: SintetizadorSomUrna.java
 */
package br.gov.justicaeleitoral.urna.visao;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.SourceDataLine;

/**
 * Classe utilitaria responsavel pelos sinais sonoros e pelo som oficial de confirmacao da urna.
 */
public class SintetizadorSomUrna {
    /* Parametros de audio PCM e caminho do arquivo WAV de confirmacao */
    private static final float TAXA_AMOSTRAGEM = 22050.0F;
    private static final String CAMINHO_RECURSO_CONFIRMA = "/recursos/sons/confirma-urna.wav";
    private static final String CAMINHO_ARQUIVO_CONFIRMA = "recursos/sons/confirma-urna.wav";

    private SintetizadorSomUrna() {
    }

    // --- Funcionalidade: Reproducao assincrona de efeitos sonoros ---

    public static void reproduzirToqueTecla() {
        executarEmThread(() -> tocarNotaSintetizada(880.0, 45, 0.18));
    }

    public static void reproduzirSomConfirmacaoCurto() {
        executarEmThread(() -> {
            tocarNotaSintetizada(1046.5, 85, 0.24);
            tocarNotaSintetizada(1318.5, 105, 0.24);
        });
    }

    public static void reproduzirSomConfirmacaoFim() {
        executarEmThread(() -> {
            boolean reproduziuWav = tocarAudioWavConfirmacao();
            if (!reproduziuWav) {
                tocarNotaSintetizada(1046.5, 95, 0.28);
                tocarNotaSintetizada(1318.5, 95, 0.28);
                tocarNotaSintetizada(1568.0, 95, 0.28);
                tocarNotaSintetizada(2093.0, 260, 0.30);
            }
        });
    }

    private static boolean tocarAudioWavConfirmacao() {
        try {
            InputStream fluxoBruto = SintetizadorSomUrna.class.getResourceAsStream(CAMINHO_RECURSO_CONFIRMA);
            if (fluxoBruto == null) {
                File arquivoExterno = new File(CAMINHO_ARQUIVO_CONFIRMA);
                if (arquivoExterno.exists()) {
                    fluxoBruto = new FileInputStream(arquivoExterno);
                }
            }
            if (fluxoBruto == null) {
                return false;
            }

            try (BufferedInputStream fluxoBufferizado = new BufferedInputStream(fluxoBruto);
                 AudioInputStream fluxoAudio = AudioSystem.getAudioInputStream(fluxoBufferizado)) {
                Clip clipConfirmacao = AudioSystem.getClip();
                clipConfirmacao.addLineListener(evento -> {
                    if (evento.getType() == LineEvent.Type.STOP) {
                        clipConfirmacao.close();
                    }
                });
                clipConfirmacao.open(fluxoAudio);
                clipConfirmacao.start();
                return true;
            }
        } catch (Exception excecao) {
            return false;
        }
    }

    private static void executarEmThread(Runnable tarefa) {
        Thread linhaAudio = new Thread(tarefa);
        linhaAudio.setDaemon(true);
        linhaAudio.start();
    }

    private static void tocarNotaSintetizada(double frequenciaHertz, int duracaoMilissegundos, double volume) {
        try {
            AudioFormat formato = new AudioFormat(TAXA_AMOSTRAGEM, 8, 1, true, false);
            int totalAmostras = (int) ((duracaoMilissegundos / 1000.0) * TAXA_AMOSTRAGEM);
            byte[] amostrasAudio = new byte[totalAmostras];

            for (int i = 0; i < totalAmostras; i++) {
                double angulo = 2.0 * Math.PI * i * frequenciaHertz / TAXA_AMOSTRAGEM;
                double envelope = 1.0 - ((double) i / totalAmostras);
                amostrasAudio[i] = (byte) (Math.sin(angulo) * 127.0 * volume * envelope);
            }

            try (SourceDataLine saidaAudio = AudioSystem.getSourceDataLine(formato)) {
                saidaAudio.open(formato);
                saidaAudio.start();
                saidaAudio.write(amostrasAudio, 0, amostrasAudio.length);
                saidaAudio.drain();
            }
        } catch (Exception excecao) {
            /* Ignora silenciosamente caso o dispositivo de som nao esteja disponivel */
        }
    }
}
