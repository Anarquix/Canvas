package me.chubbyduck.canvas.core.dialog;

import java.util.function.Consumer;
import net.kyori.adventure.audience.Audience;
import org.jspecify.annotations.NullMarked;

/** Anarquix: o que acontece em todos os cliques (som, avisos), posto pelo plugin que tem os ecrãs. */
@NullMarked
public final class CanvasHooks {

    /** Clique de uma zona que só mostra uma dica: não faz som nem acende. */
    public static final Runnable NOTHING = () -> { };

    private static volatile java.util.function.UnaryOperator<net.kyori.adventure.text.Component> buttonTip = label -> null;

    /** A dica de um botão que não tem nenhuma, a partir do rótulo ({@code null} = sem texto). */
    public static void buttonTip(final java.util.function.UnaryOperator<net.kyori.adventure.text.Component> maker) {
        buttonTip = maker;
    }

    public static net.kyori.adventure.text.@org.jspecify.annotations.Nullable Component tipFor(
        final net.kyori.adventure.text.@org.jspecify.annotations.Nullable Component label) {
        return label == null ? null : buttonTip.apply(label);
    }

    private static volatile Consumer<Audience> clicked = viewer -> { };

    private CanvasHooks() {
    }

    public static void onClick(final Consumer<Audience> listener) {
        clicked = listener;
    }

    public static void clicked(final Audience viewer) {
        clicked.accept(viewer);
    }
}
