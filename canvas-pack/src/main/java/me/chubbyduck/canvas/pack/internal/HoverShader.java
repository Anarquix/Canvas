package me.chubbyduck.canvas.pack.internal;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import me.chubbyduck.canvas.core.dialog.HoverFrame;
import org.jspecify.annotations.NullMarked;

/**
 * Anarquix: o realce ao passar o rato. O jogo não muda o texto de um diálogo com o rato, só mostra a dica. Por isso a
 * dica leva um carácter invisível ({@link HoverFrame}) e estes shaders do texto, quando o reconhecem, desenham-no como
 * uma moldura clara por cima da zona do ecrã que ele diz (um cartão, um botão). Num cliente sem shader desta lista o
 * carácter não se vê e fica só a dica.
 *
 * <p>Os shaders fazem o mesmo que os do jogo para todo o outro texto; há uma variante por versão porque o jogo mudou
 * os nomes e as entradas deles.
 */
@NullMarked
public final class HoverShader {

    /** Um par de shaders para os formatos de pack {@code min}..{@code max}. */
    public record Variant(int minFormat, int maxFormat, String directory, String name, String vertex, String fragment) {
    }

    private HoverShader() {
    }

    /** A imagem dos caracteres: cada célula de 4x4 tem uma cor só, que diz ao shader a largura e parte da altura. */
    public static BufferedImage image() {
        final int side = HoverFrame.CELL;
        final BufferedImage image = new BufferedImage(HoverFrame.COLUMNS * side, HoverFrame.COUNT / HoverFrame.COLUMNS * side,
            BufferedImage.TYPE_INT_ARGB);
        for (int i = 0; i < HoverFrame.COUNT; i++) {
            final int argb = HoverFrame.MARK_ALPHA << 24 | (i >> 8) << 16 | (i & 0xFF) << 8 | HoverFrame.MARK_BLUE;
            for (int y = 0; y < side; y++) {
                for (int x = 0; x < side; x++) {
                    image.setRGB(i % HoverFrame.COLUMNS * side + x, i / HoverFrame.COLUMNS * side + y, argb);
                }
            }
        }
        return image;
    }

    public static List<String> rows() {
        final List<String> rows = new ArrayList<>();
        for (int i = 0; i < HoverFrame.COUNT; i += HoverFrame.COLUMNS) {
            final StringBuilder row = new StringBuilder();
            for (int k = 0; k < HoverFrame.COLUMNS; k++) {
                row.appendCodePoint(HoverFrame.FIRST + i + k);
            }
            rows.add(row.toString());
        }
        return rows;
    }

    // ------------------------------------------------------------------ vértices

    /** Se o vértice é do carácter do realce (na sombra, que leva os 32 bits da cor), põe-no no canto da zona. */
    private static final String FIND = """
        bool hoverCorner(sampler2D atlas, vec2 uv, vec2 side, out vec3 data) {
            vec4 c = textureLod(atlas, uv + side / vec2(textureSize(atlas, 0)), 0.0);
            ivec4 v = ivec4(round(c * 255.0));
            data = vec3(v.rgb);
            return v.a == %d && v.b == %d;
        }

        vec4 hoverPlace(vec4 normal) {
            hoverRect = vec4(0.0);
            int alpha = int(round(Color.a * 255.0));
            if (alpha < 128 || alpha == 255) {
                return normal;
            }
            vec3 data;
            vec2 corner;
            if (hoverCorner(Sampler0, UV0, vec2(1.0, 1.0), data)) {
                corner = vec2(0.0, 0.0);
            } else if (hoverCorner(Sampler0, UV0, vec2(1.0, -1.0), data)) {
                corner = vec2(0.0, 1.0);
            } else if (hoverCorner(Sampler0, UV0, vec2(-1.0, -1.0), data)) {
                corner = vec2(1.0, 1.0);
            } else if (hoverCorner(Sampler0, UV0, vec2(-1.0, 1.0), data)) {
                corner = vec2(1.0, 0.0);
            } else {
                return normal;
            }
            int glyph = int(data.r) * 256 + int(data.g);
            int bits = int(round(Color.r * 255.0)) * 65536 + int(round(Color.g * 255.0)) * 256 + int(round(Color.b * 255.0));
            vec2 size = vec2(float(glyph / 8), float((glyph %% 8) * 32 + bits %% 32));
            vec2 from = vec2(float(bits / 16384) - 512.0, float((bits / 32) %% 512));
            if (alpha == %d) {
                // a caixa da dica: à volta do sítio onde o carácter está (a sombra vai 1 px ao lado, a letra 3 abaixo)
                hoverRect = vec4(corner * size, size.x, -size.y);
                vec2 box = Position.xy - corner * %d.0 - vec2(4.0, 7.0) + corner * size;
                return ProjMat * ModelViewMat * vec4(box, Position.z, 1.0);
            }
            vec2 gui = vec2(2.0 / ProjMat[0][0], 2.0 / abs(ProjMat[1][1]));
            // Com barra de deslocamento não se sabe onde está o ecrã: não se desenha.
            if (float((alpha - 128) * 4) > gui.y - %d.0) {
                return vec4(2.0, 2.0, 2.0, 1.0);
            }
            hoverRect = vec4(corner * size, size);
            vec2 at = vec2(floor(gui.x / 2.0), %d.0) + from + corner * size;
            return ProjMat * ModelViewMat * vec4(at, Position.z, 1.0);
        }

        """.formatted(HoverFrame.MARK_ALPHA, HoverFrame.MARK_BLUE, HoverFrame.BOX, HoverFrame.CELL, HoverFrame.TOP + HoverFrame.BOTTOM, HoverFrame.TOP);

