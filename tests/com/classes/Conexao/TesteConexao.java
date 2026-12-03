package com.classes.Conexao;

import java.sql.SQLException;

/** Testa leitura do banco.properties e as mensagens de erro de conexão (sem precisar de MySQL). */
public class TesteConexao {
    static int falhas = 0;
    static void verifica(String nome, boolean ok) {
        System.out.println((ok ? "  ok    - " : "  FALHA - ") + nome);
        if (!ok) falhas++;
    }

    public static void main(String[] args) {
        System.out.println("destino lido do banco.properties: " + Conexao.destino());
        verifica("destino nunca mostra a senha", !Conexao.destino().contains("segredo"));

        String senhaErrada = Conexao.descreverErro(new SQLException("Access denied", "28000", 1045));
        verifica("erro 1045 -> orienta conferir usuário/senha: " + senhaErrada, senhaErrada.contains("banco.properties") && senhaErrada.contains("Workbench"));

        String semBanco = Conexao.descreverErro(new SQLException("Unknown database 'agenda_bandas'", "42000", 1049));
        verifica("erro 1049 -> orienta executar o script: " + semBanco, semBanco.contains("00_workbench_tudo_em_um.sql"));

        String semServidor = Conexao.descreverErro(new SQLException("Communications link failure", "08S01", 0));
        verifica("erro 08S01 -> orienta ligar o servidor/porta: " + semServidor, semServidor.contains("serviço do MySQL"));

        String outro = Conexao.descreverErro(new SQLException("algo estranho", "HY000", 9999));
        verifica("erro desconhecido mostra a mensagem original", outro.contains("algo estranho"));

        System.out.println(falhas == 0 ? "Todos ok" : falhas + " falha(s)");
        System.exit(falhas == 0 ? 0 : 1);
    }
}
