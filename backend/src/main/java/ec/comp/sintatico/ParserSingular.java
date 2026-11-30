package ec.comp.sintatico;

import ec.comp.model.Token;
import ec.comp.model.TokenType;
import java.util.List;

public class ParserSingular {
    private final List<Token> tokens;
    private int pos = 0;
    private boolean dentroArgumentosModulo = false;

    public ParserSingular(List<Token> tokens) {
        this.tokens = tokens;
    }

    public void analisar() {
        listaDeclaracoesGlobais();
        modulos();
        corpoPrincipal();
        consumir(TokenType.EOF, "Esperado fim de arquivo após 'FIM'.");
    }

    private void listaDeclaracoesGlobais() {
        while (verificar(TokenType.REGISTRO) || isTipoBase()) {
            if (verificar(TokenType.REGISTRO)) {
                definicaoRegistro();
            } else {
                declaracaoVariavelGlobal();
            }
        }
    }

    private void definicaoRegistro() {
        consumir(TokenType.REGISTRO, "Esperado 'REGISTRO'.");
        consumir(TokenType.ID, "Esperado nome do registro.");
        while (verificar(TokenType.VETOR) || isTipoBase()) {
            declaracaoCampoOuLocal(false);
        }
        consumir(TokenType.FIM_REGISTRO, "Esperado 'FIM_REGISTRO'.");
    }

    private void declaracaoVariavelGlobal() {
        tipoBase();
        consumir(TokenType.ID, "Esperado identificador da variável global.");
        consumir(TokenType.ATRIBUICAO, "Variáveis globais devem ser inicializadas com '<-'.");
        expressao();
    }

    private void modulos() {
        while (verificar(TokenType.MODULO)) {
            declaracaoModulo();
        }
    }

    private void declaracaoModulo() {
        consumir(TokenType.MODULO, "Esperado 'MODULO'.");
        consumir(TokenType.ID, "Esperado nome do módulo.");
        if (coincidir(TokenType.MENOR)) {
            if (!verificar(TokenType.MAIOR)) listaParametros();
            consumir(TokenType.MAIOR, "Esperado '>' após parâmetros do módulo.");
        }
        if (coincidir(TokenType.RETORNA)) tipoBase();
        blocoModulo();
        consumir(TokenType.FIM_MODULO, "Esperado 'FIM_MODULO'.");
    }

    private void listaParametros() {
        do {
            coincidir(TokenType.VETOR);
            tipoBase();
            consumir(TokenType.ID, "Esperado nome do parâmetro.");
            if (coincidir(TokenType.ABRE_COLCHETES)) {
                consumir(TokenType.FECHA_COLCHETES, "Esperado ']' na declaração de parâmetro vetor.");
            }
        } while (coincidir(TokenType.VIRGULA));
    }

    private void corpoPrincipal() {
        consumir(TokenType.INICIO, "Esperado 'INICIO' do programa principal.");
        blocoModulo();
        consumir(TokenType.FIM, "Esperado 'FIM' do programa principal.");
    }

    private void blocoModulo() {
        while (isInicioDeclaracaoLocal()) declaracaoCampoOuLocal(true);
        while (isInicioComando()) comando();
    }

    private void declaracaoCampoOuLocal(boolean permiteInicializacao) {
        if (coincidir(TokenType.VETOR)) {
            tipoBase();
            consumir(TokenType.ID, "Esperado nome do vetor.");
            consumir(TokenType.ABRE_COLCHETES, "Esperado '['.");
            consumir(TokenType.NUMERO_INT, "Esperado tamanho inteiro do vetor.");
            consumir(TokenType.FECHA_COLCHETES, "Esperado ']'.");
            return;
        }
        tipoBase();
        consumir(TokenType.ID, "Esperado identificador da variável.");
        if (permiteInicializacao && coincidir(TokenType.ATRIBUICAO)) expressao();
        while (permiteInicializacao && coincidir(TokenType.VIRGULA)) {
            consumir(TokenType.ID, "Esperado identificador após ','.");
            if (coincidir(TokenType.ATRIBUICAO)) expressao();
        }
    }

    private void comando() {
        if (verificar(TokenType.PARA)) estruturaPara();
        else if (verificar(TokenType.SE)) estruturaSe();
        else if (verificar(TokenType.ENQUANTO)) estruturaEnquanto();
        else if (coincidir(TokenType.ESCREVER)) expressao();
        else if (coincidir(TokenType.LER)) acessoVariavel();
        else if (verificar(TokenType.CHAMAR)) chamadaModulo();
        else if (coincidir(TokenType.RETORNA)) expressao();
        else if (verificar(TokenType.ID)) {
            acessoVariavel();
            if (coincidir(TokenType.ATRIBUICAO)) expressao();
            else if (!coincidir(TokenType.INCREMENTO, TokenType.DECREMENTO))
                throw new ErroSintaticoException("Esperado '<-', '++' ou '--'.", atual());
        } else {
            throw new ErroSintaticoException("Comando inválido.", atual());
        }
    }

    private void estruturaPara() {
        consumir(TokenType.PARA, "Esperado '#'.");
        consumir(TokenType.ID, "Esperado variável de controle.");
        consumir(TokenType.ATRIBUICAO, "Esperado '<-'.");
        expressao();
        consumir(TokenType.DE, "Esperado 'DE'.");
        expressao();
        consumir(TokenType.ATE, "Esperado 'ATE'.");
        expressao();
        while (isInicioComando()) comando();
        consumir(TokenType.FIM_PARA, "Esperado 'FIM_#'.");
    }

