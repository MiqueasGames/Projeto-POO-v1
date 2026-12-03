package com.classes.DTO;

import java.time.LocalDate;
import java.time.LocalTime;

import com.classes.Excecao.NegocioException;
import com.classes.Util.Datas;
import com.classes.Util.SenhaUtil;

/**
 * DTO - Estabelecimento (bar, casa de shows, pub...) que contrata bandas.
 * É o "usuário" do sistema: faz login e agenda eventos.
 */
public class Estabelecimento {

    private int codigo;
    private String nome;
    private String cidade;
    private String endereco;
    private String telefone;
    private String login;
    private String senhaHash; // nunca a senha em texto puro

    public Estabelecimento() {
    }

    public Estabelecimento(int codigo) {
        setCodigo(codigo);
    }

    public Estabelecimento(String nome, String cidade, String endereco, String login) {
        setNome(nome);
        setCidade(cidade);
        setEndereco(endereco);
        setLogin(login);
    }

    // ---------- comportamento previsto no diagrama de classes ----------

    /** Confere login e senha informados com os dados deste estabelecimento. */
    public boolean autenticar(String login, String senha) {
        return this.login != null && this.login.equalsIgnoreCase(login)
                && SenhaUtil.verificar(senha, senhaHash);
    }

    /**
     * Regra central do sistema: o estabelecimento só marca o evento se a banda
     * estiver livre na data. Requer a banda com a agenda já carregada
     * (quem garante isso é EventoBO.agendar).
     */
    public Evento agendarEvento(Banda banda, LocalDate data, LocalTime horario, String detalhes)
            throws NegocioException {
        if (banda == null) {
            throw new NegocioException("Selecione uma banda para o evento.");
        }
        if (data == null || horario == null) {
            throw new NegocioException("Informe a data e o horário do evento.");
        }
        if (data.isBefore(LocalDate.now())) {
            throw new NegocioException("Não é possível agendar eventos em datas passadas.");
        }
        if (!banda.verificarDisponibilidade(data)) {
            throw new NegocioException("A banda " + banda.getNome()
                    + " não está disponível em " + Datas.formatar(data) + ".");
        }
        Evento evento = new Evento(data, horario, detalhes, banda, this);
        banda.adicionarEvento(evento);
        return evento;
    }

    /** Gera o hash e guarda; a senha em texto puro não é mantida no objeto. */
    public void definirSenha(String senhaPlana) {
        this.senhaHash = SenhaUtil.gerarHash(senhaPlana);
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

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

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

    @Override
    public String toString() {
        return "Estabelecimento [codigo=" + codigo + ", nome=" + nome + ", cidade=" + cidade + "]";
    }
}
