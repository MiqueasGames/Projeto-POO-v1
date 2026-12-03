package com.classes.BO;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

import com.classes.DAO.RelatorioDAO;
import com.classes.DTO.ItemRelatorio;
import com.classes.DTO.StatusEvento;
import com.classes.Excecao.NegocioException;
import com.classes.Util.Datas;
import com.classes.Util.Validacao;

/** Dados extraídos do sistema: converte o resultado das consultas em rótulos legíveis. */
public class RelatorioBO {

    private final RelatorioDAO relatorioDAO = new RelatorioDAO();

    /** Sempre devolve os 12 meses (meses sem evento aparecem com zero). */
    public List<ItemRelatorio> eventosPorMes(int ano) throws NegocioException {
        List<ItemRelatorio> brutos = Validacao.consultaOk(relatorioDAO.eventosPorMes(ano));
        int[] porMes = new int[13];
        for (ItemRelatorio item : brutos) {
            porMes[Integer.parseInt(item.getRotulo())] = item.getValor();
        }
        List<ItemRelatorio> resultado = new ArrayList<ItemRelatorio>();
        for (int mes = 1; mes <= 12; mes++) {
            resultado.add(new ItemRelatorio(Datas.nomeDoMes(mes), porMes[mes]));
        }
        return resultado;
    }

    /** Sempre devolve os 7 dias (segunda a domingo). Converte DAYOFWEEK do MySQL (1=domingo). */
    public List<ItemRelatorio> eventosPorDiaDaSemana() throws NegocioException {
        List<ItemRelatorio> brutos = Validacao.consultaOk(relatorioDAO.eventosPorDiaDaSemana());
        int[] porDia = new int[8]; // índice ISO: 1=segunda ... 7=domingo
        for (ItemRelatorio item : brutos) {
            int mysql = Integer.parseInt(item.getRotulo());
            int iso = mysql == 1 ? 7 : mysql - 1;
            porDia[iso] = item.getValor();
        }
        List<ItemRelatorio> resultado = new ArrayList<ItemRelatorio>();
        for (int iso = 1; iso <= 7; iso++) {
            resultado.add(new ItemRelatorio(Datas.nomeDoDia(DayOfWeek.of(iso)), porDia[iso]));
        }
        return resultado;
    }

    public List<ItemRelatorio> eventosPorCidade() throws NegocioException {
        return Validacao.consultaOk(relatorioDAO.eventosPorCidade());
    }

    public List<ItemRelatorio> eventosPorEstabelecimento() throws NegocioException {
        return Validacao.consultaOk(relatorioDAO.eventosPorEstabelecimento());
    }

    public List<ItemRelatorio> eventosPorBanda() throws NegocioException {
        return Validacao.consultaOk(relatorioDAO.eventosPorBanda());
    }

    public List<ItemRelatorio> eventosPorStatus() throws NegocioException {
        List<ItemRelatorio> resultado = new ArrayList<ItemRelatorio>();
        for (ItemRelatorio item : Validacao.consultaOk(relatorioDAO.eventosPorStatus())) {
            resultado.add(new ItemRelatorio(StatusEvento.valueOf(item.getRotulo()).getDescricao(), item.getValor()));
        }
        return resultado;
    }

    public List<ItemRelatorio> bandasPorGenero() throws NegocioException {
        return Validacao.consultaOk(relatorioDAO.bandasPorGenero());
    }

    public List<ItemRelatorio> musicosPorInstrumento() throws NegocioException {
        return Validacao.consultaOk(relatorioDAO.musicosPorInstrumento());
    }

    public List<ItemRelatorio> musicosEmVariasBandas() throws NegocioException {
        return Validacao.consultaOk(relatorioDAO.musicosEmVariasBandas());
    }
}
