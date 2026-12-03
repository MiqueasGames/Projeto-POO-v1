package com.classes.Excecao;

/**
 * Exceção lançada quando uma regra de negócio é violada
 * (ex.: banda indisponível, dado obrigatório em branco, login repetido).
 * A mensagem é pensada para ser exibida diretamente ao usuário.
 */
public class NegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public NegocioException(String mensagem) {
        super(mensagem);
    }
}
