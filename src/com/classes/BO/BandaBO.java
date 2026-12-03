package com.classes.BO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.classes.DAO.BandaDAO;
import com.classes.DAO.EventoDAO;
import com.classes.DAO.MusicoDAO;
import com.classes.DTO.Banda;
import com.classes.DTO.Evento;
import com.classes.DTO.Musico;
import com.classes.Excecao.NegocioException;
import com.classes.Util.SenhaUtil;
import com.classes.Util.Validacao;

public class BandaBO {

    private final BandaDAO bandaDAO = new BandaDAO();
    private final MusicoDAO musicoDAO = new MusicoDAO();
    private final EventoDAO eventoDAO = new EventoDAO();

    /** Regra do diagrama: uma banda tem 1..* músicos. Os membros já devem estar cadastrados. */
    public boolean inserir(Banda banda) throws NegocioException {
        validar(banda);
        banda.setLogin(Validacao.login(banda.getLogin()));
        if (bandaDAO.procurarPorLogin(banda.getLogin()) != null) {
            throw new NegocioException("O login \"" + banda.getLogin() + "\" já está em uso.");
        }
        if (banda.getSenhaHash() == null) {
            throw new NegocioException("Defina uma senha para a banda.");
        }
        if (banda.getMembros().isEmpty()) {
            throw new NegocioException("A banda precisa ter pelo menos um integrante.");
        }
        for (Musico membro : banda.getMembros()) {
            if (musicoDAO.procurarPorCodigo(membro) == null) {
                throw new NegocioException("Músico inexistente: código " + membro.getCodigo() + ".");
            }
        }
        if (existe(banda)) {
            throw new NegocioException("Já existe uma banda chamada \"" + banda.getNome() + "\".");
        }
        return bandaDAO.inserir(banda);
    }

    public boolean alterar(Banda banda) throws NegocioException {
        validar(banda);
        Banda outra = bandaDAO.procurarPorNome(banda);
        if (outra != null && outra.getCodigo() != banda.getCodigo()) {
            throw new NegocioException("Já existe outra banda chamada \"" + banda.getNome() + "\".");
        }
        return bandaDAO.alterar(banda);
    }

    /** Confere nome e login antes de a banda começar a informar os integrantes. */
    public void conferirDisponiveis(String nome, String login) throws NegocioException {
        if (existe(new Banda(nome))) {
            throw new NegocioException("Já existe uma banda chamada \"" + nome + "\".");
        }
        if (bandaDAO.procurarPorLogin(login) != null) {
            throw new NegocioException("O login \"" + login + "\" já está em uso.");
        }
    }

    /** Login da banda. Devolve a banda ou null (sem dizer se errou o login ou a senha). */
    public Banda autenticar(String login, String senha) {
        if (login == null || login.isBlank() || senha == null) {
            return null;
        }
        Banda banda = bandaDAO.procurarPorLogin(login.trim().toLowerCase());
        if (banda == null || !SenhaUtil.verificar(senha, banda.getSenhaHash())) {
            return null;
        }
        banda.setSenhaHash(null);
        return banda;
    }

    /** Só troca a senha quem informa a senha atual. */
    public boolean alterarSenha(Banda banda, String senhaAtual, String novaSenha) throws NegocioException {
        if (autenticar(banda.getLogin(), senhaAtual) == null) {
            throw new NegocioException("A senha atual não confere.");
        }
        Validacao.senha(novaSenha);
        banda.definirSenha(novaSenha);
        boolean ok = bandaDAO.alterarSenha(banda);
        banda.setSenhaHash(null);
        return ok;
    }

    public boolean excluir(Banda banda) throws NegocioException {
        List<Evento> eventos = Validacao.consultaOk(eventoDAO.pesquisarPorBanda(banda.getCodigo()));
        if (!eventos.isEmpty()) {
            throw new NegocioException("A banda possui " + eventos.size()
                    + " evento(s) no histórico e não pode ser excluída.");
        }
        return bandaDAO.excluir(banda);
    }

    /** Devolve a banda completa (membros com instrumentos e outras bandas + agenda) ou null. */
    public Banda procurarPorCodigo(Banda banda) throws NegocioException {
        Banda obj = bandaDAO.procurarPorCodigo(banda);
        if (obj == null) {
            return null;
        }
        carregarCompleta(obj);
        return obj;
    }

