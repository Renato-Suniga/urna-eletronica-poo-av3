/*
 * Projeto: Urna Eletronica Simplificada em Memoria
 * Disciplina: Programacao Orientada a Objetos - AV3
 * Arquivo: GeradorAvatarCandidato.java
 */
package br.gov.justicaeleitoral.urna.visao;

import br.gov.justicaeleitoral.urna.modelo.Candidato;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Classe utilitaria da camada de visao que carrega fotos reais da pasta 'fotos-candidatos'
 * ou gera retratos visuais estilizados quando nao houver arquivo de imagem.
 */
public class GeradorAvatarCandidato {
    /* Dimensoes padrao da foto exibida no visor da urna e na lista lateral */
    private static final int LARGURA_FOTO_VISOR = 136;
    private static final int ALTURA_FOTO_VISOR = 166;
    private static final int LARGURA_MINIATURA = 48;
    private static final int ALTURA_MINIATURA = 56;
    private static final String PASTA_FOTOS = "fotos-candidatos";
    private static final String[] EXTENSOES_SUPORTADAS = {".png", ".jpg", ".jpeg", ".bmp"};

    private GeradorAvatarCandidato() {
    }

    // --- Funcionalidade: Carregamento de foto externa ou geracao de avatar ---

    public static ImageIcon criarFotoCandidato(Candidato candidato) {
        BufferedImage fotoReal = carregarFotoArquivoCandidato(candidato);
        if (fotoReal != null) {
            return formatarFotoReal(fotoReal, candidato, LARGURA_FOTO_VISOR, ALTURA_FOTO_VISOR, true);
        }
        return desenharAvatar(candidato, LARGURA_FOTO_VISOR, ALTURA_FOTO_VISOR, true);
    }

    public static ImageIcon criarMiniaturaCandidato(Candidato candidato) {
        BufferedImage fotoReal = carregarFotoArquivoCandidato(candidato);
        if (fotoReal != null) {
            return formatarFotoReal(fotoReal, candidato, LARGURA_MINIATURA, ALTURA_MINIATURA, false);
        }
        return desenharAvatar(candidato, LARGURA_MINIATURA, ALTURA_MINIATURA, false);
    }

