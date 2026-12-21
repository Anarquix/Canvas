package me.chubbyduck.canvas.elements.skin;

import me.chubbyduck.canvas.asset.NineSliceImage;
import me.chubbyduck.canvas.asset.Theme;
import me.chubbyduck.canvas.elements.display.Panel;
import me.chubbyduck.canvas.layout.Insets;
import org.jspecify.annotations.NullMarked;

import java.awt.image.BufferedImage;

/**
 * Anarquix: o skin dos temas cujo id começa por "anarquix" (ver {@link #applies}). Estilo cinzento liso dos menus de
 * referência escolhidos pelo dono: painéis cinzentos com contorno fino, cartões com contorno claro, poços escuros
 * para os ícones, botões cheios (verde, roxo, vermelho, claro) com 1 px de luz em cima e 2 px de sombra em baixo,
 * separador escolhido escuro com um traço por baixo, faixas de cor à esquerda ou em cima, etiquetas com contorno e
 * interruptores quadrados. Cantos retos. As medidas que o resto da Canvas usa (conteúdo do botão a 1 px do topo, 3 px
 * em baixo) mantêm-se.
 */
@NullMarked
public final class AnarquixSkins {

    static final int GREEN = 0xFF3E8B2E;
    static final int GOLD = 0xFFE0A526;
    static final int PURPLE = 0xFF7244E0;
    static final int RED = 0xFFC93636;
    static final int AQUA = 0xFF4FC3EA;

    private AnarquixSkins() {
    }

    public static boolean applies(final Theme theme) {
        return theme.id().startsWith("anarquix");
    }

    // ------------------------------------------------------------------ botões

    /** Botão 7x9: face, 1 px de luz em cima, 2 px de sombra em baixo, contorno escuro. */
    public static NineSliceImage button(final Theme theme, final Variant variant) {
        final Theme.Palette p = theme.palette();
        if (variant == Variant.TAB_ACTIVE) {
            final PixelCanvas px = PixelCanvas.canvas(7, 9).fill(0xFF262626)
                .fill(0, 0, 7, 1, 0xFF1E1E1E)
                .fill(1, 7, 5, 1, GOLD);
            return new NineSliceImage(px.image(), Insets.of(2, 2, 3, 2));
        }
        final int face;
        final int light;
        final int dark;
        switch (variant) {
            case SELECTED -> {
                face = p.accent();
                light = p.accentHighlight();
                dark = p.accentShade();
            }
            case DANGER -> {
                face = RED;
                light = 0xFFE05A5A;
                dark = 0xFF8A2121;
            }
            case PURPLE -> {
                face = PURPLE;
                light = 0xFF9370F0;
                dark = 0xFF4B2A9E;
            }
            case LIGHT -> {
                face = 0xFFD4D4D4;
                light = 0xFFF0F0F0;
                dark = 0xFF8E8E8E;
            }
            case DISABLED -> {
                face = p.disabled();
                light = p.disabled();
                dark = OreSkins.darken(p.disabled(), 0.3f);
            }
            default -> {
                face = p.surfaceRaised();
                light = p.highlight();
                dark = p.shade();
            }
        }
        final PixelCanvas px = PixelCanvas.canvas(7, 9).fill(face)
            .fill(1, 1, 5, 1, light)
            .fill(1, 2, 1, 4, OreSkins.mix(face, light, 0.45f))
            .fill(5, 2, 1, 4, OreSkins.mix(face, light, 0.45f))
            .fill(1, 6, 5, 2, dark)
            .outline(p.outline());
        return new NineSliceImage(px.image(), Insets.of(2, 2, 3, 2));
    }

    // ------------------------------------------------------------------ painéis

    /** Painel por estilo (coluna por omissão). */
    public static NineSliceImage panel(final Theme theme, final Panel.Style style) {
        final Theme.Palette p = theme.palette();
        return switch (style) {
            case CARD -> framed(p.surfaceRaised(), p.outlineStrong(), p.outline());
            case CARD_DIM -> framed(OreSkins.darken(p.surfaceRaised(), 0.24f), p.rule(), p.outline());
            case CARD_CURRENT -> stripe(p, GOLD);
            case CARD_NEXT -> stripe(p, GREEN);
            case CARD_RED -> stripe(p, RED);
            case CARD_PURPLE -> stripe(p, PURPLE);
            case TOP_GOLD -> topLine(p, GOLD);
            case TOP_GREEN -> topLine(p, GREEN);
            case TOP_PURPLE -> topLine(p, PURPLE);
            case TOP_RED -> topLine(p, RED);
            case TOP_AQUA -> topLine(p, AQUA);
            case SLOT -> framed(p.surfaceSunken(), OreSkins.darken(p.surfaceSunken(), 0.25f), p.outline());
            case TAG_GREEN -> boxed(0xFF2C6A21, 0xFF5BC046);
            case TAG_GOLD -> boxed(0xFF4A3A10, GOLD);
            case TAG_AQUA -> boxed(0xFF4B2A9E, 0xFF9370F0);
            case TAG_RED -> boxed(0xFF6A1E1E, 0xFFE05A5A);
            case TAG_GREY -> boxed(p.surfaceRaised(), p.highlightStrong());
            default -> boxed(p.surface(), p.rule());
        };
    }