    public Banda procurarPorNome(Banda banda) throws NegocioException {
        Banda obj = bandaDAO.procurarPorNome(banda);
        if (obj == null) {
            return null;
        }
        carregarCompleta(obj);
        return obj;
    }

    public boolean existe(Banda banda) {
        return bandaDAO.existe(banda);
    }

    public List<Banda> pesquisarTodos() throws NegocioException {
        List<Banda> lista = Validacao.consultaOk(bandaDAO.pesquisarTodos());
        for (Banda banda : lista) {
            carregarCompleta(banda);
        }
        return lista;
    }

    public List<Banda> pesquisarPorGenero(String trecho) throws NegocioException {
        List<Banda> lista = Validacao.consultaOk(bandaDAO.pesquisarPorGenero(trecho == null ? "" : trecho.trim()));
        for (Banda banda : lista) {
            carregarCompleta(banda);
        }
        return lista;
    }

    // ---------- membros ----------

    public boolean adicionarMembro(Banda banda, Musico musico) throws NegocioException {
        if (musicoDAO.procurarPorCodigo(musico) == null) {
            throw new NegocioException("Músico inexistente.");
        }
        if (bandaDAO.possuiMembro(banda, musico)) {
            throw new NegocioException("Esse músico já integra a banda.");
        }
        return bandaDAO.adicionarMembro(banda, musico);
    }

    public boolean removerMembro(Banda banda, Musico musico) throws NegocioException {
        List<Musico> atuais = Validacao.consultaOk(bandaDAO.listarMembros(banda.getCodigo()));
        if (atuais.size() <= 1) {
            throw new NegocioException("A banda precisa manter pelo menos um integrante.");
        }
        return bandaDAO.removerMembro(banda, musico);
    }

    // ---------- disponibilidade (requisito central) ----------

    /** Carrega a agenda atual da banda e aplica a regra de domínio Banda.verificarDisponibilidade. */
    public boolean verificarDisponibilidade(Banda banda, LocalDate data) throws NegocioException {
        Banda completa = procurarPorCodigo(banda);
        if (completa == null) {
            throw new NegocioException("Banda não encontrada.");
        }
        return completa.verificarDisponibilidade(data);
    }

    /** Próximas datas livres, a partir de "inicio", dentro de uma janela de "dias" dias. */
    public List<LocalDate> datasLivres(Banda banda, LocalDate inicio, int dias) throws NegocioException {
        Banda completa = procurarPorCodigo(banda);
        if (completa == null) {
            throw new NegocioException("Banda não encontrada.");
        }
        List<LocalDate> livres = new ArrayList<LocalDate>();
        for (int i = 0; i < dias; i++) {
            LocalDate dia = inicio.plusDays(i);
            if (completa.verificarDisponibilidade(dia)) {
                livres.add(dia);
            }
        }
        return livres;
    }

    // ---------- internos ----------

    private void validar(Banda banda) throws NegocioException {
        banda.setNome(Validacao.nome(banda.getNome(), "Nome da banda", 80));
        banda.setGeneroMusical(Validacao.nome(banda.getGeneroMusical(), "Gênero musical", 50));
        Validacao.tempoAtividade(banda.getTempoAtividade());
        banda.setTelefone(Validacao.telefone(banda.getTelefone()));
    }

    /**
     * Monta o grafo da banda: membros (com seus instrumentos e as bandas onde tocam)
     * e a agenda de eventos. As bandas dentro de cada músico são "rasas", então
     * não há ciclo de carregamento infinito.
     */
    private void carregarCompleta(Banda banda) throws NegocioException {
        banda.setMembros(new ArrayList<Musico>());
        for (Musico membro : Validacao.consultaOk(bandaDAO.listarMembros(banda.getCodigo()))) {
            membro.setInstrumentos(Validacao.consultaOk(musicoDAO.listarInstrumentos(membro.getCodigo())));
            membro.setBandas(Validacao.consultaOk(musicoDAO.listarBandas(membro.getCodigo())));
            banda.adicionarMembro(membro);
        }
        List<Evento> agenda = Validacao.consultaOk(eventoDAO.pesquisarPorBanda(banda.getCodigo()));
        for (Evento evento : agenda) {
            evento.setBanda(banda);
        }
        banda.setAgendaEventos(agenda);
    }
}
