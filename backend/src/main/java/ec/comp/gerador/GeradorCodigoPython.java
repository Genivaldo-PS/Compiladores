package ec.comp.gerador;

import ec.comp.model.Token;
import ec.comp.model.TokenType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeradorCodigoPython {
    private final List<Token> tokens;
    private int pos = 0;
    private int nivelIndentacao = 0;
    private boolean dentroArgumentosModulo = false;
    private final StringBuilder codigoPython = new StringBuilder();
    private final Map<String, String> tiposVariaveis = new HashMap<>();
    private final List<String> variaveisGlobais = new ArrayList<>();

    public GeradorCodigoPython(List<Token> tokens) { this.tokens = tokens; }

    public String gerar() {
        codigoPython.setLength(0);
        tiposVariaveis.clear();
        variaveisGlobais.clear();
        pos = 0;
        nivelIndentacao = 0;
        escreverLinha("# Codigo Python gerado pelo Compilador Singular\n");
        listaDeclaracoesGlobais();
        modulos();
        corpoPrincipal();
        consumir(TokenType.EOF, "Esperado EOF.");
        return codigoPython.toString();
    }

    private void listaDeclaracoesGlobais() {
        while (verificar(TokenType.REGISTRO) || isInicioDeclaracaoLocal()) {
            if (verificar(TokenType.REGISTRO)) definicaoRegistro();
            else declaracaoVariavelGlobal();
        }
        escreverLinhaEmBranco();
    }

    private void definicaoRegistro() {
        consumir(TokenType.REGISTRO, "Esperado REGISTRO.");
        String nome = consumir(TokenType.ID, "Esperado ID.").getLexema();
        escreverLinha("class " + nome + ":");
        nivelIndentacao++;
        escreverLinha("def __init__(self):");
        nivelIndentacao++;
        boolean tem = false;
        while (verificar(TokenType.VETOR) || isTipoBase()) { tem = true; declaracaoCampoRegistro(); }
        if (!tem) escreverLinha("pass");
        nivelIndentacao -= 2;
        consumir(TokenType.FIM_REGISTRO, "Esperado FIM_REGISTRO.");
        escreverLinhaEmBranco();
    }
    private void declaracaoCampoRegistro() {
        if (coincidir(TokenType.VETOR)) {
            String t = consumirTipoBase(), n = consumir(TokenType.ID, "ID").getLexema();
            consumir(TokenType.ABRE_COLCHETES, "[");
            String tam = consumir(TokenType.NUMERO_INT, "INT").getLexema();
            consumir(TokenType.FECHA_COLCHETES, "]");
            escreverLinha("self." + n + " = [" + valorPadraoPorTipo(t) + "] * " + tam);
            return;
        }
        String t = consumirTipoBase(), n = consumir(TokenType.ID, "ID").getLexema();
        escreverLinha("self." + n + " = " + valorPadraoPorTipo(t));
    }

    private void declaracaoVariavelGlobal() {
        String t = consumirTipoBase(), n = consumir(TokenType.ID, "ID").getLexema();
        consumir(TokenType.ATRIBUICAO, "<-");
        tiposVariaveis.put(n, t);
        variaveisGlobais.add(n);
        escreverLinha(n + " = " + expressao());
    }

    private void modulos() {
        while (verificar(TokenType.MODULO)) { declaracaoModulo(); escreverLinhaEmBranco(); }
    }

    private void declaracaoModulo() {
        consumir(TokenType.MODULO, "MODULO");
        String nome = consumir(TokenType.ID, "ID").getLexema();
        List<String> params = new ArrayList<>();
        if (coincidir(TokenType.MENOR)) {
            if (!verificar(TokenType.MAIOR)) params = listaParametros();
            consumir(TokenType.MAIOR, ">");
        }
        if (coincidir(TokenType.RETORNA)) consumirTipoBase();
        escreverLinha("def " + nome + "(" + String.join(", ", params) + "):");
        nivelIndentacao++;
        blocoModulo();
        nivelIndentacao--;
        consumir(TokenType.FIM_MODULO, "FIM_MODULO");
    }

    private List<String> listaParametros() {
        List<String> params = new ArrayList<>();
        do {
            coincidir(TokenType.VETOR);
            String t = consumirTipoBase(), n = consumir(TokenType.ID, "ID").getLexema();
            tiposVariaveis.put(n, t);
            if (coincidir(TokenType.ABRE_COLCHETES)) consumir(TokenType.FECHA_COLCHETES, "]");
            params.add(n);
        } while (coincidir(TokenType.VIRGULA));
        return params;
    }

    private void corpoPrincipal() {
        consumir(TokenType.INICIO, "INICIO");
        escreverLinha("def main():");
        nivelIndentacao++;
        blocoModulo();
        nivelIndentacao--;
        consumir(TokenType.FIM, "FIM");
        escreverLinha("\nif __name__ == \"__main__\":\n    main()");
    }

    private void blocoModulo() {
        if (!variaveisGlobais.isEmpty()) escreverLinha("global " + String.join(", ", variaveisGlobais));
        boolean tem = !variaveisGlobais.isEmpty();
        while (isInicioDeclaracaoLocal()) { tem = true; declaracaoLocal(); }
        while (isInicioComando()) { tem = true; comando(); }
        if (!tem) escreverLinha("pass");
    }

    private void declaracaoLocal() {
        if (coincidir(TokenType.VETOR)) {
            String t = consumirTipoBase(), n = consumir(TokenType.ID, "ID").getLexema();
            consumir(TokenType.ABRE_COLCHETES, "[");
            String tam = consumir(TokenType.NUMERO_INT, "INT").getLexema();
            consumir(TokenType.FECHA_COLCHETES, "]");
            tiposVariaveis.put(n, t);
            escreverLinha(n + " = [" + valorPadraoPorTipo(t) + " for _ in range(" + tam + ")]");
            return;
        }
        String t = consumirTipoBase();
        do {
            String n = consumir(TokenType.ID, "ID").getLexema();
            tiposVariaveis.put(n, t);
            escreverLinha(n + " = " + (coincidir(TokenType.ATRIBUICAO) ? expressao() : valorPadraoPorTipo(t)));
        } while (coincidir(TokenType.VIRGULA));
    }

    private void comando() {
        if (verificar(TokenType.PARA)) estruturaPara();
        else if (verificar(TokenType.SE)) estruturaSe();
        else if (verificar(TokenType.ENQUANTO)) estruturaEnquanto();
        else if (coincidir(TokenType.ESCREVER)) escreverLinha("print(" + expressao() + ")");
        else if (coincidir(TokenType.LER)) {
            String base = atual().getLexema(), alvo = acessoVariavel(), t = tiposVariaveis.getOrDefault(base, "TXT");
            escreverLinha(alvo + (t.equals("INT") ? " = int(input())" : t.equals("REAL") ? " = float(input())" : " = input()"));
        } else if (verificar(TokenType.CHAMAR)) escreverLinha(chamadaModulo());
        else if (coincidir(TokenType.RETORNA)) escreverLinha("return " + expressao());
        else if (verificar(TokenType.ID)) {
            String alvo = acessoVariavel();
            if (coincidir(TokenType.ATRIBUICAO)) escreverLinha(alvo + " = " + expressao());
            else if (coincidir(TokenType.INCREMENTO)) escreverLinha(alvo + " += 1");
            else if (coincidir(TokenType.DECREMENTO)) escreverLinha(alvo + " -= 1");
        }
    }

    private void estruturaPara() {
        consumir(TokenType.PARA, "#");
        String v = consumir(TokenType.ID, "ID").getLexema();
        consumir(TokenType.ATRIBUICAO, "<-");
        String ini = expressao();
        consumir(TokenType.DE, "DE");
        String de = expressao();
        consumir(TokenType.ATE, "ATE");
        String ate = expressao();
        escreverLinha("for " + v + " in range(" + ini + ", (" + ate + ") + 1, "+ de +"):");
        nivelIndentacao++;
        boolean tem = false;
        while (isInicioComando()) { tem = true; comando(); }
        if (!tem) escreverLinha("pass");
        nivelIndentacao--;
        consumir(TokenType.FIM_PARA, "FIM_#");
    }

    private void estruturaSe() {
        consumir(TokenType.SE, "?");
        escreverLinha("if " + expressao() + ":");
        nivelIndentacao++;
        boolean tem = false;
        while (isInicioComando()) { tem = true; comando(); }
        if (!tem) escreverLinha("pass");
        nivelIndentacao--;
        if (coincidir(TokenType.SENAO)) {
            escreverLinha("else:");
            nivelIndentacao++;
            boolean temElse = false;
            while (isInicioComando()) { temElse = true; comando(); }
            if (!temElse) escreverLinha("pass");
            nivelIndentacao--;
        }
        consumir(TokenType.FIM_SE, "FIM_?");
    }

    private void estruturaEnquanto() {
        consumir(TokenType.ENQUANTO, "@");
        escreverLinha("while " + expressao() + ":");
        nivelIndentacao++;
        boolean tem = false;
        while (isInicioComando()) { tem = true; comando(); }
        if (!tem) escreverLinha("pass");
        nivelIndentacao--;
        consumir(TokenType.FIM_ENQUANTO, "FIM_@");
    }

    private String chamadaModulo() {
        consumir(TokenType.CHAMAR, "CHAMAR");
        String nome = consumir(TokenType.ID, "ID").getLexema();
        consumir(TokenType.MENOR, "<");
        boolean ant = dentroArgumentosModulo;
        dentroArgumentosModulo = true;
        List<String> args = new ArrayList<>();
        if (!verificar(TokenType.MAIOR)) { do { args.add(expressao()); } while (coincidir(TokenType.VIRGULA)); }
        dentroArgumentosModulo = ant;
        consumir(TokenType.MAIOR, ">");
        return nome + "(" + String.join(", ", args) + ")";
    }

    private String expressao() {
        String e = expressaoRelacional();
        while (verificar(TokenType.E) || verificar(TokenType.OU) || verificar(TokenType.XOU)) {
            Token op = avancar();
            String d = expressaoRelacional();
            e = op.getTipo() == TokenType.E ? e + " and " + d : op.getTipo() == TokenType.OU ? e + " or " + d : "bool(" + e + ") != bool(" + d + ")";
        }
        return e;
    }

    private String expressaoRelacional() {
        String e = expressaoConcat();
        while (verificar(TokenType.IGUAL) || verificar(TokenType.DIFERENTE) || verificar(TokenType.MENOR)
                || verificar(TokenType.MENOR_IGUAL) || verificar(TokenType.MAIOR_IGUAL)
                || (!dentroArgumentosModulo && verificar(TokenType.MAIOR))) {
            Token op = avancar();
            String d = expressaoConcat();
            String opPy = op.getTipo() == TokenType.IGUAL ? "==" : op.getTipo() == TokenType.DIFERENTE ? "!=" : op.getLexema();
            e = e + " " + opPy + " " + d;
        }
        return e;
    }

    private String expressaoConcat() {
        String e = expressaoSimples();
        while (coincidir(TokenType.CONCATENACAO)) e = "str(" + e + ") + str(" + expressaoSimples() + ")";
        return e;
    }

    private String expressaoSimples() {
        String e = termo();
        while (verificar(TokenType.SOMA) || verificar(TokenType.SUBTRACAO)) e = e + " " + avancar().getLexema() + " " + termo();
        return e;
    }

    private String termo() {
        String e = fator();
        while (verificar(TokenType.MULTIPLICACAO) || verificar(TokenType.DIVISAO_REAL)
                || verificar(TokenType.DIVISAO_INTEIRA) || verificar(TokenType.MODULO_OP)
                || verificar(TokenType.EXPONENCIACAO)) {
            Token op = avancar();
            String opPy = op.getTipo() == TokenType.DIVISAO_INTEIRA ? "//" : op.getTipo() == TokenType.EXPONENCIACAO ? "**" : op.getLexema();
            e = e + " " + opPy + " " + fator();
        }
        return e;
    }

    private String fator() {
        if (coincidir(TokenType.NAO)) return "not (" + fator() + ")";
        if (coincidir(TokenType.SUBTRACAO)) return "-" + fator();
        if (verificar(TokenType.NUMERO_INT) || verificar(TokenType.NUMERO_REAL)) return avancar().getLexema();
        if (verificar(TokenType.TEXTO) || verificar(TokenType.CARACTERE)) { String s = avancar().getLexema(); return s.startsWith("\"") ? s : "\"" + s + "\""; }
        if (verificar(TokenType.CHAMAR)) return chamadaModulo();
        if (verificar(TokenType.ID)) return acessoVariavel();
        if (coincidir(TokenType.ABRE_PARENTESES)) { String e = expressao(); consumir(TokenType.FECHA_PARENTESES, ")"); return "(" + e + ")"; }
        throw new RuntimeException("Fator inesperado: " + atual().getLexema());
    }

    private String acessoVariavel() {
        StringBuilder sb = new StringBuilder(consumir(TokenType.ID, "ID").getLexema());
        if (coincidir(TokenType.ABRE_COLCHETES)) { sb.append("[").append(expressao()).append("]"); consumir(TokenType.FECHA_COLCHETES, "]"); }
        if (coincidir(TokenType.ABRE_CHAVES)) { sb.append(".").append(consumir(TokenType.ID, "ID").getLexema()); consumir(TokenType.FECHA_CHAVES, "}"); }
        if (coincidir(TokenType.ABRE_COLCHETES)) { sb.append("[").append(expressao()).append("]"); consumir(TokenType.FECHA_COLCHETES, "]"); }
        return sb.toString();
    }

    private String consumirTipoBase() { if (isTipoBase()) return avancar().getLexema(); throw new RuntimeException("Tipo invalido"); }
    private String valorPadraoPorTipo(String t) { return t.equals("INT") ? "0" : t.equals("REAL") ? "0.0" : t.equals("LOG") ? "False" : (t.equals("TXT") || t.equals("CAR")) ? "\"\"" : t + "()"; }
    private boolean isTipoBase() { return verificar(TokenType.INT) || verificar(TokenType.REAL) || verificar(TokenType.TXT) || verificar(TokenType.LOG) || verificar(TokenType.CAR) || verificar(TokenType.ID); }
    private boolean isInicioDeclaracaoLocal() { return verificar(TokenType.VETOR) || verificar(TokenType.INT) || verificar(TokenType.REAL) || verificar(TokenType.TXT) || verificar(TokenType.LOG) || verificar(TokenType.CAR) || (verificar(TokenType.ID) && proximo().getTipo() == TokenType.ID); }
    private boolean isInicioComando() { return verificar(TokenType.PARA) || verificar(TokenType.SE) || verificar(TokenType.ENQUANTO) || verificar(TokenType.ESCREVER) || verificar(TokenType.LER) || verificar(TokenType.CHAMAR) || verificar(TokenType.RETORNA) || (verificar(TokenType.ID) && proximo().getTipo() != TokenType.ID); }
    private void escreverLinha(String t) { for (int i = 0; i < nivelIndentacao; i++) codigoPython.append("    "); codigoPython.append(t).append("\n"); }
    private void escreverLinhaEmBranco() { codigoPython.append("\n"); }
    private boolean coincidir(TokenType... tipos) { for (TokenType t : tipos) { if (verificar(t)) { avancar(); return true; } } return false; }
    private boolean verificar(TokenType t) { return atual().getTipo() == t; }
    private Token avancar() { if (pos < tokens.size() - 1) pos++; return tokens.get(pos - 1); }
    private Token atual() { return tokens.get(pos); }
    private Token proximo() { return (pos + 1 < tokens.size()) ? tokens.get(pos + 1) : atual(); }
    private Token consumir(TokenType t, String m) { if (verificar(t)) return avancar(); throw new RuntimeException(m + ": " + atual().getLexema()); }
}
