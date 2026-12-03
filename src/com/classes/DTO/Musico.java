package com.classes.DTO;

import java.util.ArrayList;
import java.util.List;

/** DTO - Músico: toca 1..* instrumentos e pode participar de 0..* bandas. */
public class Musico {

    private int codigo;
    private String nome;
    private List<Instrumento> instrumentos = new ArrayList<>();
    private List<Banda> bandas = new ArrayList<>();

    public Musico() {
    }

    public Musico(int codigo) {
        setCodigo(codigo);
    }

    public Musico(String nome) {
        setNome(nome);
    }

    public Musico(int codigo, String nome) {
        setCodigo(codigo);
        setNome(nome);
    }

    // ---------- comportamento previsto no diagrama de classes ----------

    public void adicionarInstrumento(Instrumento instrumento) {
        if (instrumento != null && !instrumentos.contains(instrumento)) {
            instrumentos.add(instrumento);
        }
    }

    public List<Instrumento> listarInstrumentos() {
        return new ArrayList<>(instrumentos);
    }

    public List<Banda> listarBandas() {
        return new ArrayList<>(bandas);
    }

    /** Responde "participa de mais de uma banda?" (requisito do sistema). */
    public boolean participaDeMaisDeUmaBanda() {
        return bandas.size() > 1;
    }

    // ---------- lado inverso da agregação Banda <>-- Músico ----------

    /** Chamado por {@link Banda#adicionarMembro(Musico)} para manter os dois lados coerentes. */
    void vincularBanda(Banda banda) {
        if (banda != null && !bandas.contains(banda)) {
            bandas.add(banda);
        }
    }

    void desvincularBanda(Banda banda) {
        bandas.remove(banda);
    }

    // ---------- getters / setters ----------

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

    public List<Instrumento> getInstrumentos() {
        return instrumentos;
    }

    public void setInstrumentos(List<Instrumento> instrumentos) {
        this.instrumentos = instrumentos == null ? new ArrayList<>() : new ArrayList<>(instrumentos);
    }

    public List<Banda> getBandas() {
        return bandas;
    }

    public void setBandas(List<Banda> bandas) {
        this.bandas = bandas == null ? new ArrayList<>() : new ArrayList<>(bandas);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Musico)) {
            return false;
        }
        Musico outro = (Musico) obj;
        return codigo != 0 && codigo == outro.codigo;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(codigo);
    }

    @Override
    public String toString() {
        return "Musico [codigo=" + codigo + ", nome=" + nome + "]";
    }
}
