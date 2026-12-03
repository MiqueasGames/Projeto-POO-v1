package com.classes.DTO;

/** Situação de um evento na agenda. */
public enum StatusEvento {
    AGENDADO("Agendado", true),
    CANCELADO("Cancelado", false);

    private final String descricao;
    private final boolean bloqueiaData;

    StatusEvento(String descricao, boolean bloqueiaData) {
        this.descricao = descricao;
        this.bloqueiaData = bloqueiaData;
    }

    public String getDescricao() {
        return descricao;
    }

    /** Eventos cancelados liberam a data da banda. */
    public boolean bloqueiaData() {
        return bloqueiaData;
    }
}
