package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.classes.Conexao.Conexao;
import com.classes.DTO.Banda;
import com.classes.DTO.Instrumento;
import com.classes.DTO.Musico;
import com.classes.DTO.TipoInstrumento;

/**
 * DAO do músico. Os métodos de consulta devolvem o músico "básico" (código e nome);
 * os instrumentos e as bandas são buscados por listarInstrumentos/listarBandas
 * e montados pela camada BO.
 */
public class MusicoDAO {

    final String NOMEDATABELA = "musico";

    /**
     * Grava o músico e seus instrumentos na mesma transação: ou grava tudo, ou nada
     * (regra do diagrama: todo músico toca 1..* instrumentos).
     */
    public boolean inserir(Musico musico) {
        try (Connection conn = Conexao.conectar()) {
            conn.setAutoCommit(false);
            try {
                String sql = "INSERT INTO " + NOMEDATABELA + " (nome) VALUES (?);";
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, musico.getNome());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            musico.setCodigo(rs.getInt(1));
                        }
                    }
                }
                String sqlVinculo = "INSERT INTO musico_instrumento (musico_codigo, instrumento_codigo) VALUES (?, ?);";
                try (PreparedStatement ps = conn.prepareStatement(sqlVinculo)) {
                    for (Instrumento instrumento : musico.getInstrumentos()) {
                        ps.setInt(1, musico.getCodigo());
                        ps.setInt(2, instrumento.getCodigo());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                conn.commit();
                return true;
            } catch (Exception e) {
                conn.rollback();
                musico.setCodigo(0);
                throw e;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean alterar(Musico musico) {
        String sql = "UPDATE " + NOMEDATABELA + " SET nome = ? WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, musico.getNome());
            ps.setInt(2, musico.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Os vínculos com bandas e instrumentos são removidos em cascata pelo banco. */
    public boolean excluir(Musico musico) {
        String sql = "DELETE FROM " + NOMEDATABELA + " WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, musico.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Musico procurarPorCodigo(Musico musico) {
        String sql = "SELECT * FROM " + NOMEDATABELA + " WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, musico.getCodigo());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Musico> pesquisarPorNome(String trecho) {
        String sql = "SELECT * FROM " + NOMEDATABELA + " WHERE nome LIKE ? ORDER BY nome;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + trecho + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return montarLista(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Musico> pesquisarTodos() {
        String sql = "SELECT * FROM " + NOMEDATABELA + " ORDER BY nome;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return montarLista(rs);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ---------- associações (tabelas musico_instrumento e banda_musico) ----------

    public List<Instrumento> listarInstrumentos(int codigoMusico) {
        String sql = "SELECT i.codigo, i.nome, i.tipo FROM instrumento i "
                + "JOIN musico_instrumento mi ON mi.instrumento_codigo = i.codigo "
                + "WHERE mi.musico_codigo = ? ORDER BY i.nome;";
        List<Instrumento> lista = new ArrayList<Instrumento>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, codigoMusico);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Instrumento(rs.getInt("codigo"), rs.getString("nome"),
                            TipoInstrumento.doBanco(rs.getString("tipo"))));
                }
            }
            return lista;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /** Bandas "rasas" (sem membros nem agenda), suficientes para listar onde o músico toca. */
    public List<Banda> listarBandas(int codigoMusico) {
        String sql = "SELECT b.codigo, b.nome, b.genero_musical, b.tempo_atividade FROM banda b "
                + "JOIN banda_musico bm ON bm.banda_codigo = b.codigo "
                + "WHERE bm.musico_codigo = ? ORDER BY b.nome;";
        List<Banda> lista = new ArrayList<Banda>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, codigoMusico);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Banda(rs.getInt("codigo"), rs.getString("nome"),
                            rs.getString("genero_musical"), rs.getInt("tempo_atividade")));
                }
            }
            return lista;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean adicionarInstrumento(Musico musico, Instrumento instrumento) {
        String sql = "INSERT INTO musico_instrumento (musico_codigo, instrumento_codigo) VALUES (?, ?);";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, musico.getCodigo());
            ps.setInt(2, instrumento.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean removerInstrumento(Musico musico, Instrumento instrumento) {
        String sql = "DELETE FROM musico_instrumento WHERE musico_codigo = ? AND instrumento_codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, musico.getCodigo());
            ps.setInt(2, instrumento.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean possuiInstrumento(Musico musico, Instrumento instrumento) {
        String sql = "SELECT 1 FROM musico_instrumento WHERE musico_codigo = ? AND instrumento_codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, musico.getCodigo());
            ps.setInt(2, instrumento.getCodigo());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Musico> montarLista(ResultSet rs) {
        List<Musico> listObj = new ArrayList<Musico>();
        try {
            while (rs.next()) {
                listObj.add(montar(rs));
            }
            return listObj;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private Musico montar(ResultSet rs) throws Exception {
        Musico obj = new Musico();
        obj.setCodigo(rs.getInt("codigo"));
        obj.setNome(rs.getString("nome"));
        return obj;
    }
}
