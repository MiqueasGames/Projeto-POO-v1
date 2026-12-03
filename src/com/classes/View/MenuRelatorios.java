package com.classes.View;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.List;

import com.classes.BO.RelatorioBO;
import com.classes.DTO.ItemRelatorio;
import com.classes.Excecao.NegocioException;

/** Relatórios e gráficos extraídos do banco, com exportação para CSV (abre no Excel/Planilhas). */
class MenuRelatorios {

    private final RelatorioBO relatorioBO = new RelatorioBO();

    void executar() {
        boolean voltar = false;
        while (!voltar) {
            Console.titulo("RELATÓRIOS E GRÁFICOS");
            System.out.println("  1 - Shows por mês");
            System.out.println("  2 - Shows por dia da semana");
            System.out.println("  3 - Shows por cidade");
            System.out.println("  4 - Shows por estabelecimento");
            System.out.println("  5 - Ranking de bandas (shows agendados)");
            System.out.println("  6 - Eventos agendados x cancelados");
            System.out.println("  7 - Bandas por gênero musical");
            System.out.println("  8 - Músicos por instrumento");
            System.out.println("  9 - Músicos que tocam em mais de uma banda");
            System.out.println("  0 - Voltar");
            int opcao = Console.lerInt("Opção: ");
            try {
                switch (opcao) {
                    case 1:
                        int ano = lerAno();
                        mostrar("Shows por mês em " + ano, "Mês", "Shows", relatorioBO.eventosPorMes(ano));
                        break;
                    case 2:
                        mostrar("Shows por dia da semana", "Dia", "Shows", relatorioBO.eventosPorDiaDaSemana());
                        break;
                    case 3:
                        mostrar("Shows por cidade", "Cidade", "Shows", relatorioBO.eventosPorCidade());
                        break;
                    case 4:
                        mostrar("Shows por estabelecimento", "Estabelecimento", "Shows",
                                relatorioBO.eventosPorEstabelecimento());
                        break;
                    case 5:
                        mostrar("Ranking de bandas", "Banda", "Shows", relatorioBO.eventosPorBanda());
                        break;
                    case 6:
                        mostrar("Eventos agendados x cancelados", "Situação", "Eventos",
                                relatorioBO.eventosPorStatus());
                        break;
                    case 7:
                        mostrar("Bandas por gênero musical", "Gênero", "Bandas", relatorioBO.bandasPorGenero());
                        break;
                    case 8:
                        mostrar("Músicos por instrumento", "Instrumento", "Músicos",
                                relatorioBO.musicosPorInstrumento());
                        break;
                    case 9:
                        mostrar("Músicos que tocam em mais de uma banda", "Músico", "Bandas",
                                relatorioBO.musicosEmVariasBandas());
                        break;
                    case 0:
                        voltar = true;
                        break;
                    default:
                        Console.erro("Opção inválida.");
                }
            } catch (NegocioException e) {
                Console.erro(e.getMessage());
            }
            if (!voltar) {
                Console.pausar();
            }
        }
    }

    private int lerAno() {
        Integer ano = Console.lerIntOpcional("Ano (Enter = " + LocalDate.now().getYear() + "): ");
        return ano == null ? LocalDate.now().getYear() : ano;
    }

    private void mostrar(String titulo, String colRotulo, String colValor, List<ItemRelatorio> itens) {
        Console.titulo(titulo.toUpperCase());
        if (itens.isEmpty()) {
            Console.aviso("Sem dados para este relatório.");
            return;
        }
        int total = 0;
        for (ItemRelatorio item : itens) {
            total += item.getValor();
        }
        Grafico.barras(itens);
        System.out.println("  Total: " + total);
        if (Console.confirmar("\nExportar para CSV")) {
            exportarCsv(titulo, colRotulo, colValor, itens);
        }
    }

    private void exportarCsv(String titulo, String colRotulo, String colValor, List<ItemRelatorio> itens) {
        try {
            Path pasta = Paths.get("relatorios");
            Files.createDirectories(pasta);
            String nomeArquivo = Normalizer.normalize(titulo.toLowerCase(), Normalizer.Form.NFD)
                    .replaceAll("\\p{M}", "").replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "") + ".csv";
            Path arquivo = pasta.resolve(nomeArquivo);

            StringBuilder csv = new StringBuilder("\uFEFF"); // BOM: o Excel reconhece os acentos
            csv.append(colRotulo).append(';').append(colValor).append("\r\n");
            for (ItemRelatorio item : itens) {
                csv.append('"').append(item.getRotulo().replace("\"", "\"\"")).append("\";")
                   .append(item.getValor()).append("\r\n");
            }
            Files.write(arquivo, csv.toString().getBytes(StandardCharsets.UTF_8));
            Console.ok("Arquivo gerado: " + arquivo.toAbsolutePath());
        } catch (IOException e) {
            Console.erro("Não foi possível gravar o arquivo: " + e.getMessage());
        }
    }
}