    private static BufferedImage carregarFotoArquivoCandidato(Candidato candidato) {
        String numero = candidato.obterNumero();
        String cargoMinusculo = candidato.obterCargo().name().toLowerCase();
        String[] prefixosNome = {numero, cargoMinusculo + "_" + numero, cargoMinusculo + "-" + numero};

        List<File> pastasCandidatas = obterPastasDeFotosPossiveis();
        for (int p = 0; p < pastasCandidatas.size(); p++) {
            File pasta = pastasCandidatas.get(p);
            if (!pasta.exists() || !pasta.isDirectory()) {
                continue;
            }
            for (int n = 0; n < prefixosNome.length; n++) {
                for (int e = 0; e < EXTENSOES_SUPORTADAS.length; e++) {
                    String nomeArquivo = prefixosNome[n] + EXTENSOES_SUPORTADAS[e];
                    File arquivoImagem = new File(pasta, nomeArquivo);
                    if (arquivoImagem.exists() && arquivoImagem.isFile()) {
                        try {
                            BufferedImage imagem = ImageIO.read(arquivoImagem);
                            if (imagem != null) {
                                return imagem;
                            }
                        } catch (Exception ignored) {
                        }
                    }
                    File arquivoMaiusculo = new File(pasta, prefixosNome[n] + EXTENSOES_SUPORTADAS[e].toUpperCase());
                    if (arquivoMaiusculo.exists() && arquivoMaiusculo.isFile()) {
                        try {
                            BufferedImage imagem = ImageIO.read(arquivoMaiusculo);
                            if (imagem != null) {
                                return imagem;
                            }
                        } catch (Exception ignored) {
                        }
                    }
                }
            }
        }

        /* Fallback: tenta carregar de recursos embutidos dentro do JAR */
        for (int n = 0; n < prefixosNome.length; n++) {
            for (int e = 0; e < EXTENSOES_SUPORTADAS.length; e++) {
                String caminhoRecurso = "/recursos/" + PASTA_FOTOS + "/" + prefixosNome[n] + EXTENSOES_SUPORTADAS[e];
                try (InputStream fluxo = GeradorAvatarCandidato.class.getResourceAsStream(caminhoRecurso)) {
                    if (fluxo != null) {
                        BufferedImage imagem = ImageIO.read(fluxo);
                        if (imagem != null) {
                            return imagem;
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        }

        return null;
    }

    private static List<File> obterPastasDeFotosPossiveis() {
        List<File> pastas = new ArrayList<>();
        pastas.add(new File(PASTA_FOTOS));

        try {
            URI localCodigo = GeradorAvatarCandidato.class
                    .getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI();
            File arquivoBase = new File(localCodigo);
            File diretorioBase = arquivoBase.isDirectory() ? arquivoBase : arquivoBase.getParentFile();
            if (diretorioBase != null) {
                pastas.add(new File(diretorioBase, PASTA_FOTOS));
                if (diretorioBase.getParentFile() != null) {
                    pastas.add(new File(diretorioBase.getParentFile(), PASTA_FOTOS));
                    if (diretorioBase.getParentFile().getParentFile() != null) {
                        pastas.add(new File(diretorioBase.getParentFile().getParentFile(), PASTA_FOTOS));
                        if (diretorioBase.getParentFile().getParentFile().getParentFile() != null) {
                            pastas.add(new File(
                                    diretorioBase.getParentFile().getParentFile().getParentFile(),
                                    PASTA_FOTOS));
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }

        return pastas;
    }

    private static ImageIcon formatarFotoReal(
            BufferedImage imagemOriginal,
            Candidato candidato,
            int largura,
            int altura,
            boolean exibirRodapePartido) {
        BufferedImage quadro = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_RGB);
        Graphics2D grafico = quadro.createGraphics();
        grafico.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        grafico.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        grafico.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        grafico.setColor(new Color(235, 238, 242));
        grafico.fillRect(0, 0, largura, altura);

        int alturaUtil = exibirRodapePartido ? (altura - 24) : altura;
        double escalaX = (double) largura / imagemOriginal.getWidth();
        double escalaY = (double) alturaUtil / imagemOriginal.getHeight();
        double escala = Math.max(escalaX, escalaY);

        int novaLargura = (int) Math.round(imagemOriginal.getWidth() * escala);
        int novaAltura = (int) Math.round(imagemOriginal.getHeight() * escala);
        int posX = (largura - novaLargura) / 2;
        int posY = (alturaUtil - novaAltura) / 4;

        grafico.drawImage(imagemOriginal, posX, posY, novaLargura, novaAltura, null);

        if (exibirRodapePartido) {
            desenharRodapeIdentificacao(grafico, candidato, largura, altura);
        }

        grafico.dispose();
        return new ImageIcon(quadro);
    }

    private static ImageIcon desenharAvatar(
            Candidato candidato,
            int largura,
            int altura,
            boolean exibirRodapePartido) {
        BufferedImage imagem = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_RGB);
        Graphics2D grafico = imagem.createGraphics();
        grafico.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color corBase = decodificarCorSegura(candidato.obterCorAvatarHexadecimal());
        GradientPaint gradiente = new GradientPaint(0, 0, corBase.brighter(), 0, altura, corBase.darker());
        grafico.setPaint(gradiente);
        grafico.fillRect(0, 0, largura, altura);

        /* Moldura interna sutil */
        grafico.setColor(new Color(255, 255, 255, 80));
        grafico.setStroke(new BasicStroke(2.0F));
        grafico.drawRect(2, 2, largura - 5, altura - 5);

        /* Silhueta estilizada proporcional ao tamanho */
        grafico.setColor(new Color(255, 255, 255, 232));
        int diametroCabeca = (int) (largura * 0.36);
        int cabecaX = (largura - diametroCabeca) / 2;
        int cabecaY = (int) (altura * 0.13);
        grafico.fillOval(cabecaX, cabecaY, diametroCabeca, diametroCabeca);

        int larguraTronco = (int) (largura * 0.64);
        int alturaTronco = (int) (altura * 0.38);
        int troncoX = (largura - larguraTronco) / 2;
        int troncoY = (int) (altura * 0.47);
        grafico.fillRoundRect(troncoX, troncoY, larguraTronco, alturaTronco, 16, 16);

        /* Iniciais do candidato sobre o retrato */
        String iniciais = extrairIniciais(candidato.obterNome());
        grafico.setColor(corBase.darker());
        int tamanhoFonte = exibirRodapePartido ? 20 : 12;
        grafico.setFont(new Font("SansSerif", Font.BOLD, tamanhoFonte));
        FontMetrics metricas = grafico.getFontMetrics();
        int textoX = (largura - metricas.stringWidth(iniciais)) / 2;
        int textoY = troncoY + (alturaTronco / 2) + (metricas.getAscent() / 3);
        grafico.drawString(iniciais, textoX, textoY);

        if (exibirRodapePartido) {
            desenharRodapeIdentificacao(grafico, candidato, largura, altura);
        }

        grafico.dispose();
        return new ImageIcon(imagem);
    }

    private static void desenharRodapeIdentificacao(
            Graphics2D grafico,
            Candidato candidato,
            int largura,
            int altura) {
        grafico.setColor(new Color(18, 22, 28, 225));
        grafico.fillRect(0, altura - 24, largura, 24);
        grafico.setColor(Color.WHITE);
        grafico.setFont(new Font("SansSerif", Font.BOLD, 12));
        String textoPartido = candidato.obterPartido().obterSigla() + " • " + candidato.obterNumero();
        FontMetrics metricasRodape = grafico.getFontMetrics();
        int rodapeX = (largura - metricasRodape.stringWidth(textoPartido)) / 2;
        grafico.drawString(textoPartido, rodapeX, altura - 7);
    }

    private static Color decodificarCorSegura(String hexadecimal) {
        try {
            return Color.decode(hexadecimal);
        } catch (Exception excecao) {
            return new Color(45, 95, 155);
        }
    }

    private static String extrairIniciais(String nomeCompleto) {
        String[] partes = nomeCompleto.trim().split("\s+");
        if (partes.length == 1) {
            return partes[0].substring(0, Math.min(2, partes[0].length())).toUpperCase();
        }
        return ("" + partes[0].charAt(0) + partes[partes.length - 1].charAt(0)).toUpperCase();
    }
}