    /** Retângulo liso com contorno de 1 px. */
    private static NineSliceImage boxed(final int fill, final int border) {
        final PixelCanvas px = PixelCanvas.canvas(5, 5).fill(fill).outline(border);
        return new NineSliceImage(px.image(), Insets.of(1, 1, 1, 1));
    }

    /** Contorno escuro por fora, aresta clara por dentro: o cartão destaca-se do fundo como nos menus de referência. */
    private static NineSliceImage framed(final int fill, final int edge, final int outline) {
        final PixelCanvas px = PixelCanvas.canvas(7, 7).fill(fill).outline(1, 1, 5, 5, edge).outline(outline);
        return new NineSliceImage(px.image(), Insets.of(2, 2, 2, 2));
    }

    /** Cartão com uma faixa de cor de 3 px à esquerda. */
    private static NineSliceImage stripe(final Theme.Palette p, final int color) {
        final PixelCanvas px = PixelCanvas.canvas(9, 7).fill(p.surfaceRaised()).outline(1, 1, 7, 5, p.outlineStrong())
            .outline(p.outline()).fill(1, 1, 3, 5, color).fill(1, 1, 3, 1, OreSkins.mix(color, 0xFFFFFFFF, 0.3f));
        return new NineSliceImage(px.image(), Insets.of(2, 2, 2, 5));
    }

    /** Coluna com uma linha de cor de 2 px em cima. */
    private static NineSliceImage topLine(final Theme.Palette p, final int color) {
        final PixelCanvas px = PixelCanvas.canvas(5, 7).fill(p.surface()).outline(p.rule())
            .fill(0, 0, 5, 2, color);
        return new NineSliceImage(px.image(), Insets.of(3, 1, 1, 1));
    }

    /** Faixa de cabeçalho de um painel com título. */
    public static NineSliceImage panelHeader(final Theme theme) {
        final Theme.Palette p = theme.palette();
        final PixelCanvas px = PixelCanvas.canvas(5, 6).fill(p.header()).outline(p.rule()).fill(1, 4, 3, 1, p.shade());
        return new NineSliceImage(px.image(), Insets.of(2, 2, 2, 2));
    }

    /** Calha das barras e campos. */
    public static NineSliceImage sunken(final Theme theme) {
        final PixelCanvas px = PixelCanvas.canvas(5, 5).fill(0xFF1B1B1B).outline(0xFF111111);
        return new NineSliceImage(px.image(), Insets.of(1, 1, 1, 1));
    }

    /** Parte cheia das barras: verde com 1 px de luz em cima. */
    public static NineSliceImage sunkenAccent(final Theme theme) {
        final Theme.Palette p = theme.palette();
        final PixelCanvas px = PixelCanvas.canvas(5, 5).fill(p.accent()).fill(0, 0, 5, 1, p.accentHighlight()).outline(0xFF111111);
        return new NineSliceImage(px.image(), Insets.of(1, 1, 1, 1));
    }

    /** Interruptor 28x14 quadrado: calha (cinzenta ou verde) e um bloco claro à esquerda (desligado) ou à direita. */
    public static BufferedImage toggle(final Theme theme, final boolean on) {
        final Theme.Palette p = theme.palette();
        final PixelCanvas px = PixelCanvas.canvas(28, 14).fill(on ? p.accent() : 0xFF5A5A5A).outline(0xFF1E1E1E);
        final int kx = on ? 14 : 0;
        px.fill(kx, 0, 14, 14, 0xFFCFCFCF)
            .fill(kx + 1, 1, 12, 1, 0xFFF2F2F2)
            .fill(kx + 1, 11, 12, 2, 0xFF9A9A9A)
            .outline(kx, 0, 14, 14, 0xFF1E1E1E);
        return px.image();
    }
}
