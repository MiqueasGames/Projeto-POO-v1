package com.classes.View;

import com.classes.BO.EstabelecimentoBO;
import com.classes.DTO.StatusEvento;
import com.classes.Util.Validacao;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.classes.BO.BandaBO;
import com.classes.BO.EventoBO;
import com.classes.BO.MusicoBO;
import com.classes.DTO.Banda;
import com.classes.DTO.Estabelecimento;
import com.classes.DTO.Evento;
import com.classes.DTO.Musico;
import com.classes.Excecao.NegocioException;
import com.classes.Util.Datas;

/** Menu do estabelecimento logado: consultar bandas, conferir datas e agendar eventos. */
class MenuPrincipal {

    private final Estabelecimento logado;
    private final BandaBO bandaBO = new BandaBO();
    private final MusicoBO musicoBO = new MusicoBO();
    private final EventoBO eventoBO = new EventoBO();
    private final EstabelecimentoBO contratanteBO = new EstabelecimentoBO();
    private final MenuRelatorios relatorios = new MenuRelatorios();

    MenuPrincipal(Estabelecimento logado) {
        this.logado = logado;
    }

    void executar() {
        boolean sair = false;
        while (!sair) {
            Console.titulo("AGENDA DE BANDAS AUTORAIS - " + logado.getNome() + " (" + logado.getCidade() + ")");
            System.out.println("  1 - Consultar bandas e integrantes");
            System.out.println("  2 - Verificar disponibilidade de uma banda");
            System.out.println("  3 - Contratar uma banda (agendar show)");
            System.out.println("  4 - Minha agenda (remarcar / cancelar)");
            System.out.println("  5 - Agenda de todas as bandas");
            System.out.println("  6 - Consultar músicos (instrumentos e bandas)");
            System.out.println("  7 - Próximos shows da região");
            System.out.println("  8 - Relatórios e gráficos");
            System.out.println("  9 - Meus dados e senha");
            System.out.println("  0 - Sair (logout)");
            int opcao = Console.lerInt("Opção: ");
            try {
                switch (opcao) {
                    case 1: consultarBandas(); break;
                    case 2: verificarDisponibilidade(); break;
                    case 3: agendarEvento(); break;
                    case 4: meusEventos(); break;
                    case 5: agendaDasBandas(); break;
                    case 6: consultarMusicos(); break;
                    case 7: proximosShows(); break;
                    case 8: relatorios.executar(); break;
                    case 9: meusDados(); break;
                    case 0: sair = true; break;
                    default: Console.erro("Opção inválida.");
                }
            } catch (NegocioException e) {
                Console.erro(e.getMessage());
            }
            if (!sair && opcao != 8) {
                Console.pausar();
            }
        }
        System.out.println("Sessão encerrada. Até logo!");
    }

    // ---------------------------------------------------------------- 1
    private void consultarBandas() throws NegocioException {
        Console.titulo("BANDAS CADASTRADAS");
        List<Banda> bandas = bandaBO.pesquisarTodos();
        if (bandas.isEmpty()) {
            Console.aviso("Nenhuma banda cadastrada.");
            return;
        }
        for (Banda b : bandas) {
            Impressora.bandaResumo(b);
        }
        Integer codigo = Console.lerIntOpcional("\nCódigo para ver a ficha completa (Enter volta): ");
        if (codigo == null) {
            return;
        }
        for (Banda b : bandas) {
            if (b.getCodigo() == codigo) {
                Impressora.bandaDetalhes(b);
                return;
            }
        }
        Console.erro("Código de banda inválido.");
    }

    // ---------------------------------------------------------------- 2
    private void verificarDisponibilidade() throws NegocioException {
        Console.titulo("DISPONIBILIDADE DA BANDA");
        Banda banda = Selecao.banda();
        if (banda == null) {
            return;
        }
        LocalDate data = Console.lerData("Data desejada (dd/mm/aaaa): ");
        if (banda.verificarDisponibilidade(data)) {
            Console.ok(banda.getNome() + " está DISPONÍVEL em " + Datas.formatar(data)
                    + " (" + Datas.diaDaSemana(data) + ").");
        } else {
            Console.aviso(banda.getNome() + " já tem compromisso em " + Datas.formatar(data) + ".");
            sugerirDatas(banda, data);
        }
    }

    private void sugerirDatas(Banda banda, LocalDate aPartirDe) throws NegocioException {
        LocalDate inicio = aPartirDe.isBefore(LocalDate.now()) ? LocalDate.now() : aPartirDe;
        List<LocalDate> livres = bandaBO.datasLivres(banda, inicio.plusDays(1), 30);
        if (livres.isEmpty()) {
            System.out.println("  Sem datas livres nos próximos 30 dias.");
            return;
        }
        StringBuilder sb = new StringBuilder("  Próximas datas livres: ");
        for (int i = 0; i < Math.min(5, livres.size()); i++) {
            LocalDate d = livres.get(i);
            sb.append(i > 0 ? ", " : "").append(Datas.formatar(d)).append(" (")
              .append(Datas.diaDaSemanaCurto(d)).append(')');
        }
        System.out.println(sb);
    }

