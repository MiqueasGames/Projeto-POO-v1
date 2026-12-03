package com.classes.View;

import java.sql.Connection;
import java.sql.Statement;
import java.util.NoSuchElementException;

import com.classes.BO.BandaBO;
import com.classes.BO.EstabelecimentoBO;
import com.classes.Conexao.Conexao;
import com.classes.DTO.Banda;
import com.classes.DTO.Estabelecimento;
import com.classes.DTO.Musico;
import com.classes.Excecao.NegocioException;
import com.classes.Util.Validacao;

/** Ponto de entrada: duas frentes de acesso, a da banda e a de quem contrata. */
public class Main {

    private static final int MAXIMO_TENTATIVAS = 3;

    private static final BandaBO bandaBO = new BandaBO();
    private static final EstabelecimentoBO contratanteBO = new EstabelecimentoBO();

    public static void main(String[] args) {
        System.out.println("AGENDA DE BANDAS AUTORAIS - RIO DO SUL E REGIÃO");

        if (!Conexao.testar()) {
            System.out.println("\nNão foi possível conectar ao MySQL (" + Conexao.destino() + ").");
            System.out.println("Confira, nesta ordem:");
            System.out.println("  1) o servidor MySQL está ligado (o Workbench conecta nele?);");
            System.out.println("  2) usuário e senha do arquivo banco.properties são os mesmos do Workbench;");
            System.out.println("  3) o script banco/00_workbench_tudo_em_um.sql foi executado no Workbench;");
            System.out.println("  4) o driver mysql-connector-j (.jar) está na pasta lib/.");
            return;
        }
        if (!bancoAtualizado()) {
            System.out.println("\nO banco está na versão antiga. No Workbench, execute UMA vez o script");
            System.out.println("banco/04_atualizar_banco_existente.sql (mantém os dados).");
            return;
        }

        try {
            boolean sair = false;
            while (!sair) {
                Console.titulo("ACESSO");
                System.out.println("  1 - Sou uma BANDA");
                System.out.println("  2 - Quero CONTRATAR uma banda");
                System.out.println("  0 - Encerrar programa");
                switch (Console.lerInt("Opção: ")) {
                    case 1: acesso(true); break;
                    case 2: acesso(false); break;
                    case 0: sair = true; break;
                    default: Console.erro("Opção inválida.");
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada encerrada.");
        }
        System.out.println("Programa encerrado.");
    }

    private static boolean bancoAtualizado() {
        try (Connection conn = Conexao.conectar(); Statement st = conn.createStatement()) {
            st.executeQuery("SELECT b.login, e.local, s.telefone FROM banda b, evento e, estabelecimento s LIMIT 0")
              .close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static void acesso(boolean banda) {
        Console.titulo(banda ? "ÁREA DA BANDA" : "ÁREA DO CONTRATANTE");
        System.out.println("  1 - Entrar");
        System.out.println("  2 - Criar cadastro");
        System.out.println("  0 - Voltar");
        try {
            switch (Console.lerInt("Opção: ")) {
                case 1: entrar(banda); break;
                case 2:
                    if (banda) {
                        cadastrarBanda();
                    } else {
                        cadastrarContratante();
                    }
                    break;
                case 0: break;
                default: Console.erro("Opção inválida.");
            }
        } catch (NegocioException e) {
            Console.erro(e.getMessage());
        }
    }

    private static void entrar(boolean banda) {
        for (int tentativa = 1; tentativa <= MAXIMO_TENTATIVAS; tentativa++) {
            String login = Console.lerTexto("Login: ");
            String senha = Console.lerSenha("Senha: ");
            if (banda) {
                Banda logada = bandaBO.autenticar(login, senha);
                if (logada != null) {
                    new MenuBanda(logada).executar();
                    return;
                }
            } else {
                Estabelecimento logado = contratanteBO.autenticar(login, senha);
                if (logado != null) {
                    new MenuPrincipal(logado).executar();
                    return;
                }
            }
            Console.erro("Login ou senha inválidos (" + tentativa + "/" + MAXIMO_TENTATIVAS + ").");
        }
    }

    private static void cadastrarContratante() throws NegocioException {
        Console.titulo("NOVO CONTRATANTE");
        Estabelecimento est = new Estabelecimento();
        est.setNome(Console.pedir("Seu nome ou do estabelecimento", t -> Validacao.nome(t, "Nome", 100)));
        est.setCidade(Console.pedir("Cidade", t -> Validacao.nomeSemNumeros(t, "Cidade", 60)));
        est.setEndereco(Console.pedir("Endereço", t -> Validacao.nome(t, "Endereço", 150)));
        est.setTelefone(Console.pedir("Telefone com DDD", Validacao::telefone));
        est.setLogin(Console.pedir("Login desejado", Validacao::login));
        if (contratanteBO.inserir(est, Console.pedirNovaSenha())) {
            Console.ok("Cadastro realizado! Agora você já pode entrar.");
        } else {
            Console.erro("Não foi possível concluir o cadastro.");
        }
    }

    private static void cadastrarBanda() throws NegocioException {
        Console.titulo("NOVA BANDA");
        Banda banda = new Banda();
        banda.setNome(Console.pedir("Nome da banda", t -> Validacao.nome(t, "Nome da banda", 80)));
        banda.setLogin(Console.pedir("Login desejado", Validacao::login));
        bandaBO.conferirDisponiveis(banda.getNome(), banda.getLogin());
        banda.setGeneroMusical(Console.pedir("Gênero musical", t -> Validacao.nome(t, "Gênero musical", 50)));
        banda.setTempoAtividade(Console.pedirTempoAtividade(null));
        banda.setTelefone(Console.pedir("Telefone de contato com DDD", Validacao::telefone));
        banda.definirSenha(Console.pedirNovaSenha());

        System.out.println("\nAgora os integrantes (pelo menos um).");
        do {
            Musico musico = MenuBanda.escolherOuCadastrarMusico();
            if (musico != null) {
                banda.adicionarMembro(musico);
                Console.ok(musico.getNome() + " incluído.");
            }
        } while (Console.confirmar("Adicionar outro integrante"));

        if (bandaBO.inserir(banda)) {
            Console.ok("Banda cadastrada! Agora você já pode entrar.");
        } else {
            Console.erro("Não foi possível concluir o cadastro.");
        }
    }
}
