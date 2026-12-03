package com.classes.View;

import java.util.List;

import com.classes.BO.BandaBO;
import com.classes.BO.InstrumentoBO;
import com.classes.BO.MusicoBO;
import com.classes.DTO.Banda;
import com.classes.DTO.Instrumento;
import com.classes.DTO.Musico;
import com.classes.Excecao.NegocioException;

/** Telas de escolha reutilizadas pelos menus: lista os itens e pede o código. */
final class Selecao {

    private static final BandaBO bandaBO = new BandaBO();
    private static final MusicoBO musicoBO = new MusicoBO();
    private static final InstrumentoBO instrumentoBO = new InstrumentoBO();

    private Selecao() {
    }

    /** Devolve a banda completa escolhida, ou null se o usuário cancelar. */
    static Banda banda() throws NegocioException {
        List<Banda> bandas = bandaBO.pesquisarTodos();
        if (bandas.isEmpty()) {
            Console.aviso("Nenhuma banda cadastrada.");
            return null;
        }
        System.out.println();
        for (Banda b : bandas) {
            Impressora.bandaResumo(b);
        }
        Integer codigo = Console.lerIntOpcional("Código da banda (Enter cancela): ");
        if (codigo == null) {
            return null;
        }
        for (Banda b : bandas) {
            if (b.getCodigo() == codigo) {
                return b;
            }
        }
        Console.erro("Código de banda inválido.");
        return null;
    }

    static Musico musico() throws NegocioException {
        List<Musico> musicos = musicoBO.pesquisarTodos();
        if (musicos.isEmpty()) {
            Console.aviso("Nenhum músico cadastrado.");
            return null;
        }
        System.out.println();
        for (Musico m : musicos) {
            Impressora.musico(m);
        }
        Integer codigo = Console.lerIntOpcional("Código do músico (Enter cancela): ");
        if (codigo == null) {
            return null;
        }
        for (Musico m : musicos) {
            if (m.getCodigo() == codigo) {
                return m;
            }
        }
        Console.erro("Código de músico inválido.");
        return null;
    }

    static Instrumento instrumento() throws NegocioException {
        List<Instrumento> instrumentos = instrumentoBO.pesquisarTodos();
        if (instrumentos.isEmpty()) {
            Console.aviso("Nenhum instrumento cadastrado.");
            return null;
        }
        System.out.println();
        for (Instrumento i : instrumentos) {
            Impressora.instrumento(i);
        }
        Integer codigo = Console.lerIntOpcional("Código do instrumento (Enter cancela): ");
        if (codigo == null) {
            return null;
        }
        for (Instrumento i : instrumentos) {
            if (i.getCodigo() == codigo) {
                return i;
            }
        }
        Console.erro("Código de instrumento inválido.");
        return null;
    }
}
