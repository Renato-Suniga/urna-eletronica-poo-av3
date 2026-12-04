/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: BotaoTeclaUrna.java
 */
package br.gov.justicaeleitoral.urna.visao;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

/**
 * Componente Swing personalizado que desenha uma tecla fisica com relevo da urna eletronica.
 */
public class BotaoTeclaUrna extends JButton {
    /* Constante de serializacao */
    private static final long serialVersionUID = 1L;

    /* Atributos visuais da tecla */
    private final Color corBase;
    private final Color corTexto;
    private final boolean teclaNumerica;

    public BotaoTeclaUrna(String texto, Color corBase, Color corTexto, boolean teclaNumerica) {
        super(texto);
        this.corBase = corBase;
        this.corTexto = corTexto;
        this.teclaNumerica = teclaNumerica;
        configurarEstiloTecla();
    }

    // --- Funcionalidade: Configuracao e pintura customizada do botao ---

    private void configurarEstiloTecla() {
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (teclaNumerica) {
            setFont(new Font("SansSerif", Font.BOLD, 20));
        } else {
            setFont(new Font("SansSerif", Font.BOLD, 11));
        }
    }

    @Override
    protected void paintComponent(Graphics contextoGrafico) {
        Graphics2D grafico = (Graphics2D) contextoGrafico.create();
        grafico.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int largura = getWidth();
        int altura = getHeight();
        boolean pressionado = getModel().isArmed();
        boolean destacado = getModel().isRollover();

        /* Sombra projetada da tecla fisica */
        grafico.setColor(new Color(14, 15, 18));
        grafico.fillRoundRect(3, 4, largura - 4, altura - 4, 10, 10);

        int deslocamento = pressionado ? 2 : 0;
        Color corAtual = destacado ? corBase.brighter() : corBase;
        grafico.setColor(corAtual);
        grafico.fillRoundRect(deslocamento, deslocamento, largura - 5, altura - 5, 10, 10);

        /* Borda superior iluminada */
        grafico.setColor(new Color(255, 255, 255, 55));
        grafico.drawRoundRect(deslocamento, deslocamento, largura - 6, altura - 6, 10, 10);

        /* Texto da tecla */
        grafico.setColor(corTexto);
        grafico.setFont(getFont());
        FontMetrics metricas = grafico.getFontMetrics();
        String texto = getText();

        if (teclaNumerica) {
            int textoX = 14 + deslocamento;
            int textoY = ((altura - 5 + metricas.getAscent() - metricas.getDescent()) / 2) + deslocamento;
            grafico.drawString(texto, textoX, textoY);

            /* Pontos decorativos em relevo estilo Braille da urna real */
            grafico.setColor(new Color(170, 175, 185));
            int centroBrailleX = largura - 22 + deslocamento;
            int centroBrailleY = (altura / 2) - 4 + deslocamento;
            grafico.fillOval(centroBrailleX, centroBrailleY, 3, 3);
            grafico.fillOval(centroBrailleX + 6, centroBrailleY, 3, 3);
            grafico.fillOval(centroBrailleX, centroBrailleY + 6, 3, 3);
        } else {
            int textoX = ((largura - 5 - metricas.stringWidth(texto)) / 2) + deslocamento;
            int textoY = ((altura - 5 + metricas.getAscent() - metricas.getDescent()) / 2) + deslocamento;
            grafico.drawString(texto, textoX, textoY);
        }

        grafico.dispose();
    }
}