    private static String legacyVertex(final boolean lightmap) {
        return "#version 330\n\n"
            + "#moj_import <minecraft:fog.glsl>\n"
            + (lightmap ? "#moj_import <minecraft:sample_lightmap.glsl>\n" : "")
            + "#moj_import <minecraft:dynamictransforms.glsl>\n"
            + "#moj_import <minecraft:projection.glsl>\n\n"
            + "in vec3 Position;\nin vec4 Color;\nin vec2 UV0;\nin ivec2 UV2;\n\n"
            + "uniform sampler2D Sampler0;\nuniform sampler2D Sampler2;\n\n"
            + "out float sphericalVertexDistance;\nout float cylindricalVertexDistance;\nout vec4 vertexColor;\n"
            + "out vec2 texCoord0;\nout vec4 hoverRect;\n\n"
            + FIND
            + "void main() {\n"
            + "    gl_Position = hoverPlace(ProjMat * ModelViewMat * vec4(Position, 1.0));\n"
            + "    sphericalVertexDistance = fog_spherical_distance(Position);\n"
            + "    cylindricalVertexDistance = fog_cylindrical_distance(Position);\n"
            + "    vertexColor = Color * " + (lightmap ? "sample_lightmap(Sampler2, UV2)" : "texelFetch(Sampler2, UV2 / 16, 0)") + ";\n"
            + "    texCoord0 = UV0;\n"
            + "}\n";
    }

    private static String vertex(final boolean locations, final String lit) {
        final String include = locations ? "#include" : "#moj_import";
        return header(locations)
            + "#if " + lit + "\n" + include + " <minecraft:fog.glsl>\n" + include + " <minecraft:sample_lightmap.glsl>\n#endif\n"
            + include + " <minecraft:dynamictransforms.glsl>\n" + include + " <minecraft:projection.glsl>\n\n"
            + at(locations, 0) + "in vec3 Position;\n" + at(locations, 1) + "in vec4 Color;\n" + at(locations, 2) + "in vec2 UV0;\n"
            + "uniform sampler2D Sampler0;\n"
            + "#if " + lit + "\n" + at(locations, 3) + "in ivec2 UV2;\nuniform sampler2D Sampler2;\n"
            + at(locations, 0) + "out float sphericalVertexDistance;\n" + at(locations, 1) + "out float cylindricalVertexDistance;\n#endif\n"
            + at(locations, 2) + "out vec4 vertexColor;\n" + at(locations, 3) + "out vec2 texCoord0;\n"
            + at(locations, 4) + "out vec4 hoverRect;\n\n"
            + FIND
            + "void main() {\n"
            + "    gl_Position = hoverPlace(ProjMat * ModelViewMat * vec4(Position, 1.0));\n"
            + "    vertexColor = Color;\n"
            + "#if " + lit + "\n"
            + "    sphericalVertexDistance = fog_spherical_distance(Position);\n"
            + "    cylindricalVertexDistance = fog_cylindrical_distance(Position);\n"
            + "    vertexColor *= sample_lightmap(Sampler2, UV2);\n#endif\n"
            + "    texCoord0 = UV0;\n"
            + "}\n";
    }

    // ------------------------------------------------------------------ píxeis

    /** A moldura: contorno claro de 1 px e um véu claro por dentro. */
    private static final String FRAME = """
        vec4 hoverColor() {
            if (hoverRect.w < 0.0) {
                vec2 box = vec2(hoverRect.z, -hoverRect.w);
                if (hoverRect.y < 1.0) {
                    return vec4(0.357, 0.753, 0.275, 1.0);
                }
                vec2 side = min(hoverRect.xy, box - hoverRect.xy);
                return min(side.x, side.y) < 1.0 ? vec4(0.29, 0.29, 0.29, 1.0) : vec4(0.086, 0.09, 0.098, 1.0);
            }
            vec2 edge = min(hoverRect.xy, hoverRect.zw - hoverRect.xy);
            return min(edge.x, edge.y) < 1.0 ? vec4(1.0, 1.0, 1.0, 0.92) : vec4(1.0, 1.0, 1.0, 0.10);
        }

        """;

