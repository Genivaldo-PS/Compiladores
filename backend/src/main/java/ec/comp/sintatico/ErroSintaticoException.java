package ec.comp.sintatico;

import ec.comp.model.Token;

public class ErroSintaticoException extends RuntimeException {
    private final Token token;

    public ErroSintaticoException(String mensagem, Token token) {
        super(String.format("Erro Sintático [Linha %d, Coluna %d]: %s (encontrado: '%s' [%s])",
                token.getLinha(), token.getColuna(), mensagem, token.getLexema(), token.getTipo()));
        this.token = token;
    }

    public Token getToken() { return token; }
}
