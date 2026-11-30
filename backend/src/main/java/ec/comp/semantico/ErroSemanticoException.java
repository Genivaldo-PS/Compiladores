package ec.comp.semantico;

import ec.comp.model.Token;

public class ErroSemanticoException extends RuntimeException {
    private final Token token;

    public ErroSemanticoException(String mensagem, Token token) {
        super(String.format("Erro Semântico [Linha %d, Coluna %d]: %s (próximo a: '%s')",
                token.getLinha(), token.getColuna(), mensagem, token.getLexema()));
        this.token = token;
    }

    public Token getToken() { return token; }
}
