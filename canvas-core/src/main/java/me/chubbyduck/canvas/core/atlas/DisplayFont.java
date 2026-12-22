package me.chubbyduck.canvas.core.atlas;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Anarquix: letra grossa de píxel desenhada por nós, para títulos, botões e etiquetas (maiúsculas, minúsculas, algarismos,
 * acentos e pontuação). Há dois tamanhos: {@link #SMALL} (8 px de altura) e {@link #LARGE}
 * (16 px). Vai para as fontes {@code canvas:d<dy>} e {@code canvas:e<dy>}, por isso o texto fica no píxel certo e
 * nada o tapa, como a letra normal da Canvas.
 */
@NullMarked
public final class DisplayFont {

    public static final Key SMALL = Key.key("canvas", "display");
    public static final Key LARGE = Key.key("canvas", "display_large");
    /** Linhas da célula: 3 por cima para os acentos, 8 da letra, 2 por baixo (cedilha, vírgula). */
    public static final int ABOVE = 3;
    public static final int CELL_HEIGHT = 13;
    public static final int CELL_WIDTH = 8;
    public static final int COLUMNS = 16;
    private static final int SPACE = 3;

    private static final Map<Integer, String[]> GLYPHS = new LinkedHashMap<>();
    /** Fila de caracteres por célula (cada célula pode servir a maiúscula e a minúscula em duas linhas da imagem). */
    private static final List<Integer> ORDER = new ArrayList<>();

    static {
        g('0', "#####", "#####", "##.##", "##.##", "##.##", "##.##", "#####", "#####");
        g('1', "###.", "###.", ".##.", ".##.", ".##.", ".##.", "####", "####");
        g('2', "#####", "#####", "...##", "#####", "#####", "##...", "#####", "#####");
        g('3', "#####", "#####", "...##", ".####", ".####", "...##", "#####", "#####");
        g('4', "##.##", "##.##", "##.##", "#####", "#####", "...##", "...##", "...##");
        g('5', "#####", "#####", "##...", "#####", "#####", "...##", "#####", "#####");
        g('6', "#####", "#####", "##...", "#####", "#####", "##.##", "#####", "#####");
        g('7', "#####", "#####", "...##", "...##", "..##.", "..##.", ".##..", ".##..");
        g('8', "#####", "#####", "##.##", "#####", "#####", "##.##", "#####", "#####");
        g('9', "#####", "#####", "##.##", "#####", "#####", "...##", "#####", "#####");
        g('A', "#####", "#####", "##.##", "##.##", "#####", "#####", "##.##", "##.##");
        g('B', "####.", "#####", "##.##", "####.", "#####", "##.##", "#####", "####.");
        g('C', "#####", "#####", "##...", "##...", "##...", "##...", "#####", "#####");
        g('D', "####.", "#####", "##.##", "##.##", "##.##", "##.##", "#####", "####.");
        g('E', "#####", "#####", "##...", "####.", "####.", "##...", "#####", "#####");
        g('F', "#####", "#####", "##...", "####.", "####.", "##...", "##...", "##...");
        g('G', "#####", "#####", "##...", "##...", "##.##", "##.##", "#####", "#####");
        g('H', "##.##", "##.##", "##.##", "#####", "#####", "##.##", "##.##", "##.##");
        g('I', "##", "##", "##", "##", "##", "##", "##", "##");
        g('J', "...##", "...##", "...##", "...##", "##.##", "##.##", "#####", "#####");
        g('K', "##.##", "##.##", "##.##", "####.", "####.", "##.##", "##.##", "##.##");
        g('L', "##..", "##..", "##..", "##..", "##..", "##..", "####", "####");
        g('M', "##...##", "###.###", "#######", "#######", "##.#.##", "##...##", "##...##", "##...##");
        g('N', "##..##", "###.##", "###.##", "######", "######", "##.###", "##.###", "##..##");
        g('O', "#####", "#####", "##.##", "##.##", "##.##", "##.##", "#####", "#####");
        g('P', "#####", "#####", "##.##", "##.##", "#####", "#####", "##...", "##...");
        g('Q', "#####.", "#####.", "##.##.", "##.##.", "##.##.", "##.##.", "######", "######");
        g('R', "####.", "#####", "##.##", "##.##", "####.", "#####", "##.##", "##.##");
        g('S', "#####", "#####", "##...", "#####", "#####", "...##", "#####", "#####");
        g('T', "######", "######", "..##..", "..##..", "..##..", "..##..", "..##..", "..##..");
        g('U', "##.##", "##.##", "##.##", "##.##", "##.##", "##.##", "#####", "#####");
        g('V', "##..##", "##..##", "##..##", "##..##", "##..##", "######", ".####.", "..##..");
        g('W', "##...##", "##...##", "##...##", "##.#.##", "#######", "#######", "###.###", "##...##");
        g('X', "##.##", "##.##", "#####", ".###.", ".###.", "#####", "##.##", "##.##");
        g('Y', "##..##", "##..##", "##..##", "######", ".####.", "..##..", "..##..", "..##..");
        g('Z', "#####", "#####", "...##", "..###", "###..", "##...", "#####", "#####");
        g('a', ".....", ".....", ".###.", "...##", ".####", "##.##", ".####");
        g('b', "##...", "##...", "####.", "##.##", "##.##", "##.##", "####.");
        g('c', ".....", ".....", ".####", "##...", "##...", "##...", ".####");
        g('d', "...##", "...##", ".####", "##.##", "##.##", "##.##", ".####");
        g('e', ".....", ".....", ".###.", "##.##", "#####", "##...", ".####");
        g('f', ".###", "##..", "####", "##..", "##..", "##..", "##..");
        g('g', ".....", ".....", ".####", "##.##", "##.##", "##.##", ".####", "...##", "####.");
        g('h', "##...", "##...", "####.", "##.##", "##.##", "##.##", "##.##");
        g('i', "##", "..", "##", "##", "##", "##", "##");
        g('j', ".##", "...", ".##", ".##", ".##", ".##", ".##", ".##", "##.");
        g('k', "##...", "##...", "##.##", "####.", "###..", "####.", "##.##");
        g('l', "##", "##", "##", "##", "##", "##", "##");
        g('m', "........", "........", "#######.", "##.##.##", "##.##.##", "##.##.##", "##.##.##");
        g('n', ".....", ".....", "####.", "##.##", "##.##", "##.##", "##.##");
        g('o', ".....", ".....", ".###.", "##.##", "##.##", "##.##", ".###.");
        g('p', ".....", ".....", "####.", "##.##", "##.##", "##.##", "####.", "##...", "##...");
        g('q', ".....", ".....", ".####", "##.##", "##.##", "##.##", ".####", "...##", "...##");
        g('r', "....", "....", "####", "##..", "##..", "##..", "##..");
        g('s', ".....", ".....", ".####", "##...", ".###.", "...##", "####.");
        g('t', "....", "##..", "####", "##..", "##..", "##..", ".###");
        g('u', ".....", ".....", "##.##", "##.##", "##.##", "##.##", ".####");
        g('v', ".....", ".....", "##.##", "##.##", "##.##", ".###.", "..#..");
        g('w', "........", "........", "##....##", "##.##.##", "##.##.##", "########", ".##..##.");
        g('x', ".....", ".....", "##.##", ".###.", "..#..", ".###.", "##.##");
        g('y', ".....", ".....", "##.##", "##.##", "##.##", "##.##", ".####", "...##", "####.");
        g('z', ".....", ".....", "#####", "...##", ".###.", "##...", "#####");
        g('\u0131', "..", "..", "##", "##", "##", "##", "##");
        g('.', "..", "..", "..", "..", "..", "##", "##");
        g(',', "..", "..", "..", "..", "..", "##", "##", ".#", "#.");
        g(':', "..", "##", "##", "..", "##", "##", "..");
        g('!', "##", "##", "##", "##", "..", "##", "##");
        g('?', "####.", "#####", "...##", ".###.", ".....", ".##..", ".##..");
        g('-', "....", "....", "####", "####", "....", "....", "....");
        g('+', "......", "..##..", "..##..", "######", "######", "..##..", "..##..");
        g('/', "...##", "...##", "..##.", "..##.", ".##..", "##...", "##...");
        g('%', "##..##", "##.##.", "...##.", "..##..", ".##...", ".##.##", "##..##");
        g('$', "..#..", ".####", "##...", ".###.", "...##", "####.", "..#..");
        g('#', ".#.#.", "#####", ".#.#.", ".#.#.", "#####", ".#.#.", ".....");
        g('&', ".##..", "#..#.", ".##..", ".##.#", "#..#.", "#..#.", ".##.#");
        g('(', ".##", "##.", "##.", "##.", "##.", "##.", ".##");
        g(')', "##.", ".##", ".##", ".##", ".##", ".##", "##.");
        g('[', "###", "##.", "##.", "##.", "##.", "##.", "###");
        g(']', "###", ".##", ".##", ".##", ".##", ".##", "###");
        g('<', "...##", "..##.", ".##..", "##...", ".##..", "..##.", "...##");
        g('>', "##...", ".##..", "..##.", "...##", "..##.", ".##..", "##...");
        g('\'', "##", "##", ".#", "..", "..", "..", "..");
        g('"', "##.##", "##.##", ".#..#", ".....", ".....", ".....", ".....");
        g('=', "....", "####", "####", "....", "####", "####", "....");
        g('*', "#.#.#", ".###.", "#####", ".###.", "#.#.#", ".....", ".....");
        g('_', ".....", ".....", ".....", ".....", ".....", "#####", "#####");
        g('|', "##", "##", "##", "##", "##", "##", "##");
        g('\u00b7', "..", "..", "##", "##", "..", "..", "..");
        g('\u2192', "...#...", "...##..", "######.", "#######", "######.", "...##..", "...#...");
        g('\u2190', "...#...", "..##...", ".######", "#######", ".######", "..##...", "...#...");
        g('\u2714', "......#", ".....##", "....##.", "##.##..", "####...", ".##....", ".......");
        g('\u2026', "........", "........", "........", "........", "........", "##.##.##", "##.##.##");
        g('\u221e', ".......", ".##.##.", "#######", "#..#..#", "#######", ".##.##.", ".......");
        g('\u00d7', ".....", ".....", "##.##", ".###.", ".###.", "##.##", ".....");
        g('\u00ba', "###", "#.#", "###", "...", "###", "...", "...");
        g('\u00aa', "###", "#.#", "#.#", "###", "...", "###", "...");
        accents("\u00c1\u00c9\u00cd\u00d3\u00da", "AEIOU", 0, "..##", ".##.");
        accents("\u00c0\u00c8\u00cc\u00d2\u00d9", "AEIOU", 0, "##..", ".##.");
        accents("\u00c2\u00ca\u00ce\u00d4\u00db", "AEIOU", 0, ".##.", "#..#");
        accents("\u00c3\u00d5\u00d1", "AON", 0, ".#.#", "#.#.");
        accents("\u00dc", "U", 0, "#..#", "#..#");
        accents("\u00e1\u00e9\u00ed\u00f3\u00fa", "ae\u0131ou", 3, "..##", ".##.");
        accents("\u00e0\u00e8\u00ec\u00f2\u00f9", "ae\u0131ou", 3, "##..", ".##.");
        accents("\u00e2\u00ea\u00ee\u00f4\u00fb", "ae\u0131ou", 3, ".##.", "#..#");
        accents("\u00e3\u00f5\u00f1", "aon", 3, ".#.#", "#.#.");
        accents("\u00fc", "u", 3, "#..#", "#..#");
        g('\u00e7', ".....", ".....", ".####", "##...", "##...", "##...", ".####", "..##.", ".##..");
        g('\u00c7', "#####", "#####", "##...", "##...", "##...", "##...", "#####", "#####", "..##.", ".##..");
    }

    private DisplayFont() {
    }

    /** As minúsculas e os símbolos têm 7 linhas (mais as que descem): assentam na mesma linha das maiúsculas, que têm 8. */
    private static void g(final char character, final String... drawn) {
        final boolean full = Character.isUpperCase(character) || character >= '0' && character <= '9';
        final String[] rows = new String[drawn.length + (full ? 0 : 1)];
        rows[0] = ".".repeat(drawn[0].length());
        System.arraycopy(drawn, 0, rows, full ? 0 : 1, drawn.length);
        put(character, rows, null, 0);
    }

    private static void put(final int character, final String[] rows, final String @Nullable [] accent, final int accentTop) {
        final String[] cell = new String[CELL_HEIGHT];
        final int width = rows[0].length();
        final String empty = ".".repeat(width);
        for (int i = 0; i < CELL_HEIGHT; i++) {
            final int row = i - ABOVE;
            cell[i] = row >= 0 && row < rows.length ? rows[row] : empty;
        }
        if (accent != null) {
            // Centrado por cima da letra; numa letra mais estreita (I) usa só a largura que há.
            for (int i = 0; i < accent.length; i++) {
                final StringBuilder line = new StringBuilder(empty);
                final int left = Math.floorDiv(width - accent[i].length(), 2);
                for (int x = 0; x < accent[i].length(); x++) {
                    if (left + x >= 0 && left + x < width) {
                        line.setCharAt(left + x, accent[i].charAt(x));
                    }
                }
                cell[accentTop + i] = line.toString();
            }
        }
        GLYPHS.put(character, cell);
        ORDER.add(character);
    }

    private static void accents(final String characters, final String bases, final int top, final String... accent) {
        for (int i = 0; i < characters.length(); i++) {
            final String[] base = cell(bases.charAt(i));
            final String[] rows = new String[8];
            System.arraycopy(base, ABOVE, rows, 0, 8);
            put(characters.charAt(i), rows, accent, top);
        }
    }

    private static String[] cell(final int character) {
        return java.util.Objects.requireNonNull(GLYPHS.get(character));
    }

    public static boolean is(final @Nullable Key font) {
        return SMALL.equals(font) || LARGE.equals(font);
    }

    public static boolean supports(final String text) {
        return text.codePoints().allMatch(cp -> cp == ' ' || GLYPHS.containsKey(cp));
    }

    /** Avanço do cursor: largura + 1 px (pequena) ou 2 × largura + 1 px (grande: as letras ficam mais juntas). */
    public static int advance(final Key font, final int codepoint) {
        final int scale = LARGE.equals(font) ? 2 : 1;
        if (codepoint == ' ') {
            return SPACE * scale;
        }
        final String[] rows = GLYPHS.get(codepoint);
        return (rows == null ? 5 : rows[0].length()) * scale + 1;
    }

    /** Altura do topo das maiúsculas até ao fim da cedilha. */
    public static int height(final @Nullable Key font) {
        return (CELL_HEIGHT - ABOVE) * (LARGE.equals(font) ? 2 : 1);
    }

    /** Fonte já deslocada {@code dy} px para baixo. */
    public static Key shifted(final Key font, final int dy) {
        return Key.key("canvas", (LARGE.equals(font) ? "e" : "d") + dy);
    }

    /** O texto na letra grossa; se tiver algum carácter que ela não tem, a letra do jogo a negrito. */
    public static Component text(final String text, final @Nullable TextColor color) {
        final Component out = supports(text)
            ? Component.text(text).font(SMALL).decoration(TextDecoration.BOLD, false)
            : Component.text(text).decoration(TextDecoration.BOLD, true);
        return color == null ? out : out.color(color);
    }

    /** Filas de caracteres da imagem, já com as minúsculas: linhas de {@link #COLUMNS}, primeiro as maiúsculas. */
    public static List<String> rows() {
        final List<String> rows = new ArrayList<>();
        for (int i = 0; i < ORDER.size(); i += COLUMNS) {
            final StringBuilder row = new StringBuilder();
            for (int k = 0; k < COLUMNS; k++) {
                row.appendCodePoint(i + k < ORDER.size() ? ORDER.get(i + k) : 0);
            }
            rows.add(row.toString());
        }
        return rows;
    }

    /** A imagem das letras (branca). */
    public static BufferedImage image(final boolean large) {
        final int scale = large ? 2 : 1;
        // A letra mais larga tem 8 px; a célula grande leva mais 2 colunas para o espaço entre letras.
        final int cellWidth = cellWidth(large);
        final BufferedImage image = new BufferedImage(cellWidth * COLUMNS, CELL_HEIGHT * scale * rows().size(),
            BufferedImage.TYPE_INT_ARGB);
        for (int i = 0; i < ORDER.size(); i++) {
            final String[] cell = cell(ORDER.get(i));
            final int left = i % COLUMNS * cellWidth;
            final int top = i / COLUMNS * CELL_HEIGHT * scale;
            for (int y = 0; y < CELL_HEIGHT * scale; y++) {
                for (int x = 0; x < cell[0].length() * scale; x++) {
                    if (cell[y / scale].charAt(x / scale) == '#') {
                        image.setRGB(left + x, top + y, 0xFFFFFFFF);
                    }
                }
            }
            // O jogo mede a letra pela última coluna com píxeis: um píxel invisível (alfa 1) fixa essa largura.
            final int last = cell[0].length() * scale - 1;
            if (image.getRGB(left + last, top) == 0) {
                image.setRGB(left + last, top, 0x01FFFFFF);
            }
        }
        return image;
    }

    public static int cellWidth(final boolean large) {
        return large ? CELL_WIDTH * 2 + 2 : CELL_WIDTH;
    }
}