    private void estruturaSe() {
        consumir(TokenType.SE, "Esperado '?'.");
        expressao();
        while (isInicioComando()) comando();
        if (coincidir(TokenType.SENAO)) {
            while (isInicioComando()) comando();
        }
        consumir(TokenType.FIM_SE, "Esperado 'FIM_?'.");
    }

    private void estruturaEnquanto() {
        consumir(TokenType.ENQUANTO, "Esperado '@'.");
        expressao();
        while (isInicioComando()) comando();
        consumir(TokenType.FIM_ENQUANTO, "Esperado 'FIM_@'.");
    }

    private void chamadaModulo() {
        consumir(TokenType.CHAMAR, "Esperado 'chamar'.");
        consumir(TokenType.ID, "Esperado nome do módulo.");
        consumir(TokenType.MENOR, "Esperado '<'.");
        boolean anterior = dentroArgumentosModulo;
        dentroArgumentosModulo = true;
        if (!verificar(TokenType.MAIOR)) {
            do { expressao(); } while (coincidir(TokenType.VIRGULA));
        }
        dentroArgumentosModulo = anterior;
        consumir(TokenType.MAIOR, "Esperado '>'.");
    }

    private void expressao() {
        expressaoRelacional();
        while (coincidir(TokenType.E, TokenType.OU, TokenType.XOU)) expressaoRelacional();
    }

    private void expressaoRelacional() {
        expressaoConcat();
        while (coincidir(TokenType.IGUAL, TokenType.DIFERENTE, TokenType.MENOR,
                TokenType.MENOR_IGUAL, TokenType.MAIOR_IGUAL) || (!dentroArgumentosModulo && coincidir(TokenType.MAIOR))) expressaoConcat();
    }

    private void expressaoConcat() {
        expressaoSimples();
        while (coincidir(TokenType.CONCATENACAO)) expressaoSimples();
    }

    private void expressaoSimples() {
        termo();
        while (coincidir(TokenType.SOMA, TokenType.SUBTRACAO)) termo();
    }

    private void termo() {
        fator();
        while (coincidir(TokenType.MULTIPLICACAO, TokenType.DIVISAO_REAL,
                TokenType.DIVISAO_INTEIRA, TokenType.MODULO_OP, TokenType.EXPONENCIACAO)) fator();
    }

    private void fator() {
        if (coincidir(TokenType.NAO, TokenType.SUBTRACAO)) fator();
        else if (coincidir(TokenType.NUMERO_INT, TokenType.NUMERO_REAL, TokenType.TEXTO, TokenType.CARACTERE)) {}
        else if (verificar(TokenType.CHAMAR)) chamadaModulo();
        else if (verificar(TokenType.ID)) acessoVariavel();
        else if (coincidir(TokenType.ABRE_PARENTESES)) {
            expressao();
            consumir(TokenType.FECHA_PARENTESES, "Esperado ')'.");
        } else throw new ErroSintaticoException("Expressão inesperada.", atual());
    }

    private void acessoVariavel() {
        consumir(TokenType.ID, "Esperado identificador.");
        if (coincidir(TokenType.ABRE_COLCHETES)) { expressao(); consumir(TokenType.FECHA_COLCHETES, "Esperado ']'."); }
        if (coincidir(TokenType.ABRE_CHAVES)) { consumir(TokenType.ID, "Esperado campo."); consumir(TokenType.FECHA_CHAVES, "Esperado '}'."); }
        if (coincidir(TokenType.ABRE_COLCHETES)) { expressao(); consumir(TokenType.FECHA_COLCHETES, "Esperado ']'."); }
    }

    private void tipoBase() {
        if (!coincidir(TokenType.INT, TokenType.REAL, TokenType.TXT, TokenType.LOG, TokenType.CAR, TokenType.ID))
            throw new ErroSintaticoException("Tipo inválido.", atual());
    }

    private boolean isTipoBase() {
        return verificar(TokenType.INT) || verificar(TokenType.REAL) || verificar(TokenType.TXT)
                || verificar(TokenType.LOG) || verificar(TokenType.CAR) || verificar(TokenType.ID);
    }

    private boolean isInicioDeclaracaoLocal() {
        if (verificar(TokenType.VETOR) || verificar(TokenType.INT) || verificar(TokenType.REAL)
                || verificar(TokenType.TXT) || verificar(TokenType.LOG) || verificar(TokenType.CAR)) return true;
        return verificar(TokenType.ID) && proximo().getTipo() == TokenType.ID;
    }

    private boolean isInicioComando() {
        return verificar(TokenType.PARA) || verificar(TokenType.SE) || verificar(TokenType.ENQUANTO)
                || verificar(TokenType.ESCREVER) || verificar(TokenType.LER) || verificar(TokenType.CHAMAR)
                || verificar(TokenType.RETORNA) || (verificar(TokenType.ID) && proximo().getTipo() != TokenType.ID);
    }

    private boolean coincidir(TokenType... tipos) {
        for (TokenType tipo : tipos) { if (verificar(tipo)) { avancar(); return true; } }
        return false;
    }

    private boolean verificar(TokenType tipo) { return atual().getTipo() == tipo; }
    private Token avancar() { if (pos < tokens.size() - 1) pos++; return tokens.get(pos - 1); }
    private Token atual() { return tokens.get(pos); }
    private Token proximo() { return (pos + 1 < tokens.size()) ? tokens.get(pos + 1) : atual(); }
    private Token consumir(TokenType tipo, String msg) { if (verificar(tipo)) return avancar(); throw new ErroSintaticoException(msg, atual()); }
}
