package com.classes.View;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.classes.BO.BandaBO;
import com.classes.BO.EventoBO;
import com.classes.BO.InstrumentoBO;
import com.classes.BO.MusicoBO;
import com.classes.DTO.Banda;
import com.classes.DTO.Evento;
import com.classes.DTO.Instrumento;
import com.classes.DTO.Musico;
import com.classes.DTO.TipoInstrumento;
import com.classes.Excecao.NegocioException;
import com.classes.Util.Validacao;

/** Área da banda logada: ela só altera os próprios dados e shows. */
class MenuBanda {

    private static final BandaBO bandaBO = new BandaBO();
    private static final MusicoBO musicoBO = new MusicoBO();
    private static final InstrumentoBO instrumentoBO = new InstrumentoBO();
    private final EventoBO eventoBO = new EventoBO();
    private final Banda logada;

    MenuBanda(Banda logada) {
        this.logada = logada;
    }

    void executar() {
        boolean sair = false;
        while (!sair) {
            Console.titulo("ÁREA DA BANDA - " + logada.getNome());
            System.out.println("  1 - Minha agenda (remarcar / cancelar)");
            System.out.println("  2 - Cadastrar um show");
            System.out.println("  3 - Meus dados");
            System.out.println("  4 - Integrantes");
            System.out.println("  5 - Trocar senha");
            System.out.println("  0 - Sair (logout)");
            int opcao = Console.lerInt("Opção: ");
            try {
                switch (opcao) {
                    case 1: agenda(); break;
                    case 2: cadastrarShow(); break;
                    case 3: meusDados(); break;
                    case 4: integrantes(); break;
                    case 5: trocarSenha(); break;
                    case 0: sair = true; break;
                    default: Console.erro("Opção inválida.");
                }
            } catch (NegocioException e) {
                Console.erro(e.getMessage());
            }
            if (!sair) {
                Console.pausar();
            }
        }
    }

    private void agenda() throws NegocioException {
        Console.titulo("MINHA AGENDA");
        List<Evento> eventos = eventoBO.pesquisarPorBanda(logada);
        if (eventos.isEmpty()) {
            Console.aviso("Nenhum show cadastrado.");
            return;
        }
        for (Evento e : eventos) {
            Impressora.eventoLinha(e, false);
        }
        ManutencaoEventos.executar(eventos, new ManutencaoEventos.Acoes() {
            public boolean alterar(Evento e, LocalDate data, LocalTime horario, String detalhes)
                    throws NegocioException {
                return eventoBO.alterar(e, logada, data, horario, detalhes);
            }

            public boolean cancelar(Evento e, String motivo) throws NegocioException {
                return eventoBO.cancelar(e, logada, motivo);
            }
        });
    }

    private void cadastrarShow() throws NegocioException {
        Console.titulo("NOVO SHOW");
        LocalDate data = Console.lerData("Data (dd/mm/aaaa): ");
        if (data.isBefore(LocalDate.now())) {
            throw new NegocioException("Não é possível cadastrar show em data passada.");
        }
        LocalTime horario = Console.lerHora("Horário (hh:mm): ");
        String local = Console.pedir("Local do show", t -> Validacao.nome(t, "Local do show", 150));
        String detalhes = Console.lerTexto("Detalhes (Enter pula): ");
        Evento evento = eventoBO.cadastrarShowDaBanda(logada, data, horario, local, detalhes);
        Console.ok("Show cadastrado!");
        System.out.println(evento.exibirDetalhes());
    }

    private void meusDados() throws NegocioException {
        Console.titulo("MEUS DADOS (Enter mantém)");
        Banda nova = new Banda(logada.getCodigo(), logada.getNome(), logada.getGeneroMusical(),
                logada.getTempoAtividade());
        nova.setNome(Console.pedirOuManter("Nome da banda", logada.getNome(),
                t -> Validacao.nome(t, "Nome da banda", 80)));
        nova.setGeneroMusical(Console.pedirOuManter("Gênero musical", logada.getGeneroMusical(),
                t -> Validacao.nome(t, "Gênero musical", 50)));
        nova.setTempoAtividade(Console.pedirTempoAtividade(logada.getTempoAtividade()));
        nova.setTelefone(Console.pedirOuManter("Telefone", logada.getTelefone(), Validacao::telefone));
        if (bandaBO.alterar(nova)) {
            // só atualiza a sessão depois que o banco aceitou
            logada.setNome(nova.getNome());
            logada.setGeneroMusical(nova.getGeneroMusical());
            logada.setTempoAtividade(nova.getTempoAtividade());
            logada.setTelefone(nova.getTelefone());
            Console.ok("Dados atualizados.");
        } else {
            Console.erro("Não foi possível atualizar.");
        }
    }