    // ---------------------------------------------------------------- 3
    private void agendarEvento() throws NegocioException {
        Console.titulo("AGENDAR EVENTO");
        Banda banda = Selecao.banda();
        if (banda == null) {
            return;
        }
        LocalDate data = Console.lerData("Data do evento (dd/mm/aaaa): ");
        if (data.isBefore(LocalDate.now())) {
            Console.erro("Não é possível agendar em data passada.");
            return;
        }
        if (!banda.verificarDisponibilidade(data)) {
            Console.aviso(banda.getNome() + " não está disponível em " + Datas.formatar(data) + ".");
            sugerirDatas(banda, data);
            return;
        }
        Console.ok("Data livre! Informe os dados do evento.");
        LocalTime horario = Console.lerHora("Horário de início (hh:mm): ");
        String detalhes = Console.lerTexto("Detalhes (couvert, lotação, cachê, observações; Enter pula): ");

        System.out.println("\nConfirme o agendamento:");
        System.out.println("  Banda  : " + banda.getNome());
        System.out.println("  Local  : " + logado.getNome() + " - " + logado.getCidade());
        System.out.println("  Quando : " + Datas.formatar(data) + " às " + Datas.formatar(horario));
        if (!Console.confirmar("Confirmar")) {
            Console.aviso("Agendamento cancelado.");
            return;
        }
        Evento evento = eventoBO.agendar(logado, banda, data, horario, detalhes);
        Console.ok("Evento agendado!");
        System.out.println(evento.exibirDetalhes());
    }

    // ---------------------------------------------------------------- 4
    private void meusEventos() throws NegocioException {
        Console.titulo("MINHA AGENDA - " + logado.getNome());
        List<Evento> eventos = eventoBO.pesquisarPorEstabelecimento(logado);
        if (eventos.isEmpty()) {
            Console.aviso("Você ainda não contratou nenhuma banda.");
            return;
        }
        for (Evento e : eventos) {
            Impressora.eventoLinha(e, true);
        }
        ManutencaoEventos.executar(eventos, new ManutencaoEventos.Acoes() {
            public boolean alterar(Evento e, LocalDate data, LocalTime horario, String detalhes)
                    throws NegocioException {
                return eventoBO.alterar(e, logado, data, horario, detalhes);
            }

            public boolean cancelar(Evento e, String motivo) throws NegocioException {
                return eventoBO.cancelar(e, logado, motivo);
            }
        });
    }

    // ---------------------------------------------------------------- 9
    private void meusDados() throws NegocioException {
        Console.titulo("MEUS DADOS (Enter mantém)");
        Estabelecimento novo = new Estabelecimento(logado.getNome(), logado.getCidade(), logado.getEndereco(),
                logado.getLogin());
        novo.setCodigo(logado.getCodigo());
        novo.setNome(Console.pedirOuManter("Nome", logado.getNome(), t -> Validacao.nome(t, "Nome", 100)));
        novo.setCidade(Console.pedirOuManter("Cidade", logado.getCidade(),
                t -> Validacao.nomeSemNumeros(t, "Cidade", 60)));
        novo.setEndereco(Console.pedirOuManter("Endereço", logado.getEndereco(),
                t -> Validacao.nome(t, "Endereço", 150)));
        novo.setTelefone(Console.pedirOuManter("Telefone", logado.getTelefone(), Validacao::telefone));
        if (contratanteBO.alterar(novo)) {
            // só atualiza a sessão depois que o banco aceitou
            logado.setNome(novo.getNome());
            logado.setCidade(novo.getCidade());
            logado.setEndereco(novo.getEndereco());
            logado.setTelefone(novo.getTelefone());
            Console.ok("Dados atualizados.");
        } else {
            Console.erro("Não foi possível atualizar.");
        }
        if (Console.confirmar("Trocar a senha")) {
            String atual = Console.lerSenha("Senha atual: ");
            if (contratanteBO.alterarSenha(logado, atual, Console.pedirNovaSenha())) {
                Console.ok("Senha alterada.");
            } else {
                Console.erro("Não foi possível alterar a senha.");
            }
        }
    }

    // ---------------------------------------------------------------- 5
    private void agendaDasBandas() throws NegocioException {
        Console.titulo("AGENDA DAS BANDAS (de hoje em diante)");
        for (Banda banda : bandaBO.pesquisarTodos()) {
            System.out.println("\n  " + banda.getNome() + " | contato: " + Impressora.telefone(banda.getTelefone()));
            boolean vazia = true;
            for (Evento e : banda.listarAgenda()) {
                if (e.getStatus() == StatusEvento.AGENDADO && !e.getData().isBefore(LocalDate.now())) {
                    System.out.println("    ocupada em " + Datas.formatar(e.getData()) + " ("
                            + Datas.diaDaSemanaCurto(e.getData()) + ") às " + Datas.formatar(e.getHorario()));
                    vazia = false;
                }
            }
            if (vazia) {
                System.out.println("    sem shows marcados");
            }
        }
    }

    // ---------------------------------------------------------------- 6
    private void consultarMusicos() throws NegocioException {
        Console.titulo("MÚSICOS");
        System.out.println("  1 - Todos os músicos");
        System.out.println("  2 - Buscar por nome");
        System.out.println("  3 - Quem participa de mais de uma banda");
        int opcao = Console.lerInt("Opção: ");
        List<Musico> musicos;
        switch (opcao) {
            case 1: musicos = musicoBO.pesquisarTodos(); break;
            case 2: musicos = musicoBO.pesquisarPorNome(Console.lerTexto("Nome (ou parte): ")); break;
            case 3: musicos = musicoBO.pesquisarEmVariasBandas(); break;
            default: Console.erro("Opção inválida."); return;
        }
        System.out.println();
        if (musicos.isEmpty()) {
            Console.aviso("Nenhum músico encontrado.");
        }
        for (Musico m : musicos) {
            Impressora.musico(m);
        }
    }

    // ---------------------------------------------------------------- 7
    private void proximosShows() throws NegocioException {
        Console.titulo("PRÓXIMOS SHOWS DA REGIÃO");
        List<Evento> eventos = eventoBO.pesquisarProximos();
        if (eventos.isEmpty()) {
            Console.aviso("Nenhum show agendado daqui para frente.");
        }
        for (Evento e : eventos) {
            Impressora.eventoLinha(e, true);
        }
    }
}
