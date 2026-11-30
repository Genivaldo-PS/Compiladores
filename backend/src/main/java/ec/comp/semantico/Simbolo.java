package ec.comp.semantico;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Simbolo {
    public enum Categoria { VARIAVEL, VETOR, REGISTRO, MODULO }

    private final String nome;
    private final Categoria categoria;
    private final String tipo; // INT, REAL, TXT, LOG, CAR, VAZIO ou nome do REGISTRO
    private final Map<String, Simbolo> camposRegistro = new LinkedHashMap<>();
    private final List<Simbolo> parametrosModulo = new ArrayList<>();

    public Simbolo(String nome, Categoria categoria, String tipo) {
        this.nome = nome;
        this.categoria = categoria;
        this.tipo = tipo;
    }

    public String getNome() { return nome; }
    public Categoria getCategoria() { return categoria; }
    public String getTipo() { return tipo; }
    public Map<String, Simbolo> getCamposRegistro() { return camposRegistro; }
    public List<Simbolo> getParametrosModulo() { return parametrosModulo; }
}
