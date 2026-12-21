package me.chubbyduck.canvas.core.dialog;

import me.chubbyduck.canvas.layout.Rect;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.ShadowColor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Anarquix: o carácter que faz acender uma zona quando o rato passa por cima (ver o HoverShader do pack). Vai dentro da
 * dica e diz, em 45 bits, a posição e o tamanho da zona e a altura do ecrã: a largura e 3 bits da altura no carácter, o
 * resto na cor da sombra (a única cor de texto com 32 bits).
 */
@NullMarked
public final class HoverFrame {

    public static final Key FONT = Key.key("canvas", "hover");
    public static final int FIRST = 0x100000;
    public static final int COUNT = 8192;
    public static final int COLUMNS = 128;
    public static final int CELL = 4;
    /** Alfa e azul da marca: o alfa é baixo para um cliente sem o shader não a desenhar. */
    public static final int MARK_ALPHA = 20;
    public static final int MARK_BLUE = 165;
    /** Recua os 5 px que a marca avança. */
    public static final int BACK = 0x102000;
    /** Onde o jogo põe o corpo do diálogo (medido no jogo): 67 px abaixo do topo; em baixo o rodapé ocupa 33. */
    public static final int TOP = 67;
    public static final int BOTTOM = 37;

    /** Como se faz a dica: {@code (texto ou null, marca)}. Posto pela plataforma; por omissão uma dica normal. */
    @FunctionalInterface
    public interface Tooltips {
        HoverEventSource<?> of(@Nullable Component text, Component mark);
    }

    private static volatile Tooltips tooltips = (text, mark) -> (text == null ? mark : text.append(mark));

    private HoverFrame() {
    }

    public static void tooltips(final Tooltips maker) {
        tooltips = maker;
    }

    public static HoverEventSource<?> tooltip(final @Nullable Component text, final Component mark) {
        return tooltips.of(text, mark);
    }

    /** Alfa da sombra que diz ao shader "isto é a caixa da dica" em vez de uma zona do ecrã. */
    public static final int BOX = 254;

    /**
     * A caixa da dica desenhada outra vez, por cima da moldura e antes do texto: sem isto a moldura risca as letras.
     * Vai a seguir à marca e no início da primeira linha; {@code width} x {@code height} é o tamanho do texto.
     */
    public static Component box(final int width, final int height) {
        if (width > 1000 || height > 249) {
            return Component.empty();
        }
        final int h = height + 6;
        return glyph((width + 6) << 3 | h >> 5, BOX, h & 31);
    }

    private static Component glyph(final int glyph, final int alpha, final int rgb) {
        return Component.text(Character.toString(FIRST + glyph) + Character.toString(BACK))
            .font(FONT)
            .color(NamedTextColor.WHITE)
            .shadowColor(ShadowColor.shadowColor(alpha << 24 | rgb));
    }

    /** A marca para {@code rect} num ecrã de {@code width} x {@code height}, ou null se a zona não cabe nos bits. */
    public static @Nullable Component mark(final Rect rect, final int width, final int height) {
        final int x = rect.x() - width / 2 + 512;
        if (x < 0 || x > 1023 || rect.y() < 0 || rect.y() > 511 || rect.width() > 1023 || rect.height() > 255 || height > 500) {
            return null;
        }
        final int glyph = rect.width() << 3 | rect.height() >> 5;
        final int alpha = 128 | (height + 3) / 4;
        final int rgb = x << 14 | rect.y() << 5 | rect.height() & 31;
        return glyph(glyph, alpha, rgb);
    }
}
