package com.classes.DTO;

/** DTO simples para linhas de relatório: um rótulo e um valor numérico. */
public class ItemRelatorio {

    private final String rotulo;
    private final int valor;

    public ItemRelatorio(String rotulo, int valor) {
        this.rotulo = rotulo;
        this.valor = valor;
    }

    public String getRotulo() {
        return rotulo;
    }

    public int getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return rotulo + ": " + valor;
    }
}
