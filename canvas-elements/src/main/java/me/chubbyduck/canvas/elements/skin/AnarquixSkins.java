package me.chubbyduck.canvas.elements.skin;

import me.chubbyduck.canvas.asset.NineSliceImage;
import me.chubbyduck.canvas.asset.Theme;
import me.chubbyduck.canvas.elements.display.Panel;
import me.chubbyduck.canvas.layout.Insets;
import org.jspecify.annotations.NullMarked;

import java.awt.image.BufferedImage;

/**
 * Anarquix: o skin dos temas cujo id começa por "anarquix" (ver {@link #applies}), igual ao design «Minecraft
 * arrumado» (RankupMC) dos menus Anarquix: cantos em escada, relevo de píxel (claro em cima/esquerda, escuro em
 * baixo/direita), colunas com uma linha aqua em cima, cartões mais claros, etiquetas em caixinhas coloridas, botão
 * principal aqua com texto escuro e fechar vermelho. Sem contorno preto. As medidas que o resto da Canvas usa
 * (conteúdo do botão a 1 px do topo, 3 px em baixo) mantêm-se.
 */
@NullMarked
public final class AnarquixSkins {

    private static final int CLEAR = 0x00000000;

    private AnarquixSkins() {
    }

    public static boolean applies(final Theme theme) {
        return theme.id().startsWith("anarquix");
    }

    // ------------------------------------------------------------------ botões

