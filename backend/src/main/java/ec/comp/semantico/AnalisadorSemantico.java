package ec.comp.semantico;

import ec.comp.model.Token;
import ec.comp.model.TokenType;
import java.util.ArrayList;
import java.util.List;

public class AnalisadorSemantico {
    private final List<Token> tokens;
    private int pos = 0;
    private TabelaSimbolos escopoAtual;
    private boolean dentroArgumentosModulo = false;
    private String tipoRetornoModuloAtual = null;

    public AnalisadorSemantico(List<Token> tokens) {
        this.tokens = tokens;
        this.escopoAtual = new TabelaSimbolos(null);
    }

    public TabelaSimbolos analisar() {
        while (verificar(TokenType.REGISTRO) || isTipoBase()) {
            if (verificar(TokenType.REGISTRO)) definicaoRegistro();
            else declaracaoGlobal();
        }
        while (verificar(TokenType.MODULO)) {
            declaracaoModulo();
        }
        consumir(TokenType.INICIO);
        entrarEscopo();
        bloco();
        sairEscopo();
        consumir(TokenType.FIM);
        return escopoAtual;
    }

    private void entrarEscopo() { escopoAtual = new TabelaSimbolos(escopoAtual); }
    private void sairEscopo() { if (escopoAtual.getEscopoPai() != null) escopoAtual = escopoAtual.getEscopoPai(); }

    private void definicaoRegistro() {
        consumir(TokenType.REGISTRO);
        Token nomeReg = consumir(TokenType.ID);
        Simbolo reg = new Simbolo(nomeReg.getLexema(), Simbolo.Categoria.REGISTRO, nomeReg.getLexema());
        while (verificar(TokenType.VETOR) || isTipoBase()) {
            boolean isVetor = coincidir(TokenType.VETOR);
            String tipoCampo = lerTipoValido();
            Token nomeCampo = consumir(TokenType.ID);
            if (isVetor) {
                consumir(TokenType.ABRE_COLCHETES);
                consumir(TokenType.NUMERO_INT);
                consumir(TokenType.FECHA_COLCHETES);
            }
            if (reg.getCamposRegistro().containsKey(nomeCampo.getLexema())) {
                throw new ErroSemanticoException("Campo '" + nomeCampo.getLexema() + "' duplicado no registro '" + nomeReg.getLexema() + "'.", nomeCampo);
            }
            reg.getCamposRegistro().put(nomeCampo.getLexema(),
                    new Simbolo(nomeCampo.getLexema(), isVetor ? Simbolo.Categoria.VETOR : Simbolo.Categoria.VARIAVEL, tipoCampo));
        }
        consumir(TokenType.FIM_REGISTRO);
        escopoAtual.definir(reg, nomeReg);
    }

    private void declaracaoGlobal() {
        String tipo = lerTipoValido();
        Token id = consumir(TokenType.ID);
        consumir(TokenType.ATRIBUICAO);
        Token tokExpr = atual();
        String tipoExpr = expressao();
        validarAtribuicao(tipo, tipoExpr, tokExpr);
        escopoAtual.definir(new Simbolo(id.getLexema(), Simbolo.Categoria.VARIAVEL, tipo), id);
    }

    private void declaracaoModulo() {
        consumir(TokenType.MODULO);
        Token nomeMod = consumir(TokenType.ID);
        List<Simbolo> params = new ArrayList<>();
        if (coincidir(TokenType.MENOR)) {
            if (!verificar(TokenType.MAIOR)) {
                do {
                    boolean isVetor = coincidir(TokenType.VETOR);
                    String tipoParam = lerTipoValido();
                    Token nomeParam = consumir(TokenType.ID);
                    if (coincidir(TokenType.ABRE_COLCHETES)) {
                        consumir(TokenType.FECHA_COLCHETES);
                        isVetor = true;
                    }
                    params.add(new Simbolo(nomeParam.getLexema(),
                            isVetor ? Simbolo.Categoria.VETOR : Simbolo.Categoria.VARIAVEL, tipoParam));
                } while (coincidir(TokenType.VIRGULA));
            }
            consumir(TokenType.MAIOR);
        }
        String retorno = coincidir(TokenType.RETORNA) ? lerTipoValido() : "VAZIO";
        Simbolo mod = new Simbolo(nomeMod.getLexema(), Simbolo.Categoria.MODULO, retorno);
        mod.getParametrosModulo().addAll(params);
        escopoAtual.definir(mod, nomeMod);

        entrarEscopo();
        tipoRetornoModuloAtual = retorno;
        for (Simbolo p : params) escopoAtual.definir(p, nomeMod);
        bloco();
        tipoRetornoModuloAtual = null;
        sairEscopo();
        consumir(TokenType.FIM_MODULO);
    }

