package com.classes.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.classes.Conexao.Conexao;
import com.classes.DTO.Estabelecimento;

public class EstabelecimentoDAO {

    final String NOMEDATABELA = "estabelecimento";

    public boolean inserir(Estabelecimento est) {
        String sql = "INSERT INTO " + NOMEDATABELA
                + " (nome, cidade, endereco, login, senha_hash, telefone) VALUES (?, ?, ?, ?, ?, ?);";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, est.getNome());
            ps.setString(2, est.getCidade());
            ps.setString(3, est.getEndereco());
            ps.setString(4, est.getLogin());
            ps.setString(5, est.getSenhaHash());
            ps.setString(6, est.getTelefone());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    est.setCodigo(rs.getInt(1));
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Não altera login nem senha. */
    public boolean alterar(Estabelecimento est) {
        String sql = "UPDATE " + NOMEDATABELA + " SET nome = ?, cidade = ?, endereco = ?, telefone = ? WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, est.getNome());
            ps.setString(2, est.getCidade());
            ps.setString(3, est.getEndereco());
            ps.setString(4, est.getTelefone());
            ps.setInt(5, est.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean alterarSenha(Estabelecimento est) {
        String sql = "UPDATE " + NOMEDATABELA + " SET senha_hash = ? WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, est.getSenhaHash());
            ps.setInt(2, est.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Falha (false) se o estabelecimento tiver eventos (FK RESTRICT). */
    public boolean excluir(Estabelecimento est) {
        String sql = "DELETE FROM " + NOMEDATABELA + " WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, est.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Estabelecimento procurarPorCodigo(Estabelecimento est) {
        String sql = "SELECT * FROM " + NOMEDATABELA + " WHERE codigo = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, est.getCodigo());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /** Usado no login: devolve também o hash da senha, para conferência na camada de negócio. */
    public Estabelecimento procurarPorLogin(Estabelecimento est) {
        String sql = "SELECT * FROM " + NOMEDATABELA + " WHERE login = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, est.getLogin());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean existe(Estabelecimento est) {
        String sql = "SELECT 1 FROM " + NOMEDATABELA + " WHERE login = ?;";
        try (Connection conn = Conexao.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, est.getLogin());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Estabelecimento> pesquisarTodos() {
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

    public List<Estabelecimento> montarLista(ResultSet rs) {
        List<Estabelecimento> listObj = new ArrayList<Estabelecimento>();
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

    private Estabelecimento montar(ResultSet rs) throws Exception {
        Estabelecimento obj = new Estabelecimento();
        obj.setCodigo(rs.getInt("codigo"));
        obj.setNome(rs.getString("nome"));
        obj.setCidade(rs.getString("cidade"));
        obj.setEndereco(rs.getString("endereco"));
        obj.setTelefone(rs.getString("telefone"));
        obj.setLogin(rs.getString("login"));
        obj.setSenhaHash(rs.getString("senha_hash"));
        return obj;
    }
}
