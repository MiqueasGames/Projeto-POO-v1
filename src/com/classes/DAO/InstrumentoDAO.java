package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.classes.Conexao.Conexao;
import com.classes.DTO.Instrumento;
import com.classes.DTO.TipoInstrumento;

public class InstrumentoDAO {

    final String NOMEDATABELA = "instrumento";

    public boolean inserir(Instrumento instrumento) {
        String sql = "INSERT INTO " + NOMEDATABELA + " (nome, tipo) VALUES (?, ?);";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, instrumento.getNome());
            ps.setString(2, instrumento.getTipo().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    instrumento.setCodigo(rs.getInt(1));
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean alterar(Instrumento instrumento) {
        String sql = "UPDATE " + NOMEDATABELA + " SET nome = ?, tipo = ? WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, instrumento.getNome());
            ps.setString(2, instrumento.getTipo().name());
            ps.setInt(3, instrumento.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean excluir(Instrumento instrumento) {
        String sql = "DELETE FROM " + NOMEDATABELA + " WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, instrumento.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Instrumento procurarPorCodigo(Instrumento instrumento) {
        String sql = "SELECT * FROM " + NOMEDATABELA + " WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, instrumento.getCodigo());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public Instrumento procurarPorNome(Instrumento instrumento) {
        String sql = "SELECT * FROM " + NOMEDATABELA + " WHERE nome = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, instrumento.getNome());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean existe(Instrumento instrumento) {
        String sql = "SELECT 1 FROM " + NOMEDATABELA + " WHERE nome = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, instrumento.getNome());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Quantos músicos tocam este instrumento (impede excluir instrumento em uso). */
    public int contarMusicos(Instrumento instrumento) {
        String sql = "SELECT COUNT(*) FROM musico_instrumento WHERE instrumento_codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, instrumento.getCodigo());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public List<Instrumento> pesquisarTodos() {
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

    public List<Instrumento> montarLista(ResultSet rs) {
        List<Instrumento> listObj = new ArrayList<Instrumento>();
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

    private Instrumento montar(ResultSet rs) throws Exception {
        Instrumento obj = new Instrumento();
        obj.setCodigo(rs.getInt("codigo"));
        obj.setNome(rs.getString("nome"));
        obj.setTipo(TipoInstrumento.doBanco(rs.getString("tipo")));
        return obj;
    }
}
