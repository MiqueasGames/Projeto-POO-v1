package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.classes.Conexao.Conexao;
import com.classes.DTO.ItemRelatorio;

/**
 * Consultas agregadas (GROUP BY / COUNT) que alimentam os relatórios e gráficos.
 * Cada método devolve uma lista de (rótulo, valor).
 */
public class RelatorioDAO {

    /** Eventos AGENDADOS por mês do ano informado. O rótulo é o número do mês (1..12). */
    public List<ItemRelatorio> eventosPorMes(int ano) {
        return consultar("SELECT MONTH(data_evento) AS rotulo, COUNT(*) AS valor FROM evento "
                + "WHERE status = 'AGENDADO' AND YEAR(data_evento) = ? "
                + "GROUP BY MONTH(data_evento) ORDER BY MONTH(data_evento);", ano);
    }

    /** Eventos AGENDADOS por dia da semana. O rótulo é o número MySQL (1=domingo ... 7=sábado). */
    public List<ItemRelatorio> eventosPorDiaDaSemana() {
        return consultar("SELECT DAYOFWEEK(data_evento) AS rotulo, COUNT(*) AS valor FROM evento "
                + "WHERE status = 'AGENDADO' "
                + "GROUP BY DAYOFWEEK(data_evento) ORDER BY DAYOFWEEK(data_evento);");
    }

    public List<ItemRelatorio> eventosPorCidade() {
        return consultar("SELECT s.cidade AS rotulo, COUNT(*) AS valor FROM evento e "
                + "JOIN estabelecimento s ON s.codigo = e.estabelecimento_codigo "
                + "WHERE e.status = 'AGENDADO' "
                + "GROUP BY s.cidade ORDER BY valor DESC, s.cidade;");
    }

    public List<ItemRelatorio> eventosPorEstabelecimento() {
        return consultar("SELECT s.nome AS rotulo, COUNT(*) AS valor FROM evento e "
                + "JOIN estabelecimento s ON s.codigo = e.estabelecimento_codigo "
                + "WHERE e.status = 'AGENDADO' "
                + "GROUP BY s.codigo, s.nome ORDER BY valor DESC, s.nome;");
    }

    /** Ranking: bandas com mais apresentações agendadas (inclui bandas com zero). */
    public List<ItemRelatorio> eventosPorBanda() {
        return consultar("SELECT b.nome AS rotulo, COUNT(e.codigo) AS valor FROM banda b "
                + "LEFT JOIN evento e ON e.banda_codigo = b.codigo AND e.status = 'AGENDADO' "
                + "GROUP BY b.codigo, b.nome ORDER BY valor DESC, b.nome;");
    }

    public List<ItemRelatorio> eventosPorStatus() {
        return consultar("SELECT status AS rotulo, COUNT(*) AS valor FROM evento "
                + "GROUP BY status ORDER BY valor DESC;");
    }

    public List<ItemRelatorio> bandasPorGenero() {
        return consultar("SELECT genero_musical AS rotulo, COUNT(*) AS valor FROM banda "
                + "GROUP BY genero_musical ORDER BY valor DESC, genero_musical;");
    }

    /** Quantos músicos tocam cada instrumento (inclui instrumentos sem músicos). */
    public List<ItemRelatorio> musicosPorInstrumento() {
        return consultar("SELECT i.nome AS rotulo, COUNT(mi.musico_codigo) AS valor FROM instrumento i "
                + "LEFT JOIN musico_instrumento mi ON mi.instrumento_codigo = i.codigo "
                + "GROUP BY i.codigo, i.nome ORDER BY valor DESC, i.nome;");
    }

    /** Músicos que participam de mais de uma banda (rótulo = nome, valor = nº de bandas). */
    public List<ItemRelatorio> musicosEmVariasBandas() {
        return consultar("SELECT m.nome AS rotulo, COUNT(bm.banda_codigo) AS valor FROM musico m "
                + "JOIN banda_musico bm ON bm.musico_codigo = m.codigo "
                + "GROUP BY m.codigo, m.nome HAVING COUNT(bm.banda_codigo) > 1 "
                + "ORDER BY valor DESC, m.nome;");
    }

    private List<ItemRelatorio> consultar(String sql, Object... parametros) {
        List<ItemRelatorio> lista = new ArrayList<ItemRelatorio>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ItemRelatorio(rs.getString("rotulo"), rs.getInt("valor")));
                }
            }
            return lista;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
