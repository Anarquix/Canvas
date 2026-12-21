package me.chubbyduck.canvas.elements.skin;

import me.chubbyduck.canvas.asset.NineSliceImage;
import me.chubbyduck.canvas.asset.Theme;
import me.chubbyduck.canvas.layout.Insets;
import org.jspecify.annotations.NullMarked;

/**
 * Anarquix: o skin dos temas cujo id começa por "anarquix" (ver {@link #applies}). Mais limpo que o OreUI: cantos
 * arredondados de 1 px, contorno fino, brilho de 1 px em cima, relevo de 2 px em baixo nos botões e o acento nas peças
 * ativas. As medidas que o resto da Canvas usa (conteúdo do botão a 1 px do topo, 3 px em baixo) mantêm-se.
 */
@NullMarked
public final class AnarquixSkins {

    private static final int CLEAR = 0x00000000;

    private AnarquixSkins() {
    }

    public static boolean applies(final Theme theme) {
        return theme.id().startsWith("anarquix");
    }

    /** Botão 7x9: contorno com cantos cortados, brilho em cima, face, 2 px de relevo em baixo. */
    public static NineSliceImage button(final Theme theme, final Variant variant) {
        final Theme.Palette p = theme.palette();
        final int border;
        final int top;
        final int face;
        final int lip;
        switch (variant) {
            case SELECTED -> {
                border = p.accentEdge();
                top = p.accentHighlight();
                face = p.accent();
                lip = p.accentShade();
            }
            case DISABLED -> {
                border = p.outlineStrong();
                top = p.disabled();
                face = p.disabled();
                lip = OreSkins.darken(p.disabled(), 0.35f);
            }
            default -> {
                border = p.outlineStrong();
                top = p.highlightStrong();
                face = p.surfaceRaised();
                lip = p.shade();
            }
        }
        final PixelCanvas px = PixelCanvas.canvas(7, 9)
            .fill(face)
            .fill(1, 1, 5, 1, top)
            .fill(1, 6, 5, 2, lip)
            .outline(border);
        corners(px, 7, 9);
        return new NineSliceImage(px.image(), Insets.of(2, 2, 3, 2));
    }

    /** Cartão: fundo, contorno fino, brilho em cima, sombra de 1 px em baixo, cantos cortados. */
    public static NineSliceImage panel(final Theme theme) {
        final Theme.Palette p = theme.palette();
        final PixelCanvas px = PixelCanvas.canvas(7, 7)
            .fill(p.surface())
            .fill(1, 1, 5, 1, p.highlight())
            .fill(1, 5, 5, 1, p.edgeShade())
            .outline(p.outlineStrong());
        corners(px, 7, 7);
        return new NineSliceImage(px.image(), Insets.of(2, 2, 2, 2));
    }

    /** Faixa de cabeçalho: linha do acento em cima, fundo do cabeçalho, linha separadora em baixo. */
    public static NineSliceImage panelHeader(final Theme theme) {
        final Theme.Palette p = theme.palette();
        final PixelCanvas px = PixelCanvas.canvas(7, 6)
            .fill(p.header())
            .fill(1, 1, 5, 1, p.accentEdge())
            .fill(0, 5, 7, 1, p.rule())
            .fill(0, 0, 7, 1, p.outlineStrong())
            .fill(0, 0, 1, 5, p.outlineStrong())
            .fill(6, 0, 1, 5, p.outlineStrong());
        px.set(0, 0, CLEAR).set(6, 0, CLEAR);
        return new NineSliceImage(px.image(), Insets.of(2, 2, 2, 2));
    }

    /** Poço (campos, barras): fundo escuro, sombra interior em cima, cantos cortados. */
    public static NineSliceImage sunken(final Theme theme) {
        final Theme.Palette p = theme.palette();
        final PixelCanvas px = PixelCanvas.canvas(5, 5)
            .fill(p.surfaceSunken())
            .fill(1, 1, 3, 1, OreSkins.darken(p.surfaceSunken(), 0.35f))
            .outline(p.outline());
        corners(px, 5, 5);
        return new NineSliceImage(px.image(), Insets.of(2, 2, 2, 2));
    }

    /** Poço cheio com o acento (parte cheia das barras), com brilho em cima. */
    public static NineSliceImage sunkenAccent(final Theme theme) {
        final Theme.Palette p = theme.palette();
        final PixelCanvas px = PixelCanvas.canvas(5, 5)
            .fill(p.accent())
            .fill(1, 1, 3, 1, p.accentHighlight())
            .outline(p.accentShade());
        corners(px, 5, 5);
        return new NineSliceImage(px.image(), Insets.of(2, 2, 2, 2));
    }

    /** Interruptor 28x14 em forma de pílula: calha escura (desligado) ou do acento (ligado) e bola clara. */
    public static java.awt.image.BufferedImage toggle(final Theme theme, final boolean on) {
        final Theme.Palette p = theme.palette();
        final PixelCanvas px = PixelCanvas.canvas(28, 14);
        if (on) {
            px.fill(p.accent()).fill(1, 1, 26, 1, p.accentHighlight()).outline(p.accentEdge());
        } else {
            px.fill(p.surfaceSunken()).fill(1, 1, 26, 1, OreSkins.darken(p.surfaceSunken(), 0.35f)).outline(p.outlineStrong());
        }
        pill(px, 0, 0, 28, 14, CLEAR);
        final int kx = on ? 15 : 2;
        final int knob = on ? 0xFFFFFFFF : p.textMuted();
        px.fill(kx, 2, 11, 10, knob)
            .fill(kx, 11, 11, 1, OreSkins.darken(knob, 0.25f));
        pill(px, kx, 2, 11, 10, on ? p.accent() : p.surfaceSunken());
        return px.image();
    }

    /** Corta o píxel de cada canto (cantos arredondados de 1 px). */
    private static void corners(final PixelCanvas px, final int w, final int h) {
        px.set(0, 0, CLEAR).set(w - 1, 0, CLEAR).set(0, h - 1, CLEAR).set(w - 1, h - 1, CLEAR);
    }

    /** Arredonda os cantos de um retângulo com 2 px (forma de pílula pequena). */
    private static void pill(final PixelCanvas px, final int x, final int y, final int w, final int h, final int c) {
        px.set(x, y, c).set(x + 1, y, c).set(x, y + 1, c)
            .set(x + w - 1, y, c).set(x + w - 2, y, c).set(x + w - 1, y + 1, c)
            .set(x, y + h - 1, c).set(x + 1, y + h - 1, c).set(x, y + h - 2, c)
            .set(x + w - 1, y + h - 1, c).set(x + w - 2, y + h - 1, c).set(x + w - 1, y + h - 2, c);
    }
}
