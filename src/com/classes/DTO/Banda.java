package com.classes.DTO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * DTO - Banda autoral. Agrega 1..* músicos e possui uma agenda de eventos.
 * Os métodos do diagrama de classes (verificarDisponibilidade, adicionarMembro,
 * listarAgenda) operam sobre as listas já carregadas em memória; quem carrega
 * os dados do banco é a camada BO/DAO.
 */
public class Banda {

    private int codigo;
    private String nome;
    private String generoMusical;
    private int tempoAtividade; // em anos
    private String telefone;
    private String login;
    private String senhaHash; // nunca a senha em texto puro
    private List<Musico> membros = new ArrayList<>();
    private List<Evento> agendaEventos = new ArrayList<>();

    public Banda() {
    }

    public Banda(int codigo) {
        setCodigo(codigo);
    }

    public Banda(String nome) {
        setNome(nome);
    }

    public Banda(String nome, String generoMusical, int tempoAtividade) {
        setNome(nome);
        setGeneroMusical(generoMusical);
        setTempoAtividade(tempoAtividade);
    }

    public Banda(int codigo, String nome, String generoMusical, int tempoAtividade) {
        this(nome, generoMusical, tempoAtividade);
        setCodigo(codigo);
    }

    // ---------- comportamento previsto no diagrama de classes ----------

    /** A data está livre se a banda não tem evento AGENDADO nela (cancelados liberam a data). */
    public boolean verificarDisponibilidade(LocalDate data) {
        if (data == null) {
            return false;
        }
        for (Evento evento : agendaEventos) {
            if (evento.getStatus().bloqueiaData() && data.equals(evento.getData())) {
                return false;
            }
        }
        return true;
    }

    public void adicionarMembro(Musico musico) {
        if (musico == null) {
            return;
        }
        if (!membros.contains(musico)) {
            membros.add(musico);
        }
        musico.vincularBanda(this);
    }

    public void removerMembro(Musico musico) {
        if (musico == null) {
            return;
        }
        membros.remove(musico);
        musico.desvincularBanda(this);
    }

    /** Agenda em ordem cronológica (cópia: a lista interna não é exposta). */
    public List<Evento> listarAgenda() {
        List<Evento> agenda = new ArrayList<>(agendaEventos);
        agenda.sort(Comparator.comparing(Evento::getData).thenComparing(Evento::getHorario));
        return agenda;
    }

    /** Usado por {@link Estabelecimento#agendarEvento} ao criar um novo evento. */
    public void adicionarEvento(Evento evento) {
        if (evento != null) {
            agendaEventos.add(evento);
        }
    }

    /** Gera o hash e guarda; a senha em texto puro não é mantida no objeto. */
    public void definirSenha(String senhaPlana) {
        this.senhaHash = com.classes.Util.SenhaUtil.gerarHash(senhaPlana);
    }

    // ---------- getters / setters ----------

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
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

    public String getGeneroMusical() {
        return generoMusical;
    }

    public void setGeneroMusical(String generoMusical) {
        this.generoMusical = generoMusical;
    }

    public int getTempoAtividade() {
        return tempoAtividade;
    }

    public void setTempoAtividade(int tempoAtividade) {
        this.tempoAtividade = tempoAtividade;
    }

    public List<Musico> getMembros() {
        return membros;
    }

    public void setMembros(List<Musico> membros) {
        this.membros = membros == null ? new ArrayList<>() : new ArrayList<>(membros);
    }

    public List<Evento> getAgendaEventos() {
        return agendaEventos;
    }

    public void setAgendaEventos(List<Evento> agendaEventos) {
        this.agendaEventos = agendaEventos == null ? new ArrayList<>() : new ArrayList<>(agendaEventos);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Banda)) {
            return false;
        }
        Banda outra = (Banda) obj;
        return codigo != 0 && codigo == outra.codigo;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(codigo);
    }

    @Override
    public String toString() {
        return "Banda [codigo=" + codigo + ", nome=" + nome + ", genero=" + generoMusical + "]";
    }
}
