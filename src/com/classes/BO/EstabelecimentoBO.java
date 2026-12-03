package com.classes.BO;

import java.util.List;

import com.classes.DAO.EstabelecimentoDAO;
import com.classes.DAO.EventoDAO;
import com.classes.DTO.Estabelecimento;
import com.classes.DTO.Evento;
import com.classes.Excecao.NegocioException;
import com.classes.Util.Validacao;

public class EstabelecimentoBO {

    public static final int TAMANHO_MINIMO_SENHA = 6;

    private final EstabelecimentoDAO estabelecimentoDAO = new EstabelecimentoDAO();
    private final EventoDAO eventoDAO = new EventoDAO();

    /**
     * Cadastro de um novo estabelecimento. A senha em texto puro só passa por aqui:
     * é transformada em hash (PBKDF2 com salt) antes de chegar ao DAO.
     */
    public boolean inserir(Estabelecimento est, String senha) throws NegocioException {
        validar(est);
        est.setLogin(Validacao.login(est.getLogin()));
        Validacao.senha(senha);
        if (existe(est)) {
            throw new NegocioException("O login \"" + est.getLogin() + "\" já está em uso.");
        }
        est.definirSenha(senha);
        return estabelecimentoDAO.inserir(est);
    }

    public boolean alterar(Estabelecimento est) throws NegocioException {
        validar(est);
        return estabelecimentoDAO.alterar(est);
    }

    /** Só troca a senha quem informa a senha atual. */
    public boolean alterarSenha(Estabelecimento est, String senhaAtual, String novaSenha) throws NegocioException {
        if (autenticar(est.getLogin(), senhaAtual) == null) {
            throw new NegocioException("A senha atual não confere.");
        }
        Validacao.senha(novaSenha);
        est.definirSenha(novaSenha);
        boolean ok = estabelecimentoDAO.alterarSenha(est);
        est.setSenhaHash(null);
        return ok;
    }

    private void validar(Estabelecimento est) throws NegocioException {
        est.setNome(Validacao.nome(est.getNome(), "Nome", 100));
        est.setCidade(Validacao.nomeSemNumeros(est.getCidade(), "Cidade", 60));
        est.setEndereco(Validacao.nome(est.getEndereco(), "Endereço", 150));
        est.setTelefone(Validacao.telefone(est.getTelefone()));
    }

    public boolean excluir(Estabelecimento est) throws NegocioException {
        List<Evento> eventos = Validacao.consultaOk(eventoDAO.pesquisarPorEstabelecimento(est.getCodigo()));
        if (!eventos.isEmpty()) {
            throw new NegocioException("O estabelecimento possui eventos no histórico e não pode ser excluído.");
        }
        return estabelecimentoDAO.excluir(est);
    }

    /**
     * Tela de login. Devolve o estabelecimento autenticado ou null.
     * A mesma mensagem é usada para "login inexistente" e "senha errada" (não revela qual falhou).
     */
    public Estabelecimento autenticar(String login, String senha) {
        if (login == null || login.isBlank() || senha == null) {
            return null;
        }
        Estabelecimento filtro = new Estabelecimento();
        filtro.setLogin(login.trim().toLowerCase());
        Estabelecimento encontrado = estabelecimentoDAO.procurarPorLogin(filtro);
        if (encontrado != null && encontrado.autenticar(filtro.getLogin(), senha)) {
            encontrado.setSenhaHash(null); // o hash não precisa ficar na sessão
            return encontrado;
        }
        return null;
    }

    public Estabelecimento procurarPorCodigo(Estabelecimento est) {
        return estabelecimentoDAO.procurarPorCodigo(est);
    }

    public boolean existe(Estabelecimento est) {
        return estabelecimentoDAO.existe(est);
    }

    public List<Estabelecimento> pesquisarTodos() throws NegocioException {
        return Validacao.consultaOk(estabelecimentoDAO.pesquisarTodos());
    }
}
