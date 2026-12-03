package com.classes.View;

import com.classes.Excecao.NegocioException;
import com.classes.Util.Validacao;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import com.classes.Util.Datas;

/**
 * Entrada e saída de console (Aula 03). Toda leitura é feita com nextLine() e
 * convertida depois, com tratamento de exceção (Aula 18): o programa não "quebra"
 * quando o usuário digita algo inválido, apenas pergunta de novo.
 */
final class Console {

    private static final Scanner ENTRADA = new Scanner(System.in);

    private Console() {
    }

    static String lerTexto(String pergunta) {
        System.out.print(pergunta);
        return ENTRADA.nextLine().trim();
    }

    /** Lê a senha sem mostrar na tela quando há console real; no IDE, cai para leitura normal. */
    static String lerSenha(String pergunta) {
        java.io.Console console = System.console();
        if (console != null) {
            char[] senha = console.readPassword(pergunta);
            return senha == null ? "" : new String(senha);
        }
        return lerTexto(pergunta);
    }

    /** Validação de um campo: devolve o valor limpo ou explica o problema. */
    interface Regra {
        String aplicar(String texto) throws NegocioException;
    }

    /** Repete a pergunta até o valor ser aceito (não perde o resto do formulário). */
    static String pedir(String pergunta, Regra regra) {
        while (true) {
            try {
                return regra.aplicar(lerTexto(pergunta + ": "));
            } catch (NegocioException e) {
                erro(e.getMessage());
            }
        }
    }

    /** Igual a pedir, mas Enter mantém o valor atual. */
    static String pedirOuManter(String pergunta, String atual, Regra regra) {
        while (true) {
            String texto = lerTexto(pergunta + " [" + (atual == null ? "vazio" : atual) + "]: ");
            if (texto.isEmpty() && atual != null) {
                return atual;
            }
            try {
                return regra.aplicar(texto);
            } catch (NegocioException e) {
                erro(e.getMessage());
            }
        }
    }

    static int pedirTempoAtividade(Integer atual) {
        while (true) {
            Integer anos = lerIntOpcional("Tempo de atividade em anos" + (atual == null ? "" : " [" + atual + "]") + ": ");
            if (anos == null) {
                anos = atual;
            }
            if (anos == null) {
                erro("Informe o tempo de atividade (0 se começou este ano).");
                continue;
            }
            try {
                return Validacao.tempoAtividade(anos);
            } catch (NegocioException e) {
                erro(e.getMessage());
            }
        }
    }

    /** Pede a senha duas vezes até conferir e respeitar o tamanho mínimo. */
    static String pedirNovaSenha() {
        while (true) {
            try {
                String senha = Validacao.senha(lerSenha("Senha (mín. " + Validacao.TAMANHO_MINIMO_SENHA + " caracteres): "));
                if (senha.equals(lerSenha("Repita a senha: "))) {
                    return senha;
                }
                erro("As senhas não conferem.");
            } catch (NegocioException e) {
                erro(e.getMessage());
            }
        }
    }

    static int lerInt(String pergunta) {
        while (true) {
            String texto = lerTexto(pergunta);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                erro("Digite um número inteiro.");
            }
        }
    }

    /** Devolve null se o usuário apenas apertar Enter. */
    static Integer lerIntOpcional(String pergunta) {
        while (true) {
            String texto = lerTexto(pergunta);
            if (texto.isEmpty()) {
                return null;
            }
            try {
                return Integer.valueOf(texto);
            } catch (NumberFormatException e) {
                erro("Digite um número inteiro (ou Enter para cancelar).");
            }
        }
    }

    static LocalDate lerData(String pergunta) {
        while (true) {
            String texto = lerTexto(pergunta);
            try {
                return Datas.lerData(texto);
            } catch (DateTimeParseException e) {
                erro("Data inválida. Use o formato dd/mm/aaaa (ex.: 15/12/2026).");
            }
        }
    }

    static LocalTime lerHora(String pergunta) {
        while (true) {
            String texto = lerTexto(pergunta);
            try {
                return Datas.lerHora(texto);
            } catch (DateTimeParseException e) {
                erro("Horário inválido. Use o formato hh:mm (ex.: 21:30).");
            }
        }
    }

    static boolean confirmar(String pergunta) {
        while (true) {
            String texto = lerTexto(pergunta + " (s/n): ").toLowerCase();
            if (texto.equals("s") || texto.equals("sim")) {
                return true;
            }
            if (texto.equals("n") || texto.equals("nao") || texto.equals("não")) {
                return false;
            }
        }
    }

    static void pausar() {
        lerTexto("\nPressione Enter para continuar...");
    }

    static void titulo(String texto) {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("  " + texto);
        System.out.println("==================================================");
    }

    static void ok(String mensagem) {
        System.out.println("[OK] " + mensagem);
    }

    static void aviso(String mensagem) {
        System.out.println("[!] " + mensagem);
    }

    static void erro(String mensagem) {
        System.out.println("[ERRO] " + mensagem);
    }
}
