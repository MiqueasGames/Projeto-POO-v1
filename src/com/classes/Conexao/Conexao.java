package com.classes.Conexao;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Conexão com o MySQL via JDBC (Aula 14).
 *
 * Os dados de acesso (host, porta, usuário e senha) são lidos do arquivo
 * banco.properties, na pasta do projeto: use os mesmos dados da conexão do
 * MySQL Workbench. Variáveis de ambiente (AGENDA_DB_HOST, AGENDA_DB_PORTA,
 * AGENDA_DB_USUARIO, AGENDA_DB_SENHA), se existirem, têm prioridade.
 */
public class Conexao {

    final static String NOME_DO_BANCO = "agenda_bandas";
    private static final String ARQUIVO_CONFIG = "banco.properties";
    private static final Properties CONFIG = carregarConfig();

    public static Connection conectar() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(url(), usuario(), senha());
        } catch (ClassNotFoundException e) {
            System.err.println("Driver do MySQL não encontrado. Coloque o arquivo mysql-connector-j-8.x.x.jar na pasta lib/ "
                    + "(e, na IDE, adicione-o ao Build Path).");
            return null;
        } catch (SQLException e) {
            System.err.println(descreverErro(e));
            return null;
        } catch (Exception e) {
            System.err.println("Falha ao conectar no banco: " + e.getMessage());
            return null;
        }
    }

    /** Usado na inicialização do programa para avisar cedo se o banco não está acessível. */
    public static boolean testar() {
        try (Connection conn = conectar()) {
            return conn != null && conn.isValid(3);
        } catch (Exception e) {
            return false;
        }
    }

    /** Ex.: root@127.0.0.1:3306/agenda_bandas (nunca inclui a senha). */
    public static String destino() {
        return usuario() + "@" + host() + ":" + porta() + "/" + NOME_DO_BANCO;
    }

    /** Traduz os erros mais comuns de conexão em orientações para o usuário. */
    public static String descreverErro(SQLException e) {
        String mensagem = e.getMessage() == null ? "" : e.getMessage();
        if (e.getErrorCode() == 1045 || "28000".equals(e.getSQLState())) {
            return "Acesso negado para o usuário '" + usuario() + "'. Confira usuario e senha no arquivo "
                    + ARQUIVO_CONFIG + " (são os mesmos da conexão do MySQL Workbench).";
        }
        if (e.getErrorCode() == 1049 || mensagem.contains("Unknown database")) {
            return "O banco '" + NOME_DO_BANCO + "' não existe. No MySQL Workbench, abra e execute o script "
                    + "banco/00_workbench_tudo_em_um.sql.";
        }
        if ("08S01".equals(e.getSQLState()) || mensagem.contains("Communications link failure")
                || mensagem.contains("Connection refused")) {
            return "Não foi possível alcançar o servidor MySQL em " + host() + ":" + porta()
                    + ". Verifique se o serviço do MySQL está em execução e se a porta é a mesma da conexão do Workbench.";
        }
        return "Falha ao conectar no banco (" + destino() + "): " + mensagem;
    }

    // ---------------------------------------------------------------- configuração

    private static String url() {
        return "jdbc:mysql://" + host() + ":" + porta() + "/" + NOME_DO_BANCO
                + "?useSSL=false&allowPublicKeyRetrieval=true"
                + "&serverTimezone=America/Sao_Paulo&characterEncoding=UTF-8";
    }

    private static String host() {
        return valor("host", "AGENDA_DB_HOST", "127.0.0.1").trim();
    }

    private static String porta() {
        return valor("porta", "AGENDA_DB_PORTA", "3306").trim();
    }

    private static String usuario() {
        return valor("usuario", "AGENDA_DB_USUARIO", "root").trim();
    }

    private static String senha() {
        return valor("senha", "AGENDA_DB_SENHA", ""); // sem trim: espaços podem fazer parte da senha
    }

    private static String valor(String chaveArquivo, String variavelAmbiente, String padrao) {
        String doAmbiente = System.getenv(variavelAmbiente);
        if (doAmbiente != null) {
            return doAmbiente;
        }
        return CONFIG.getProperty(chaveArquivo, padrao);
    }

    private static Properties carregarConfig() {
        Properties propriedades = new Properties();
        Path arquivo = Paths.get(ARQUIVO_CONFIG);
        if (Files.isReadable(arquivo)) {
            try (Reader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
                propriedades.load(leitor);
            } catch (IOException e) {
                System.err.println("Não foi possível ler o arquivo " + ARQUIVO_CONFIG + ": " + e.getMessage());
            }
        }
        return propriedades;
    }
}
