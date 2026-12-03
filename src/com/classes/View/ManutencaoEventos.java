package com.classes.View;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import com.classes.DTO.Evento;
import com.classes.Excecao.NegocioException;
import com.classes.Util.Datas;
import com.classes.Util.Validacao;

/** Telas de remarcar/alterar e cancelar, iguais para a banda e para o contratante. */
final class ManutencaoEventos {

    /** Quem grava é a BO, que confere se o evento é de quem está logado. */
    interface Acoes {
        boolean alterar(Evento evento, LocalDate data, LocalTime horario, String detalhes) throws NegocioException;

        boolean cancelar(Evento evento, String motivo) throws NegocioException;
    }

    private ManutencaoEventos() {
    }

    static void executar(List<Evento> eventos, Acoes acoes) throws NegocioException {
        System.out.println("\n  1 - Remarcar / alterar horário e detalhes");
        System.out.println("  2 - Cancelar um show");
        System.out.println("  0 - Voltar");
        int opcao = Console.lerInt("Opção: ");
        if (opcao != 1 && opcao != 2) {
            if (opcao != 0) {
                Console.erro("Opção inválida.");
            }
            return;
        }
        Evento evento = escolher(eventos);
        if (evento == null) {
            return;
        }
        System.out.println();
        System.out.println(evento.exibirDetalhes());
        String telefone = evento.getEstabelecimento().getTelefone();
        if (telefone != null) {
            System.out.println("  Contato do contratante: " + Impressora.telefone(telefone));
        }
        if (opcao == 1) {
            System.out.println("\nAperte Enter para manter o valor atual.");
            LocalDate data = Datas.lerData(Console.pedirOuManter("Data (dd/mm/aaaa)",
                    Datas.formatar(evento.getData()), ManutencaoEventos::data));
            LocalTime horario = Datas.lerHora(Console.pedirOuManter("Horário (hh:mm)",
                    Datas.formatar(evento.getHorario()), ManutencaoEventos::hora));
            String detalhes = Console.lerTexto("Detalhes (Enter mantém): ");
            if (acoes.alterar(evento, data, horario, detalhes.isEmpty() ? evento.getDetalhes() : detalhes)) {
                Console.ok("Show atualizado.");
            } else {
                Console.erro("Não foi possível atualizar.");
            }
        } else {
            String motivo = Console.pedir("Motivo do cancelamento", t -> Validacao.nome(t, "Motivo", 200));
            if (!Console.confirmar("Confirmar o cancelamento")) {
                return;
            }
            if (acoes.cancelar(evento, motivo)) {
                Console.ok("Show cancelado. A data ficou livre para a banda.");
            } else {
                Console.erro("Não foi possível cancelar.");
            }
        }
    }

    private static Evento escolher(List<Evento> eventos) {
        Integer codigo = Console.lerIntOpcional("Código do evento (Enter cancela): ");
        if (codigo == null) {
            return null;
        }
        for (Evento e : eventos) {
            if (e.getCodigo() == codigo) {
                return e;
            }
        }
        Console.erro("Código de evento inválido.");
        return null;
    }

    private static String data(String texto) throws NegocioException {
        try {
            Datas.lerData(texto);
            return texto;
        } catch (DateTimeParseException e) {
            throw new NegocioException("Data inválida. Use dd/mm/aaaa.");
        }
    }

    private static String hora(String texto) throws NegocioException {
        try {
            Datas.lerHora(texto);
            return texto;
        } catch (DateTimeParseException e) {
            throw new NegocioException("Horário inválido. Use hh:mm.");
        }
    }
}
