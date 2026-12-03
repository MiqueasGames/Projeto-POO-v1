package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.classes.Conexao.Conexao;
import com.classes.DTO.Banda;
import com.classes.DTO.Musico;

/**
 * DAO da banda. As consultas devolvem a banda "básica"; membros e agenda são
 * buscados por listarMembros (aqui) e EventoDAO.pesquisarPorBanda, e montados na BO.
 */
public class BandaDAO {

    final String NOMEDATABELA = "banda";

    /** Grava a banda e seus membros (1..*) na mesma transação. */
    public boolean inserir(Banda banda) {
        try (Connection conn = Conexao.conectar()) {
            conn.setAutoCommit(false);
            try {
                String sql = "INSERT INTO " + NOMEDATABELA
                        + " (nome, genero_musical, tempo_atividade, telefone, login, senha_hash) VALUES (?, ?, ?, ?, ?, ?);";
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, banda.getNome());
                    ps.setString(2, banda.getGeneroMusical());
                    ps.setInt(3, banda.getTempoAtividade());
                    ps.setString(4, banda.getTelefone());
                    ps.setString(5, banda.getLogin());
                    ps.setString(6, banda.getSenhaHash());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            banda.setCodigo(rs.getInt(1));
                        }
                    }
                }
                String sqlVinculo = "INSERT INTO banda_musico (banda_codigo, musico_codigo) VALUES (?, ?);";
                try (PreparedStatement ps = conn.prepareStatement(sqlVinculo)) {
                    for (Musico musico : banda.getMembros()) {
                        ps.setInt(1, banda.getCodigo());
                        ps.setInt(2, musico.getCodigo());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                conn.commit();
                return true;
            } catch (Exception e) {
                conn.rollback();
                banda.setCodigo(0);
                throw e;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean alterar(Banda banda) {
        String sql = "UPDATE " + NOMEDATABELA
                + " SET nome = ?, genero_musical = ?, tempo_atividade = ?, telefone = ? WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, banda.getNome());
            ps.setString(2, banda.getGeneroMusical());
            ps.setInt(3, banda.getTempoAtividade());
            ps.setString(4, banda.getTelefone());
            ps.setInt(5, banda.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean alterarSenha(Banda banda) {
        String sql = "UPDATE " + NOMEDATABELA + " SET senha_hash = ? WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, banda.getSenhaHash());
            ps.setInt(2, banda.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Usado no login e no cadastro: é a única consulta que traz o hash da senha. */
    public Banda procurarPorLogin(String login) {
        String sql = "SELECT * FROM " + NOMEDATABELA + " WHERE login = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Banda obj = montar(rs);
                obj.setSenhaHash(rs.getString("senha_hash"));
                return obj;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /** Falha (false) se a banda tiver eventos: a chave estrangeira de evento é RESTRICT. */
    public boolean excluir(Banda banda) {
        String sql = "DELETE FROM " + NOMEDATABELA + " WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, banda.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Banda procurarPorCodigo(Banda banda) {
        String sql = "SELECT * FROM " + NOMEDATABELA + " WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, banda.getCodigo());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public Banda procurarPorNome(Banda banda) {
        String sql = "SELECT * FROM " + NOMEDATABELA + " WHERE nome = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, banda.getNome());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean existe(Banda banda) {
        String sql = "SELECT 1 FROM " + NOMEDATABELA + " WHERE nome = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, banda.getNome());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Banda> pesquisarTodos() {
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

    public List<Banda> pesquisarPorGenero(String trecho) {
        String sql = "SELECT * FROM " + NOMEDATABELA + " WHERE genero_musical LIKE ? ORDER BY nome;";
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

    // ---------- associação Banda <>-- Músico (tabela banda_musico) ----------

    public List<Musico> listarMembros(int codigoBanda) {
        String sql = "SELECT m.codigo, m.nome FROM musico m "
                + "JOIN banda_musico bm ON bm.musico_codigo = m.codigo "
                + "WHERE bm.banda_codigo = ? ORDER BY m.nome;";
        List<Musico> lista = new ArrayList<Musico>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, codigoBanda);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Musico(rs.getInt("codigo"), rs.getString("nome")));
                }
            }
            return lista;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean adicionarMembro(Banda banda, Musico musico) {
        String sql = "INSERT INTO banda_musico (banda_codigo, musico_codigo) VALUES (?, ?);";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, banda.getCodigo());
            ps.setInt(2, musico.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean removerMembro(Banda banda, Musico musico) {
        String sql = "DELETE FROM banda_musico WHERE banda_codigo = ? AND musico_codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, banda.getCodigo());
            ps.setInt(2, musico.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean possuiMembro(Banda banda, Musico musico) {
        String sql = "SELECT 1 FROM banda_musico WHERE banda_codigo = ? AND musico_codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, banda.getCodigo());
            ps.setInt(2, musico.getCodigo());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Banda> montarLista(ResultSet rs) {
        List<Banda> listObj = new ArrayList<Banda>();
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

    private Banda montar(ResultSet rs) throws Exception {
        Banda obj = new Banda();
        obj.setCodigo(rs.getInt("codigo"));
        obj.setNome(rs.getString("nome"));
        obj.setGeneroMusical(rs.getString("genero_musical"));
        obj.setTempoAtividade(rs.getInt("tempo_atividade"));
        obj.setTelefone(rs.getString("telefone"));
        obj.setLogin(rs.getString("login"));
        return obj;
    }
}
