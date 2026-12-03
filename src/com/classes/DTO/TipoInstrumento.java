package com.classes.DTO;

/**
 * Família do instrumento (Aula 15 - Enum). Conjunto fixo de valores:
 * evita erros de digitação que ocorreriam com Strings soltas.
 */
public enum TipoInstrumento {
    CORDA("Corda"),
    PERCUSSAO("Percussão"),
    SOPRO("Sopro"),
    TECLADO("Teclado"),
    VOCAL("Vocal"),
    ELETRONICO("Eletrônico"),
    OUTRO("Outro");

    private final String descricao;

    TipoInstrumento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    /** Converte o texto gravado no banco; valores desconhecidos viram OUTRO. */
    public static TipoInstrumento doBanco(String texto) {
        try {
            return TipoInstrumento.valueOf(texto);
        } catch (IllegalArgumentException | NullPointerException e) {
            return OUTRO;
        }
    }
}
