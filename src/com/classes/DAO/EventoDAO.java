package com.classes.DAO;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.classes.Conexao.Conexao;
import com.classes.DTO.Banda;
import com.classes.DTO.Estabelecimento;
import com.classes.DTO.Evento;
import com.classes.DTO.StatusEvento;

public class EventoDAO {

    final String NOMEDATABELA = "evento";

    /** Consulta única com JOIN: já traz banda e estabelecimento "rasos" (evita N+1 consultas). */
    private static final String SELECT_BASE =
            "SELECT e.codigo, e.data_evento, e.horario, e.detalhes, e.status, "
          + "b.codigo AS banda_codigo, b.nome AS banda_nome, b.genero_musical, b.tempo_atividade, "
          + "s.codigo AS est_codigo, COALESCE(s.nome, e.local) AS est_nome, COALESCE(s.cidade, 'show da banda') AS est_cidade, s.endereco AS est_endereco, s.telefone AS est_telefone "
          + "FROM evento e "
          + "JOIN banda b ON b.codigo = e.banda_codigo "
          + "LEFT JOIN estabelecimento s ON s.codigo = e.estabelecimento_codigo ";

    private static final String ORDEM = " ORDER BY e.data_evento, e.horario;";

    public boolean inserir(Evento evento) {
        String sql = "INSERT INTO " + NOMEDATABELA
                + " (data_evento, horario, detalhes, status, banda_codigo, estabelecimento_codigo, local)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?);";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, Date.valueOf(evento.getData()));
            ps.setTime(2, Time.valueOf(evento.getHorario()));
            ps.setString(3, evento.getDetalhes());
            ps.setString(4, evento.getStatus().name());
            ps.setInt(5, evento.getBanda().getCodigo());
            if (evento.getEstabelecimento().getCodigo() == 0) { // show da própria banda
                ps.setNull(6, java.sql.Types.INTEGER);
                ps.setString(7, evento.getEstabelecimento().getNome());
            } else {
                ps.setInt(6, evento.getEstabelecimento().getCodigo());
                ps.setNull(7, java.sql.Types.VARCHAR);
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    evento.setCodigo(rs.getInt(1));
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Altera data (remarcação), horário e detalhes. */
    public boolean alterar(Evento evento) {
        String sql = "UPDATE " + NOMEDATABELA + " SET horario = ?, detalhes = ?, data_evento = ? WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTime(1, Time.valueOf(evento.getHorario()));
            ps.setString(2, evento.getDetalhes());
            ps.setDate(3, Date.valueOf(evento.getData()));
            ps.setInt(4, evento.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean atualizarStatus(Evento evento) {
        String sql = "UPDATE " + NOMEDATABELA + " SET status = ?, detalhes = ? WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, evento.getStatus().name());
            ps.setString(2, evento.getDetalhes());
            ps.setInt(3, evento.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean excluir(Evento evento) {
        String sql = "DELETE FROM " + NOMEDATABELA + " WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, evento.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Evento procurarPorCodigo(Evento evento) {
        List<Evento> lista = consultar("WHERE e.codigo = ?", evento.getCodigo());
        return (lista == null || lista.isEmpty()) ? null : lista.get(0);
    }

    /** Existe outro evento AGENDADO da mesma banda na mesma data? (ignora o próprio evento) */
    public boolean existe(Evento evento) {
        String sql = "SELECT 1 FROM " + NOMEDATABELA
                + " WHERE banda_codigo = ? AND data_evento = ? AND status = 'AGENDADO' AND codigo <> ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, evento.getBanda().getCodigo());
            ps.setDate(2, Date.valueOf(evento.getData()));
            ps.setInt(3, evento.getCodigo());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Evento> pesquisarTodos() {
        return consultar("");
    }

    public List<Evento> pesquisarPorBanda(int codigoBanda) {
        return consultar("WHERE e.banda_codigo = ?", codigoBanda);
    }

    public List<Evento> pesquisarPorEstabelecimento(int codigoEstabelecimento) {
        return consultar("WHERE e.estabelecimento_codigo = ?", codigoEstabelecimento);
    }

    /** Eventos AGENDADOS a partir da data informada (inclusive). */
    public List<Evento> pesquisarProximos(LocalDate aPartirDe) {
        return consultar("WHERE e.status = 'AGENDADO' AND e.data_evento >= ?", Date.valueOf(aPartirDe));
    }

    private List<Evento> consultar(String where, Object... parametros) {
        String sql = SELECT_BASE + where + ORDEM;
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return montarLista(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Evento> montarLista(ResultSet rs) {
        List<Evento> listObj = new ArrayList<Evento>();
        try {
            while (rs.next()) {
                Banda banda = new Banda(rs.getInt("banda_codigo"), rs.getString("banda_nome"),
                        rs.getString("genero_musical"), rs.getInt("tempo_atividade"));

                Estabelecimento est = new Estabelecimento();
                est.setCodigo(rs.getInt("est_codigo"));
                est.setNome(rs.getString("est_nome"));
                est.setCidade(rs.getString("est_cidade"));
                est.setEndereco(rs.getString("est_endereco"));
                est.setTelefone(rs.getString("est_telefone"));

                Evento obj = new Evento();
                obj.setCodigo(rs.getInt("codigo"));
                obj.setData(rs.getDate("data_evento").toLocalDate());
                obj.setHorario(rs.getTime("horario").toLocalTime());
                obj.setDetalhes(rs.getString("detalhes"));
                obj.setStatus(StatusEvento.valueOf(rs.getString("status")));
                obj.setBanda(banda);
                obj.setEstabelecimento(est);
                listObj.add(obj);
            }
            return listObj;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