    /** Botão 7x9: face, relevo claro em cima/esquerda, 2 px escuros em baixo e 1 à direita, cantos em escada. */
    public static NineSliceImage button(final Theme theme, final Variant variant) {
        final Theme.Palette p = theme.palette();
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
                face = 0xFFB83A3A;
                light = 0xFFE06464;
                dark = 0xFF7E2222;
            }
            case DISABLED -> {
                face = p.disabled();
                light = OreSkins.lighten(p.disabled(), 0.08f);
                dark = OreSkins.darken(p.disabled(), 0.3f);
            }
            default -> {
                face = p.surfaceRaised();
                light = p.highlight();
                dark = p.shade();
            }
        }
        return new NineSliceImage(bevel(7, 9, face, light, dark, 2).image(), Insets.of(2, 2, 3, 2));
    }

    // ------------------------------------------------------------------ painéis

    /** Painel por estilo (coluna por omissão). */
    public static NineSliceImage panel(final Theme theme, final Panel.Style style) {
        final Theme.Palette p = theme.palette();
        return switch (style) {
            case CARD -> new NineSliceImage(bevel(7, 7, p.surfaceRaised(), p.highlight(), p.edgeShade(), 1).image(), Insets.of(2, 2, 2, 2));
            case CARD_DIM -> new NineSliceImage(bevel(7, 7, p.disabled(), OreSkins.lighten(p.disabled(), 0.06f), p.edgeShade(), 1).image(),
                Insets.of(2, 2, 2, 2));
            case CARD_CURRENT -> stripe(p.surfaceRaised(), p.highlight(), p.edgeShade(), 0xFFF5C451);
            case CARD_NEXT -> stripe(0xFF24363A, 0xFF2F4A4E, p.edgeShade(), p.accent());
            case SLOT -> slot(p);
            case TAG_GREEN -> tag(0xFF234A2A);
            case TAG_GOLD -> tag(0xFF4A3B12);
            case TAG_AQUA -> tag(0xFF134A43);
            case TAG_RED -> tag(0xFF4A1C1C);
            case TAG_GREY -> tag(p.surfaceRaised());
            default -> column(p);
        };
    }

    /** Coluna: fundo, linha aqua em cima, relevo à esquerda, sombra em baixo/direita, cantos em escada. */
    private static NineSliceImage column(final Theme.Palette p) {
        final PixelCanvas px = PixelCanvas.canvas(7, 7).fill(p.surface())
            .fill(0, 0, 7, 1, mix(p.accent(), p.surface(), 0.4f))
            .fill(0, 1, 1, 6, p.rule())
            .fill(6, 1, 1, 6, p.shade())
            .fill(0, 6, 7, 1, p.shade());
        steps(px, 7, 7);
        return new NineSliceImage(px.image(), Insets.of(2, 2, 2, 2));
    }

    /** Cartão com a barra de cor à esquerda (rank atual, próximo). */
    private static NineSliceImage stripe(final int face, final int light, final int dark, final int bar) {
        final PixelCanvas px = bevel(7, 7, face, light, dark, 1);
        px.fill(0, 1, 2, 5, bar);
        steps(px, 7, 7);
        return new NineSliceImage(px.image(), Insets.of(2, 2, 2, 2));
    }

    /** Poço (onde ficam ícones, campos): fundo escuro, sombra em cima/esquerda, luz em baixo/direita. */
    private static NineSliceImage slot(final Theme.Palette p) {
        final PixelCanvas px = PixelCanvas.canvas(5, 5).fill(p.surfaceSunken())
            .fill(0, 0, 5, 1, p.outline()).fill(0, 0, 1, 5, p.outline())
            .fill(0, 4, 5, 1, p.highlightStrong()).fill(4, 0, 1, 5, p.highlightStrong());
        return new NineSliceImage(px.image(), Insets.of(1, 1, 1, 1));
    }

    /** Etiqueta: caixinha lisa de uma cor, cantos cortados. */
    private static NineSliceImage tag(final int color) {
        final PixelCanvas px = PixelCanvas.canvas(5, 5).fill(color);
        px.set(0, 0, CLEAR).set(4, 0, CLEAR).set(0, 4, CLEAR).set(4, 4, CLEAR);
        return new NineSliceImage(px.image(), Insets.of(1, 1, 1, 1));
    }

    /** Faixa de cabeçalho de um painel com título: fundo do cabeçalho, linha aqua em cima. */
    public static NineSliceImage panelHeader(final Theme theme) {
        final Theme.Palette p = theme.palette();
        final PixelCanvas px = PixelCanvas.canvas(7, 6).fill(p.header())
            .fill(0, 0, 7, 1, p.accent())
            .fill(0, 5, 7, 1, p.shade());
        px.set(0, 0, CLEAR).set(1, 0, CLEAR).set(0, 1, CLEAR).set(6, 0, CLEAR).set(5, 0, CLEAR).set(6, 1, CLEAR);
        return new NineSliceImage(px.image(), Insets.of(2, 2, 2, 2));
    }

    /** Calha das barras e campos: escura com sombra interior. */
    public static NineSliceImage sunken(final Theme theme) {
        final Theme.Palette p = theme.palette();
        final PixelCanvas px = PixelCanvas.canvas(5, 5).fill(0xFF14161A)
            .fill(0, 0, 5, 1, 0xFF0C0D10).fill(0, 0, 1, 5, 0xFF0C0D10);
        return new NineSliceImage(px.image(), Insets.of(1, 1, 1, 1));
    }

    /** Parte cheia das barras: cor do acento com brilho em cima. */
    public static NineSliceImage sunkenAccent(final Theme theme) {
        final Theme.Palette p = theme.palette();
        final PixelCanvas px = PixelCanvas.canvas(5, 5).fill(p.accent()).fill(0, 0, 5, 1, p.accentHighlight());
        return new NineSliceImage(px.image(), Insets.of(1, 1, 1, 1));
    }

    /** Interruptor 28x14: calha escura (desligado) ou aqua (ligado) e o bloco com relevo, como um botão. */
    public static BufferedImage toggle(final Theme theme, final boolean on) {
        final Theme.Palette p = theme.palette();
        final PixelCanvas px = PixelCanvas.canvas(28, 14);
        if (on) {
            px.fill(p.accentShade()).fill(1, 1, 26, 12, p.accent()).fill(1, 1, 26, 1, p.accentHighlight());
        } else {
            px.fill(0xFF0C0D10).fill(1, 1, 26, 12, 0xFF14161A);
        }
        steps(px, 28, 14);
        final int kx = on ? 14 : 0;
        final PixelCanvas knob = bevel(14, 14, p.surfaceRaised(), p.highlightStrong(), p.shade(), 2);
        final BufferedImage k = knob.image();
        for (int y = 0; y < 14; y++) {
            for (int x = 0; x < 14; x++) {
                final int c = k.getRGB(x, y);
                if ((c >>> 24) != 0) {
                    px.set(kx + x, y, c);
                }
            }
        }
        return px.image();
    }

    // ------------------------------------------------------------------ peças

    /** Retângulo com relevo: claro em cima e à esquerda, {@code bottom} px escuros em baixo e 1 à direita. */
    private static PixelCanvas bevel(final int w, final int h, final int face, final int light, final int dark, final int bottom) {
        final PixelCanvas px = PixelCanvas.canvas(w, h).fill(face)
            .fill(0, 0, w, 1, light)
            .fill(0, 0, 1, h, light)
            .fill(w - 1, 0, 1, h, dark)
            .fill(0, h - bottom, w, bottom, dark);
        steps(px, w, h);
        return px;
    }

    /** Cantos em escada (2 px), como no design. */
    private static void steps(final PixelCanvas px, final int w, final int h) {
        px.set(0, 0, CLEAR).set(1, 0, CLEAR).set(0, 1, CLEAR)
            .set(w - 1, 0, CLEAR).set(w - 2, 0, CLEAR).set(w - 1, 1, CLEAR)
            .set(0, h - 1, CLEAR).set(1, h - 1, CLEAR).set(0, h - 2, CLEAR)
            .set(w - 1, h - 1, CLEAR).set(w - 2, h - 1, CLEAR).set(w - 1, h - 2, CLEAR);
    }

    private static int mix(final int a, final int b, final float t) {
        final int r = Math.round(((a >> 16) & 0xFF) * t + ((b >> 16) & 0xFF) * (1 - t));
        final int g = Math.round(((a >> 8) & 0xFF) * t + ((b >> 8) & 0xFF) * (1 - t));
        final int bl = Math.round((a & 0xFF) * t + (b & 0xFF) * (1 - t));
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }
}
