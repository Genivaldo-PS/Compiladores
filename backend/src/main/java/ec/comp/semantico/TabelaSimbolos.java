package ec.comp.semantico;

import ec.comp.model.Token;
import java.util.LinkedHashMap;
import java.util.Map;

public class TabelaSimbolos {
    private final TabelaSimbolos escopoPai;
    private final Map<String, Simbolo> simbolos = new LinkedHashMap<>();

    public TabelaSimbolos(TabelaSimbolos escopoPai) {
        this.escopoPai = escopoPai;
    }

    public void definir(Simbolo simbolo, Token token) {
        if (simbolos.containsKey(simbolo.getNome())) {
            throw new ErroSemanticoException("Identificador '" + simbolo.getNome() + "' já declarado neste escopo.", token);
        }
        simbolos.put(simbolo.getNome(), simbolo);
    }

    public Simbolo resolver(String nome) {
        Simbolo s = simbolos.get(nome);
        if (s != null) return s;
        if (escopoPai != null) return escopoPai.resolver(nome);
        return null;
    }

    public TabelaSimbolos getEscopoPai() { return escopoPai; }
    public Map<String, Simbolo> getSimbolos() { return simbolos; }
}