    private void bloco() {
        while (isInicioDeclaracaoLocal()) declaracaoLocal();
        while (isInicioComando()) comando();
    }

    private void declaracaoLocal() {
        if (coincidir(TokenType.VETOR)) {
            String tipo = lerTipoValido();
            Token id = consumir(TokenType.ID);
            consumir(TokenType.ABRE_COLCHETES);
            consumir(TokenType.NUMERO_INT);
            consumir(TokenType.FECHA_COLCHETES);
            escopoAtual.definir(new Simbolo(id.getLexema(), Simbolo.Categoria.VETOR, tipo), id);
            return;
        }
        String tipo = lerTipoValido();
        do {
            Token id = consumir(TokenType.ID);
            escopoAtual.definir(new Simbolo(id.getLexema(), Simbolo.Categoria.VARIAVEL, tipo), id);
            if (coincidir(TokenType.ATRIBUICAO)) {
                Token tokExpr = atual();
                validarAtribuicao(tipo, expressao(), tokExpr);
            }
        } while (coincidir(TokenType.VIRGULA));
    }

    private void comando() {
        if (coincidir(TokenType.PARA)) {
            Token id = consumir(TokenType.ID);
            Simbolo s = resolverObrigatorio(id);
            if (!s.getTipo().equals("INT")) throw new ErroSemanticoException("Variável de controle do laço '#' deve ser INT.", id);
            consumir(TokenType.ATRIBUICAO);
            validarAtribuicao("INT", expressao(), id);
            consumir(TokenType.DE);
            validarAtribuicao("INT", expressao(), id);
            consumir(TokenType.ATE);
            validarAtribuicao("INT", expressao(), id);
            while (isInicioComando()) comando();
            consumir(TokenType.FIM_PARA);
        } else if (coincidir(TokenType.SE)) {
            expressao();
            while (isInicioComando()) comando();
            if (coincidir(TokenType.SENAO)) while (isInicioComando()) comando();
            consumir(TokenType.FIM_SE);
        } else if (coincidir(TokenType.ENQUANTO)) {
            expressao();
            while (isInicioComando()) comando();
            consumir(TokenType.FIM_ENQUANTO);
        } else if (coincidir(TokenType.ESCREVER)) {
            expressao();
        } else if (coincidir(TokenType.LER)) {
            acessoVariavel();
        } else if (verificar(TokenType.CHAMAR)) {
            chamadaModulo();
        } else if (verificar(TokenType.RETORNA)) {
            Token tokRet = consumir(TokenType.RETORNA);
            String tipoRet = expressao();
            if (tipoRetornoModuloAtual == null || tipoRetornoModuloAtual.equals("VAZIO"))
                throw new ErroSemanticoException("Comando RETORNA inválido neste contexto.", tokRet);
            validarAtribuicao(tipoRetornoModuloAtual, tipoRet, tokRet);
        } else if (verificar(TokenType.ID)) {
            Token tokAlvo = atual();
            String tipoAlvo = acessoVariavel();
            if (coincidir(TokenType.ATRIBUICAO)) {
                validarAtribuicao(tipoAlvo, expressao(), tokAlvo);
            } else if (coincidir(TokenType.INCREMENTO, TokenType.DECREMENTO)) {
                if (!tipoAlvo.equals("INT") && !tipoAlvo.equals("REAL"))
                    throw new ErroSemanticoException("Operador '++'/'--' exige tipo numérico.", tokAlvo);
            }
        }
    }

