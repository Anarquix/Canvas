package me.chubbyduck.canvas.elements.skin;

import org.jspecify.annotations.NullMarked;

@NullMarked
public enum Variant {
    NORMAL,
    SELECTED,
    DISABLED,
    /** Anarquix: ação perigosa ou fechar (vermelho). */
    DANGER,
    /** Anarquix: botão roxo (ações especiais, ex. inscrever). */
    PURPLE,
    /** Anarquix: botão claro com texto escuro (ações secundárias, ex. assistir). */
    LIGHT,
    /** Anarquix: separador escolhido (escuro com um traço por baixo). */
    TAB_ACTIVE
}