    private static String legacyFragment() {
        return "#version 330\n\n#moj_import <minecraft:fog.glsl>\n#moj_import <minecraft:dynamictransforms.glsl>\n\n"
            + "uniform sampler2D Sampler0;\n\n"
            + "in float sphericalVertexDistance;\nin float cylindricalVertexDistance;\nin vec4 vertexColor;\nin vec2 texCoord0;\n"
            + "in vec4 hoverRect;\n\nout vec4 fragColor;\n\n"
            + FRAME
            + "void main() {\n"
            + "    if (hoverRect.z > 0.5) {\n        fragColor = hoverColor();\n        return;\n    }\n"
            + "    vec4 color = texture(Sampler0, texCoord0) * vertexColor * ColorModulator;\n"
            + "    if (color.a < 0.1) {\n        discard;\n    }\n"
            + "    fragColor = " + fog("color") + ";\n"
            + "}\n";
    }

    private static String fragment(final boolean locations, final String lit) {
        final String include = locations ? "#include" : "#moj_import";
        final StringBuilder s = new StringBuilder(header(locations))
            .append("#if ").append(lit).append('\n').append(include).append(" <minecraft:fog.glsl>\n#endif\n")
            .append(include).append(" <minecraft:dynamictransforms.glsl>\n");
        if (locations) {
            s.append("#include <minecraft:oit.glsl>\n");
        }
        s.append("\nuniform sampler2D Sampler0;\n\n#if ").append(lit).append('\n')
            .append(at(locations, 0)).append("in float sphericalVertexDistance;\n")
            .append(at(locations, 1)).append("in float cylindricalVertexDistance;\n#endif\n")
            .append(at(locations, 2)).append("in vec4 vertexColor;\n").append(at(locations, 3)).append("in vec2 texCoord0;\n")
            .append(at(locations, 4)).append("in vec4 hoverRect;\n\n");
        s.append(locations ? "#ifndef OIT_ALPHA_ONLY\nlayout(location = 0) out vec4 fragColor;\n#endif\n\n" : "out vec4 fragColor;\n\n");
        s.append(FRAME).append("void main() {\n    if (hoverRect.z > 0.5) {\n")
            .append(locations ? "#ifndef OIT_ALPHA_ONLY\n" : "").append("        fragColor = hoverColor();\n")
            .append(locations ? "#endif\n" : "").append("        return;\n    }\n")
            .append("    vec4 color = texture(Sampler0, texCoord0);\n#ifdef IS_GRAYSCALE\n    color = color.rrrr;\n#endif\n")
            .append("    color *= vertexColor * ColorModulator;\n")
            .append("    if (color.a < 0.1) {\n        discard;\n    }\n");
        if (locations) {
            s.append("#ifdef OIT_ALPHA_ONLY\n    executeAlphaOnlyPhase(gl_FragCoord.z, color.a);\n#else\n")
                .append("#if ").append(lit).append("\n    color = ").append(fog("color")).append(";\n#endif\n")
                .append("#ifdef OIT_ACCUMULATE\n    color = sampleColorForAccumulation(color);\n#endif\n")
                .append("    fragColor = color;\n#endif\n");
        } else {
            s.append("#if ").append(lit).append("\n    color = ").append(fog("color")).append(";\n#endif\n    fragColor = color;\n");
        }
        return s.append("}\n").toString();
    }

    private static String fog(final String color) {
        return "apply_fog(" + color + ", sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, "
            + "FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor)";
    }

    private static String header(final boolean locations) {
        return "#version 330\n" + (locations ? "#extension GL_ARB_separate_shader_objects : require\n" : "") + "\n";
    }

    private static String at(final boolean locations, final int location) {
        return locations ? "layout(location = " + location + ") " : "";
    }

    /** No fim: usa os textos de cima, que têm de estar prontos primeiro. */
    public static final List<Variant> VARIANTS = List.of(
        new Variant(69, 75, "canvas_hover_69", "rendertype_text", legacyVertex(false), legacyFragment()),
        new Variant(84, 84, "canvas_hover_84", "rendertype_text", legacyVertex(true), legacyFragment()),
        new Variant(88, 88, "canvas_hover_88", "text", vertex(false, "!defined(IS_GUI) && !defined(IS_SEE_THROUGH)"),
            fragment(false, "!defined(IS_GUI) && !defined(IS_SEE_THROUGH)")),
        new Variant(97, 97, "canvas_hover_97", "text", vertex(true, "!defined(IS_GUI) && !defined(IS_SEE_THROUGH)"),
            fragment(true, "!defined(IS_GUI) && !defined(IS_SEE_THROUGH)")),
        new Variant(104, 104, "canvas_hover_104", "text", vertex(true, "defined(AFFECTED_BY_FOG_AND_LIGHT)"),
            fragment(true, "defined(AFFECTED_BY_FOG_AND_LIGHT)"))
    );
}
