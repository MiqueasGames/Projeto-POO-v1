package com.classes.View;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

import com.classes.DTO.*;
import com.classes.Excecao.NegocioException;
import com.classes.Util.Datas;
import com.classes.Util.SenhaUtil;
import com.classes.Util.Validacao;

/** Testes sem banco: regras de domínio, utilitários e formatação. Execute com: java -cp out:out-tests com.classes.View.TesteSistema */
public class TesteSistema {

    static int ok = 0, falhas = 0;

    static void verifica(String nome, boolean condicao) {
        if (condicao) { ok++; System.out.println("  ok   - " + nome); }
        else { falhas++; System.out.println("  FALHA - " + nome); }
    }

    static boolean lanca(Runnable r) { try { r.run(); return false; } catch (RuntimeException e) { return true; } }

    interface Acao { void executa() throws Exception; }
    static String mensagemDaExcecao(Acao a) {
        try { a.executa(); return null; } catch (NegocioException e) { return e.getMessage(); } catch (Exception e) { return "OUTRA: " + e; }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("# Senha (PBKDF2)");
        String h = SenhaUtil.gerarHash("123456");
        verifica("hash não contém a senha", !h.contains("123456"));
        verifica("senha correta confere", SenhaUtil.verificar("123456", h));
        verifica("senha errada não confere", !SenhaUtil.verificar("654321", h));
        verifica("dois hashes da mesma senha diferem (salt)", !h.equals(SenhaUtil.gerarHash("123456")));
        verifica("hash corrompido não confere (sem exceção)", !SenhaUtil.verificar("123456", "lixo"));

        System.out.println("# Datas");
        verifica("parse dd/MM/uuuu", Datas.lerData("15/12/2026").equals(LocalDate.of(2026, 12, 15)));
        verifica("31/02 é rejeitado (STRICT)", lanca(() -> Datas.lerData("31/02/2026")));
        verifica("25:00 é rejeitado", lanca(() -> Datas.lerHora("25:00")));
        verifica("formatar", Datas.formatar(LocalDate.of(2026, 12, 5)).equals("05/12/2026"));
        verifica("dia da semana pt-BR", Datas.diaDaSemana(LocalDate.of(2026, 12, 5)).equals("sábado"));
        verifica("nome do mês", Datas.nomeDoMes(12).equals("dezembro"));

        System.out.println("# Banda / Estabelecimento / Evento (regras do UML)");
        Instrumento guitarra = new Instrumento(1, "Guitarra", TipoInstrumento.CORDA);
        Instrumento baixo = new Instrumento(2, "Baixo", TipoInstrumento.CORDA);
        Musico ana = new Musico(1, "Ana"); ana.adicionarInstrumento(guitarra); ana.adicionarInstrumento(guitarra);
        Musico beto = new Musico(2, "Beto"); beto.adicionarInstrumento(baixo);
        verifica("instrumento duplicado é ignorado", ana.listarInstrumentos().size() == 1);

        Banda b1 = new Banda(1, "Névoa do Vale", "Rock", 5);
        Banda b2 = new Banda(2, "Rio Acima", "Folk", 3);
        b1.adicionarMembro(ana); b1.adicionarMembro(beto); b1.adicionarMembro(ana);
        b2.adicionarMembro(ana);
        verifica("membro duplicado é ignorado", b1.getMembros().size() == 2);
        verifica("lado inverso: músico conhece suas bandas", ana.listarBandas().size() == 2);
        verifica("participaDeMaisDeUmaBanda (Ana=sim, Beto=não)", ana.participaDeMaisDeUmaBanda() && !beto.participaDeMaisDeUmaBanda());
        b1.removerMembro(beto);
        verifica("removerMembro atualiza os dois lados", b1.getMembros().size() == 1 && beto.listarBandas().isEmpty());

        Estabelecimento bar = new Estabelecimento("Bar do Vale", "Rio do Sul", "Rua XV, 100", "bardovale");
        bar.setCodigo(1);
        bar.definirSenha("segredo123");
        verifica("autenticar com login/senha certos", bar.autenticar("bardovale", "segredo123"));
        verifica("autenticar ignora maiúsculas no login", bar.autenticar("BarDoVale", "segredo123"));
        verifica("autenticar com senha errada falha", !bar.autenticar("bardovale", "errada"));
        verifica("autenticar com login errado falha", !bar.autenticar("outro", "segredo123"));

        LocalDate futuro = LocalDate.now().plusDays(10);
        LocalTime noite = LocalTime.of(21, 0);
        verifica("banda sem eventos está livre", b1.verificarDisponibilidade(futuro));

        Evento ev = bar.agendarEvento(b1, futuro, noite, "Couvert R$ 20");
        verifica("agendarEvento devolve o evento vinculado", ev.getBanda() == b1 && ev.getEstabelecimento() == bar && ev.getStatus() == StatusEvento.AGENDADO);
        verifica("data ocupada fica indisponível", !b1.verificarDisponibilidade(futuro));
        verifica("outra data continua livre", b1.verificarDisponibilidade(futuro.plusDays(1)));
        verifica("outra banda não é afetada", b2.verificarDisponibilidade(futuro));

        String msg = mensagemDaExcecao(() -> bar.agendarEvento(b1, futuro, noite, "x"));
        verifica("agendar em data ocupada é recusado: " + msg, msg != null && msg.contains("não está disponível"));
        msg = mensagemDaExcecao(() -> bar.agendarEvento(b1, LocalDate.now().minusDays(1), noite, "x"));
        verifica("agendar no passado é recusado: " + msg, msg != null && msg.contains("passadas"));
        msg = mensagemDaExcecao(() -> bar.agendarEvento(null, futuro, noite, "x"));
        verifica("agendar sem banda é recusado", msg != null);
        msg = mensagemDaExcecao(() -> bar.agendarEvento(b2, null, noite, "x"));
        verifica("agendar sem data é recusado", msg != null);

        ev.cancelar();
        verifica("cancelar libera a data", b1.verificarDisponibilidade(futuro));
        Evento ev2 = bar.agendarEvento(b1, futuro, LocalTime.of(20, 0), null);
        verifica("pode reagendar na data liberada", ev2 != null && !b1.verificarDisponibilidade(futuro));

        List<Evento> agenda = b1.listarAgenda();
        verifica("listarAgenda é cópia ordenada", agenda.size() == 2 && agenda != b1.getAgendaEventos());

        System.out.println("# exibirDetalhes");
        System.out.println(ev2.exibirDetalhes());
        verifica("exibirDetalhes menciona banda e local", ev2.exibirDetalhes().contains("Névoa do Vale") && ev2.exibirDetalhes().contains("Bar do Vale"));

        System.out.println("# Validação");
        verifica("obrigatório recusa vazio", mensagemDaExcecao(() -> Validacao.obrigatorio("  ", "Nome", 10)) != null);
        verifica("obrigatório recusa texto longo", mensagemDaExcecao(() -> Validacao.obrigatorio("12345678901", "Nome", 10)) != null);
        verifica("obrigatório faz trim", Validacao.obrigatorio("  oi ", "Nome", 10).equals("oi"));
        verifica("opcional vazio vira null", Validacao.opcional("   ", "X", 10) == null);
        verifica("lista nula vira erro amigável", mensagemDaExcecao(() -> Validacao.consultaOk(null)) != null);

        System.out.println("# Gráfico e impressão");
        Grafico.barras(Arrays.asList(new ItemRelatorio("janeiro", 3), new ItemRelatorio("fevereiro", 12), new ItemRelatorio("março", 0), new ItemRelatorio("abril", 1)));
        Banda cheia = new Banda(1, "Névoa do Vale", "Rock", 5);
        cheia.adicionarMembro(ana); cheia.adicionarMembro(beto);
        Impressora.bandaDetalhes(cheia);
        Impressora.musico(ana);
        Impressora.eventoLinha(ev2, true);

        System.out.println("\nResultado: " + ok + " ok, " + falhas + " falha(s)");
        System.exit(falhas == 0 ? 0 : 1);
    }
}
