package com.classes.View;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.classes.DTO.Banda;
import com.classes.DTO.Evento;
import com.classes.DTO.Instrumento;
import com.classes.DTO.Musico;
import com.classes.DTO.StatusEvento;
import com.classes.Util.Datas;

/** Formatação de objetos do modelo para exibição no console. */
final class Impressora {

    private Impressora() {
    }

    static void bandaResumo(Banda b) {
        System.out.printf("  [%d] %s - %s - %d ano(s) de estrada - %d integrante(s)%n",
                b.getCodigo(), b.getNome(), b.getGeneroMusical(), b.getTempoAtividade(), b.getMembros().size());
    }

    /** Ficha completa: membros, instrumentos e participação em outras bandas. */
    static void bandaDetalhes(Banda b) {
        System.out.println();
        System.out.println("  " + b.getNome().toUpperCase());
        System.out.println("  Gênero: " + b.getGeneroMusical() + " | Tempo de atividade: "
                + b.getTempoAtividade() + " ano(s)");
        System.out.println("  Contato: " + telefone(b.getTelefone()));
        System.out.println("  Integrantes (" + b.getMembros().size() + "):");
        for (Musico m : b.getMembros()) {
            System.out.println("    - " + m.getNome() + " | instrumentos: " + instrumentos(m));
            List<String> outras = new ArrayList<String>();
            for (Banda outra : m.listarBandas()) {
                if (!outra.equals(b)) {
                    outras.add(outra.getNome());
                }
            }
            if (!outras.isEmpty()) {
                System.out.println("        também toca em: " + String.join(", ", outras));
            }
        }
        int futuros = 0;
        for (Evento e : b.getAgendaEventos()) {
            if (e.getStatus() == StatusEvento.AGENDADO && !e.getData().isBefore(LocalDate.now())) {
                futuros++;
            }
        }
        System.out.println("  Próximos shows agendados: " + futuros);
    }

    static void musico(Musico m) {
        System.out.println("  [" + m.getCodigo() + "] " + m.getNome());
        System.out.println("      instrumentos: " + instrumentos(m));
        List<String> bandas = new ArrayList<String>();
        for (Banda b : m.listarBandas()) {
            bandas.add(b.getNome());
        }
        System.out.println("      bandas: " + (bandas.isEmpty() ? "nenhuma" : String.join(", ", bandas))
                + (m.participaDeMaisDeUmaBanda() ? "  <-- participa de mais de uma banda" : ""));
    }

    static void instrumento(Instrumento i) {
        System.out.println("  [" + i.getCodigo() + "] " + i.getNome() + " - " + i.getTipo().getDescricao());
    }

    /** Uma linha por evento: data, dia, hora, local, banda e situação. */
    static void eventoLinha(Evento e, boolean mostrarBanda) {
        String situacao;
        if (e.getStatus() == StatusEvento.CANCELADO) {
            situacao = "CANCELADO";
        } else if (e.getData().isBefore(LocalDate.now())) {
            situacao = "realizado";
        } else {
            situacao = "agendado";
        }
        System.out.printf("  [%d] %s (%s) %s | %s - %s%s | %s%n",
                e.getCodigo(), Datas.formatar(e.getData()), Datas.diaDaSemanaCurto(e.getData()),
                Datas.formatar(e.getHorario()), e.getEstabelecimento().getNome(),
                e.getEstabelecimento().getCidade(),
                mostrarBanda ? " | banda: " + e.getBanda().getNome() : "", situacao);
    }

    static String telefone(String digitos) {
        if (digitos == null || digitos.length() < 10) {
            return "não informado";
        }
        int meio = digitos.length() - 4;
        return "(" + digitos.substring(0, 2) + ") " + digitos.substring(2, meio) + "-" + digitos.substring(meio);
    }

    private static String instrumentos(Musico m) {
        List<String> nomes = new ArrayList<String>();
        for (Instrumento i : m.listarInstrumentos()) {
            nomes.add(i.getNome());
        }
        return nomes.isEmpty() ? "-" : String.join(", ", nomes);
    }
}