    private String chamadaModulo() {
        consumir(TokenType.CHAMAR);
        Token nomeMod = consumir(TokenType.ID);
        Simbolo mod = resolverObrigatorio(nomeMod);
        if (mod.getCategoria() != Simbolo.Categoria.MODULO)
            throw new ErroSemanticoException("'" + nomeMod.getLexema() + "' não é um módulo.", nomeMod);
        consumir(TokenType.MENOR);
        boolean ant = dentroArgumentosModulo;
        dentroArgumentosModulo = true;
        List<String> args = new ArrayList<>();
        if (!verificar(TokenType.MAIOR)) {
            do { args.add(expressao()); } while (coincidir(TokenType.VIRGULA));
        }
        dentroArgumentosModulo = ant;
        consumir(TokenType.MAIOR);

        if (args.size() != mod.getParametrosModulo().size())
            throw new ErroSemanticoException("Qtd. de argumentos incorreta para '" + mod.getNome() + "'.", nomeMod);
        for (int i = 0; i < args.size(); i++) {
            Simbolo param = mod.getParametrosModulo().get(i);
            String esperado = (param.getCategoria() == Simbolo.Categoria.VETOR ? "VETOR_" : "") + param.getTipo();
            validarAtribuicao(esperado, args.get(i), nomeMod);
        }
        return mod.getTipo();
    }

    private String expressao() {
        String t = expressaoRelacional();
        while (coincidir(TokenType.E, TokenType.OU, TokenType.XOU)) { expressaoRelacional(); t = "LOG"; }
        return t;
    }

    private String expressaoRelacional() {
        String t = expressaoConcat();
        while (coincidir(TokenType.IGUAL, TokenType.DIFERENTE, TokenType.MENOR, TokenType.MENOR_IGUAL, TokenType.MAIOR_IGUAL) || (!dentroArgumentosModulo && coincidir(TokenType.MAIOR))) { expressaoConcat(); t = "LOG"; }
        return t;
    }

    private String expressaoConcat() {
        String t = expressaoSimples();
        while (coincidir(TokenType.CONCATENACAO)) { expressaoSimples(); t = "TXT"; }
        return t;
    }

    private String expressaoSimples() {
        String t = termo();
        while (verificar(TokenType.SOMA) || verificar(TokenType.SUBTRACAO)) {
            Token op = avancar(); String dir = termo();
            if ((!t.equals("INT") && !t.equals("REAL")) || (!dir.equals("INT") && !dir.equals("REAL"))) throw new ErroSemanticoException("Operação aritmética exige números.", op);
            t = (t.equals("REAL") || dir.equals("REAL")) ? "REAL" : "INT";
        }
        return t;
    }

    private String termo() {
        String t = fator();
        while (verificar(TokenType.MULTIPLICACAO) || verificar(TokenType.DIVISAO_REAL) || verificar(TokenType.DIVISAO_INTEIRA) || verificar(TokenType.MODULO_OP) || verificar(TokenType.EXPONENCIACAO)) {
            Token op = avancar(); String dir = fator();
            if ((!t.equals("INT") && !t.equals("REAL")) || (!dir.equals("INT") && !dir.equals("REAL"))) throw new ErroSemanticoException("Operador matemático exige números.", op);
            t = (op.getTipo() == TokenType.DIVISAO_REAL || t.equals("REAL") || dir.equals("REAL")) ? "REAL" : "INT";
        }
        return t;
    }
    private String fator() {
        if (coincidir(TokenType.NAO)) { fator(); return "LOG"; }
        if (coincidir(TokenType.SUBTRACAO)) return fator();
        if (coincidir(TokenType.NUMERO_INT)) return "INT";
        if (coincidir(TokenType.NUMERO_REAL)) return "REAL";
        if (coincidir(TokenType.TEXTO)) return "TXT";
        if (coincidir(TokenType.CARACTERE)) return "CAR";
        if (verificar(TokenType.CHAMAR)) return chamadaModulo();
        if (verificar(TokenType.ID)) return acessoVariavel();
        if (coincidir(TokenType.ABRE_PARENTESES)) { String t = expressao(); consumir(TokenType.FECHA_PARENTESES); return t; }
        return "VAZIO";
    }