    private void integrantes() throws NegocioException {
        Console.titulo("INTEGRANTES");
        List<Musico> membros = bandaBO.procurarPorCodigo(logada).getMembros();
        for (Musico m : membros) {
            Impressora.musico(m);
        }
        System.out.println("\n  1 - Adicionar integrante");
        System.out.println("  2 - Remover integrante");
        System.out.println("  3 - Corrigir nome de integrante");
        System.out.println("  4 - Adicionar instrumento a integrante");
        System.out.println("  5 - Remover instrumento de integrante");
        System.out.println("  0 - Voltar");
        int opcao = Console.lerInt("Opção: ");
        if (opcao == 0) {
            return;
        }
        if (opcao < 1 || opcao > 5) {
            Console.erro("Opção inválida.");
            return;
        }
        boolean ok;
        if (opcao == 1) {
            Musico novo = escolherOuCadastrarMusico();
            if (novo == null) {
                return;
            }
            ok = bandaBO.adicionarMembro(logada, novo);
        } else {
            Integer codigo = Console.lerIntOpcional("Código do integrante (Enter cancela): ");
            if (codigo == null) {
                return;
            }
            Musico musico = membros.stream().filter(m -> m.getCodigo() == codigo).findFirst().orElse(null);
            if (musico == null) {
                Console.erro("Esse músico não integra a sua banda.");
                return;
            }
            if (opcao == 2) {
                if (!Console.confirmar("Remover " + musico.getNome())) {
                    return;
                }
                ok = bandaBO.removerMembro(logada, musico);
            } else if (opcao == 3) {
                musico.setNome(Console.pedirOuManter("Nome", musico.getNome(),
                        t -> Validacao.nomeSemNumeros(t, "Nome do músico", 100)));
                ok = musicoBO.alterar(musico);
            } else {
                Instrumento instrumento = escolherOuCadastrarInstrumento();
                if (instrumento == null) {
                    return;
                }
                ok = opcao == 4 ? musicoBO.adicionarInstrumento(musico, instrumento)
                        : musicoBO.removerInstrumento(musico, instrumento);
            }
        }
        if (ok) {
            Console.ok("Integrantes atualizados.");
        } else {
            Console.erro("Não foi possível atualizar.");
        }
    }

    private void trocarSenha() throws NegocioException {
        String atual = Console.lerSenha("Senha atual: ");
        if (bandaBO.alterarSenha(logada, atual, Console.pedirNovaSenha())) {
            Console.ok("Senha alterada.");
        } else {
            Console.erro("Não foi possível alterar a senha.");
        }
    }

    /** Usa um músico já cadastrado (pode tocar em várias bandas) ou cadastra um novo. */
    static Musico escolherOuCadastrarMusico() throws NegocioException {
        System.out.println("  1 - Músico já cadastrado");
        System.out.println("  2 - Cadastrar novo músico");
        int opcao = Console.lerInt("Opção: ");
        if (opcao == 1) {
            return Selecao.musico();
        }
        if (opcao != 2) {
            Console.erro("Opção inválida.");
            return null;
        }
        Musico musico = new Musico(Console.pedir("Nome do músico",
                t -> Validacao.nomeSemNumeros(t, "Nome do músico", 100)));
        do {
            Instrumento instrumento = escolherOuCadastrarInstrumento();
            if (instrumento != null) {
                musico.adicionarInstrumento(instrumento);
            }
        } while (Console.confirmar("Adicionar outro instrumento"));
        return musicoBO.inserir(musico) ? musico : null;
    }

    private static Instrumento escolherOuCadastrarInstrumento() throws NegocioException {
        System.out.println("  Instrumento: 1 - escolher da lista | 2 - cadastrar novo");
        if (Console.lerInt("Opção: ") != 2) {
            return Selecao.instrumento();
        }
        Instrumento novo = new Instrumento(Console.pedir("Nome do instrumento",
                t -> Validacao.nome(t, "Nome do instrumento", 60)), escolherTipo());
        return instrumentoBO.inserir(novo) ? novo : null;
    }

    private static TipoInstrumento escolherTipo() {
        TipoInstrumento[] tipos = TipoInstrumento.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.println("  " + (i + 1) + " - " + tipos[i].getDescricao());
        }
        while (true) {
            int opcao = Console.lerInt("Tipo: ");
            if (opcao >= 1 && opcao <= tipos.length) {
                return tipos[opcao - 1];
            }
            Console.erro("Escolha um número da lista.");
        }
    }
}
