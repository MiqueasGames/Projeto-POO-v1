package com.classes.DTO;

/** DTO - Instrumento musical (catálogo compartilhado entre os músicos). */
public class Instrumento {

    private int codigo;
    private String nome;
    private TipoInstrumento tipo;

    public Instrumento() {
    }

    public Instrumento(int codigo) {
        setCodigo(codigo);
    }

    public Instrumento(String nome, TipoInstrumento tipo) {
        setNome(nome);
        setTipo(tipo);
    }

    public Instrumento(int codigo, String nome, TipoInstrumento tipo) {
        setCodigo(codigo);
        setNome(nome);
        setTipo(tipo);
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public TipoInstrumento getTipo() {
        return tipo;
    }

    public void setTipo(TipoInstrumento tipo) {
        this.tipo = tipo;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Instrumento)) {
            return false;
        }
        Instrumento outro = (Instrumento) obj;
        return codigo != 0 && codigo == outro.codigo;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(codigo);
    }

    @Override
    public String toString() {
        return nome + (tipo != null ? " (" + tipo.getDescricao() + ")" : "");
    }
}
