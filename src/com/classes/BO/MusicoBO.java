package com.classes.BO;

import java.util.ArrayList;
import java.util.List;

import com.classes.DAO.BandaDAO;
import com.classes.DAO.InstrumentoDAO;
import com.classes.DAO.MusicoDAO;
import com.classes.DTO.Banda;
import com.classes.DTO.Instrumento;
import com.classes.DTO.Musico;
import com.classes.Excecao.NegocioException;
import com.classes.Util.Validacao;

public class MusicoBO {

    private final MusicoDAO musicoDAO = new MusicoDAO();
    private final InstrumentoDAO instrumentoDAO = new InstrumentoDAO();
    private final BandaDAO bandaDAO = new BandaDAO();

    /** Regra do diagrama: um músico toca 1..* instrumentos. */
    public boolean inserir(Musico musico) throws NegocioException {
        musico.setNome(Validacao.nomeSemNumeros(musico.getNome(), "Nome do músico", 100));
        if (musico.getInstrumentos().isEmpty()) {
            throw new NegocioException("O músico precisa tocar pelo menos um instrumento.");
        }
        for (Instrumento instrumento : musico.getInstrumentos()) {
            if (instrumentoDAO.procurarPorCodigo(instrumento) == null) {
                throw new NegocioException("Instrumento inexistente: código " + instrumento.getCodigo() + ".");
            }
        }
        return musicoDAO.inserir(musico);
    }

    public boolean alterar(Musico musico) throws NegocioException {
        musico.setNome(Validacao.nomeSemNumeros(musico.getNome(), "Nome do músico", 100));
        return musicoDAO.alterar(musico);
    }

    public boolean excluir(Musico musico) throws NegocioException {
        // não deixa uma banda sem integrantes (regra 1..*)
        for (Banda banda : Validacao.consultaOk(musicoDAO.listarBandas(musico.getCodigo()))) {
            List<Musico> membros = Validacao.consultaOk(bandaDAO.listarMembros(banda.getCodigo()));
            if (membros.size() <= 1) {
                throw new NegocioException("Este músico é o único integrante da banda \""
                        + banda.getNome() + "\". Inclua outro integrante ou exclua a banda antes.");
            }
        }
        return musicoDAO.excluir(musico);
    }

    /** Devolve o músico completo (instrumentos + bandas) ou null. */
    public Musico procurarPorCodigo(Musico musico) throws NegocioException {
        Musico obj = musicoDAO.procurarPorCodigo(musico);
        if (obj == null) {
            return null;
        }
        carregar(obj);
        return obj;
    }

    public List<Musico> pesquisarTodos() throws NegocioException {
        List<Musico> lista = Validacao.consultaOk(musicoDAO.pesquisarTodos());
        for (Musico musico : lista) {
            carregar(musico);
        }
        return lista;
    }

    public List<Musico> pesquisarPorNome(String trecho) throws NegocioException {
        List<Musico> lista = Validacao.consultaOk(musicoDAO.pesquisarPorNome(trecho == null ? "" : trecho.trim()));
        for (Musico musico : lista) {
            carregar(musico);
        }
        return lista;
    }

    /** Requisito do sistema: quais músicos participam de mais de uma banda. */
    public List<Musico> pesquisarEmVariasBandas() throws NegocioException {
        List<Musico> resultado = new ArrayList<Musico>();
        for (Musico musico : pesquisarTodos()) {
            if (musico.participaDeMaisDeUmaBanda()) {
                resultado.add(musico);
            }
        }
        return resultado;
    }

    public boolean adicionarInstrumento(Musico musico, Instrumento instrumento) throws NegocioException {
        if (instrumentoDAO.procurarPorCodigo(instrumento) == null) {
            throw new NegocioException("Instrumento inexistente.");
        }
        if (musicoDAO.possuiInstrumento(musico, instrumento)) {
            throw new NegocioException("O músico já toca esse instrumento.");
        }
        return musicoDAO.adicionarInstrumento(musico, instrumento);
    }

    public boolean removerInstrumento(Musico musico, Instrumento instrumento) throws NegocioException {
        List<Instrumento> atuais = Validacao.consultaOk(musicoDAO.listarInstrumentos(musico.getCodigo()));
        if (atuais.size() <= 1) {
            throw new NegocioException("O músico precisa manter pelo menos um instrumento.");
        }
        return musicoDAO.removerInstrumento(musico, instrumento);
    }

    private void carregar(Musico musico) throws NegocioException {
        musico.setInstrumentos(Validacao.consultaOk(musicoDAO.listarInstrumentos(musico.getCodigo())));
        musico.setBandas(Validacao.consultaOk(musicoDAO.listarBandas(musico.getCodigo())));
    }
}
