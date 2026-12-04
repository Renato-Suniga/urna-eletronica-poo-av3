/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: PainelBrasaoEleitoral.java
 */
package br.gov.justicaeleitoral.urna.visao;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Painel grafico que desenha o cabecalho institucional da Justica Eleitoral acima do teclado.
 */
public class PainelBrasaoEleitoral extends JPanel {
    /* Constante de serializacao */
    private static final long serialVersionUID = 1L;

    public PainelBrasaoEleitoral() {
        setPreferredSize(new Dimension(0, 68));
        setOpaque(false);
    }

    // --- Funcionalidade: Desenho vetorial do brasao e titulo institucional ---

    @Override
    protected void paintComponent(Graphics contextoGrafico) {
        super.paintComponent(contextoGrafico);
        Graphics2D grafico = (Graphics2D) contextoGrafico.create();
        grafico.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int largura = getWidth();
        int altura = getHeight();

        grafico.setColor(new Color(248, 250, 252));
        grafico.fillRoundRect(0, 0, largura - 1, altura - 1, 12, 12);
        grafico.setColor(new Color(175, 182, 192));
        grafico.drawRoundRect(0, 0, largura - 1, altura - 1, 12, 12);

        /* Emblema circular estilizado da Republica */
        int centroX = 42;
        int centroY = altura / 2;
        grafico.setColor(new Color(22, 68, 122));
        grafico.fillOval(centroX - 20, centroY - 20, 40, 40);
        grafico.setColor(new Color(235, 185, 35));
        grafico.setStroke(new BasicStroke(2.2F));
        grafico.drawOval(centroX - 16, centroY - 16, 32, 32);

        /* Estrela central dourada */
        grafico.fillOval(centroX - 6, centroY - 6, 12, 12);

        /* Textos institucionais */
        grafico.setColor(new Color(28, 34, 42));
        grafico.setFont(new Font("SansSerif", Font.BOLD, 18));
        grafico.drawString("JUSTIÇA", 82, 30);
        grafico.drawString("ELEITORAL", 82, 52);

        grafico.dispose();
    }
}
