package com.classes.View;

import java.util.List;

import com.classes.DTO.ItemRelatorio;

/** Gráfico de barras horizontal em texto, para os relatórios no console. */
final class Grafico {

    private static final int LARGURA_MAXIMA = 36;

    private Grafico() {
    }

    static void barras(List<ItemRelatorio> itens) {
        int maximo = 0;
        int larguraRotulo = 10;
        for (ItemRelatorio item : itens) {
            maximo = Math.max(maximo, item.getValor());
            larguraRotulo = Math.max(larguraRotulo, item.getRotulo().length());
        }
        larguraRotulo = Math.min(larguraRotulo, 30);
        for (ItemRelatorio item : itens) {
            int tamanho = maximo == 0 ? 0 : (int) Math.round((double) item.getValor() / maximo * LARGURA_MAXIMA);
            if (item.getValor() > 0 && tamanho == 0) {
                tamanho = 1; // valor pequeno continua visível
            }
            String rotulo = item.getRotulo();
            if (rotulo.length() > larguraRotulo) {
                rotulo = rotulo.substring(0, larguraRotulo - 1) + "…";
            }
            System.out.printf("  %-" + larguraRotulo + "s | %s %d%n", rotulo, "#".repeat(tamanho), item.getValor());
        }
    }
}
