package com.classes.BO;

import java.util.List;

import com.classes.DAO.InstrumentoDAO;
import com.classes.DTO.Instrumento;
import com.classes.Excecao.NegocioException;
import com.classes.Util.Validacao;

public class InstrumentoBO {

    private final InstrumentoDAO instrumentoDAO = new InstrumentoDAO();

    public boolean inserir(Instrumento instrumento) throws NegocioException {
        validar(instrumento);
        if (existe(instrumento)) {
            throw new NegocioException("O instrumento \"" + instrumento.getNome() + "\" já está cadastrado.");
        }
        return instrumentoDAO.inserir(instrumento);
    }

    public boolean alterar(Instrumento instrumento) throws NegocioException {
        validar(instrumento);
        Instrumento outro = instrumentoDAO.procurarPorNome(instrumento);
        if (outro != null && outro.getCodigo() != instrumento.getCodigo()) {
            throw new NegocioException("Já existe outro instrumento chamado \"" + instrumento.getNome() + "\".");
        }
        return instrumentoDAO.alterar(instrumento);
    }

    public boolean excluir(Instrumento instrumento) throws NegocioException {
        int emUso = instrumentoDAO.contarMusicos(instrumento);
        if (emUso > 0) {
            throw new NegocioException("Instrumento em uso por " + emUso
                    + " músico(s); remova-o deles antes de excluir.");
        }
        return instrumentoDAO.excluir(instrumento);
    }

    public Instrumento procurarPorCodigo(Instrumento instrumento) {
        return instrumentoDAO.procurarPorCodigo(instrumento);
    }

    public Instrumento procurarPorNome(Instrumento instrumento) {
        return instrumentoDAO.procurarPorNome(instrumento);
    }

    public boolean existe(Instrumento instrumento) {
        return instrumentoDAO.existe(instrumento);
    }

    public List<Instrumento> pesquisarTodos() throws NegocioException {
        return Validacao.consultaOk(instrumentoDAO.pesquisarTodos());
    }

    private void validar(Instrumento instrumento) throws NegocioException {
        instrumento.setNome(Validacao.nome(instrumento.getNome(), "Nome do instrumento", 60));
        if (instrumento.getTipo() == null) {
            throw new NegocioException("Informe o tipo do instrumento.");
        }
    }
}