    private String acessoVariavel() {
        Token id = consumir(TokenType.ID);
        Simbolo s = resolverObrigatorio(id);
        String tipoAtual = s.getTipo();
        boolean ehVetor = (s.getCategoria() == Simbolo.Categoria.VETOR);
        if (coincidir(TokenType.ABRE_COLCHETES)) {
            if (!ehVetor) throw new ErroSemanticoException("Não é vetor.", id);
            if (!expressao().equals("INT")) throw new ErroSemanticoException("Índice deve ser INT.", id);
            consumir(TokenType.FECHA_COLCHETES); ehVetor = false;
        }
        if (coincidir(TokenType.ABRE_CHAVES)) {
            if (ehVetor) throw new ErroSemanticoException("Indexe o vetor antes do campo.", id);
            Simbolo defReg = escopoAtual.resolver(tipoAtual);
            if (defReg == null || defReg.getCategoria() != Simbolo.Categoria.REGISTRO) throw new ErroSemanticoException("Não é REGISTRO.", id);
            Token campo = consumir(TokenType.ID);
            Simbolo simCampo = defReg.getCamposRegistro().get(campo.getLexema());
            if (simCampo == null) throw new ErroSemanticoException("Campo inexistente.", campo);
            consumir(TokenType.FECHA_CHAVES); tipoAtual = simCampo.getTipo(); ehVetor = (simCampo.getCategoria() == Simbolo.Categoria.VETOR);
        }
        if (coincidir(TokenType.ABRE_COLCHETES)) {
            if (!ehVetor) throw new ErroSemanticoException("Campo não é vetor.", id);
            if (!expressao().equals("INT")) throw new ErroSemanticoException("Índice deve ser INT.", id);
            consumir(TokenType.FECHA_COLCHETES); ehVetor = false;
        }
        return (ehVetor ? "VETOR_" : "") + tipoAtual;
    }

    private void validarAtribuicao(String esperado, String recebido, Token token) {
        if (esperado.equals(recebido) || (esperado.equals("REAL") && recebido.equals("INT"))) return;
        throw new ErroSemanticoException("Incompatibilidade de tipos: esperado " + esperado + ", encontrado " + recebido, token);
    }

    private String lerTipoValido() {
        if (coincidir(TokenType.INT, TokenType.REAL, TokenType.TXT, TokenType.LOG, TokenType.CAR)) return tokens.get(pos - 1).getLexema();
        Token id = consumir(TokenType.ID);
        Simbolo s = escopoAtual.resolver(id.getLexema());
        if (s == null || s.getCategoria() != Simbolo.Categoria.REGISTRO) throw new ErroSemanticoException("Registro não declarado.", id);
        return id.getLexema();
    }

    private Simbolo resolverObrigatorio(Token id) {
        Simbolo s = escopoAtual.resolver(id.getLexema());
        if (s == null) throw new ErroSemanticoException("Identificador não declarado.", id);
        return s;
    }

    private boolean isTipoBase() { return verificar(TokenType.INT) || verificar(TokenType.REAL) || verificar(TokenType.TXT) || verificar(TokenType.LOG) || verificar(TokenType.CAR) || verificar(TokenType.ID); }
    private boolean isInicioDeclaracaoLocal() { return verificar(TokenType.VETOR) || verificar(TokenType.INT) || verificar(TokenType.REAL) || verificar(TokenType.TXT) || verificar(TokenType.LOG) || verificar(TokenType.CAR) || (verificar(TokenType.ID) && proximo().getTipo() == TokenType.ID); }
    private boolean isInicioComando() { return verificar(TokenType.PARA) || verificar(TokenType.SE) || verificar(TokenType.ENQUANTO) || verificar(TokenType.ESCREVER) || verificar(TokenType.LER) || verificar(TokenType.CHAMAR) || verificar(TokenType.RETORNA) || (verificar(TokenType.ID) && proximo().getTipo() != TokenType.ID); }
    private boolean coincidir(TokenType... tipos) { for (TokenType t : tipos) if (verificar(t)) { avancar(); return true; } return false; }
    private boolean verificar(TokenType t) { return atual().getTipo() == t; }
    private Token avancar() { if (pos < tokens.size() - 1) pos++; return tokens.get(pos - 1); }
    private Token atual() { return tokens.get(pos); }
    private Token proximo() { return (pos + 1 < tokens.size()) ? tokens.get(pos + 1) : atual(); }
    private Token consumir(TokenType t) { if (verificar(t)) return avancar(); throw new ErroSemanticoException("Token inesperado.", atual()); }
}
