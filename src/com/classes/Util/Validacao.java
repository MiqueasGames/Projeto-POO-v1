package com.classes.Util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import com.classes.Excecao.NegocioException;

/** Validações reutilizadas pelas classes BO. */
public final class Validacao {

    private Validacao() {
    }

    /** Remove espaços nas pontas e devolve texto não vazio, ou lança exceção com o nome do campo. */
    public static String obrigatorio(String valor, String campo, int tamanhoMaximo) throws NegocioException {
        if (valor == null || valor.isBlank()) {
            throw new NegocioException("O campo \"" + campo + "\" é obrigatório.");
        }
        String limpo = valor.trim();
        if (limpo.length() > tamanhoMaximo) {
            throw new NegocioException("O campo \"" + campo + "\" aceita no máximo " + tamanhoMaximo + " caracteres.");
        }
        return limpo;
    }

    /** Campo opcional: devolve null se vazio. */
    public static String opcional(String valor, String campo, int tamanhoMaximo) throws NegocioException {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return obrigatorio(valor, campo, tamanhoMaximo);
    }

    public static final int TAMANHO_MINIMO_SENHA = 6;
    public static final int TEMPO_MAXIMO_ATIVIDADE = 100;

    /** Texto obrigatório que precisa ter letras (não aceita só números ou símbolos). */
    public static String nome(String valor, String campo, int tamanhoMaximo) throws NegocioException {
        String limpo = obrigatorio(valor, campo, tamanhoMaximo).replaceAll("\\s+", " ");
        if (limpo.length() < 2 || !limpo.matches(".*\\p{L}.*")) {
            throw new NegocioException("O campo \"" + campo + "\" precisa ter letras (mínimo 2 caracteres).");
        }
        return limpo;
    }

    /** Nome de pessoa ou cidade: letras, espaços, ponto, apóstrofo e hífen. */
    public static String nomeSemNumeros(String valor, String campo, int tamanhoMaximo) throws NegocioException {
        String limpo = nome(valor, campo, tamanhoMaximo);
        if (!limpo.matches("[\\p{L}\\p{M} .'-]+")) {
            throw new NegocioException("O campo \"" + campo + "\" não aceita números nem símbolos.");
        }
        return limpo;
    }

    /** Aceita (47) 99999-0000 e variações; devolve só os dígitos (DDD + número). */
    public static String telefone(String valor) throws NegocioException {
        String limpo = obrigatorio(valor, "Telefone", 20);
        String digitos = limpo.replaceAll("[ ()-]", "");
        if (!digitos.matches("[1-9][0-9]{9,10}")) {
            throw new NegocioException("Telefone inválido. Informe DDD + número, ex.: (47) 99999-0000.");
        }
        return digitos;
    }

    public static String login(String valor) throws NegocioException {
        String limpo = obrigatorio(valor, "Login", 40).toLowerCase();
        if (!limpo.matches("[a-z0-9._-]{3,40}") || !limpo.matches(".*[a-z].*")) {
            throw new NegocioException("Login inválido: use de 3 a 40 caracteres (letras sem acento, números, "
                    + "ponto, hífen ou _), com pelo menos uma letra.");
        }
        return limpo;
    }

    public static String senha(String valor) throws NegocioException {
        if (valor == null || valor.isBlank() || valor.length() < TAMANHO_MINIMO_SENHA) {
            throw new NegocioException("A senha deve ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
        return valor;
    }

    public static int tempoAtividade(int anos) throws NegocioException {
        if (anos < 0 || anos > TEMPO_MAXIMO_ATIVIDADE) {
            throw new NegocioException("O tempo de atividade deve ficar entre 0 e " + TEMPO_MAXIMO_ATIVIDADE + " anos.");
        }
        return anos;
    }

    /** Data e hora de um show: no futuro e em até 2 anos. */
    public static void quando(LocalDate data, LocalTime horario) throws NegocioException {
        if (data == null || horario == null) {
            throw new NegocioException("Informe a data e o horário do evento.");
        }
        if (LocalDateTime.of(data, horario).isBefore(LocalDateTime.now())) {
            throw new NegocioException("Essa data e horário já passaram.");
        }
        if (data.isAfter(LocalDate.now().plusYears(2))) {
            throw new NegocioException("Só é possível agendar com até 2 anos de antecedência.");
        }
    }

    /**
     * Os DAOs devolvem null quando a consulta falha (o erro já foi impresso).
     * Aqui isso vira uma mensagem clara para o usuário.
     */
    public static <T> List<T> consultaOk(List<T> lista) throws NegocioException {
        if (lista == null) {
            throw new NegocioException("Não foi possível consultar o banco de dados. Verifique a conexão.");
        }
        return lista;
    }
}
