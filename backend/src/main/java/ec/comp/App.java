package ec.comp;

import ec.comp.analisador.LexerSingular;
import ec.comp.gerador.GeradorCodigoPython;
import ec.comp.model.Token;
import ec.comp.model.TokenType;
import ec.comp.semantico.AnalisadorSemantico;
import ec.comp.semantico.ErroSemanticoException;
import ec.comp.semantico.TabelaSimbolos;
import ec.comp.sintatico.ErroSintaticoException;
import ec.comp.sintatico.ParserSingular;
import ec.comp.util.LeitorArquivo;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class App {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Uso: java -cp target/classes ec.comp.App <arquivo.sing>");
            System.exit(1);
        }
        try {
            String caminhoEntrada = args[0];
            String codigoFonte = LeitorArquivo.ler(caminhoEntrada);
            LexerSingular lexer = new LexerSingular(codigoFonte);
            List<Token> tokens = new ArrayList<>();
            Token token;
            do {
                token = lexer.proximoToken();
                if (token.getTipo() == TokenType.ERRO) {
                    System.err.printf("Erro Léxico [Linha %d, Coluna %d]: %s%n",
                            token.getLinha(), token.getColuna(), token.getLexema());
                    System.exit(1);
                }
                tokens.add(token);
            } while (token.getTipo() != TokenType.EOF);

            new ParserSingular(tokens).analisar();
            TabelaSimbolos tabelaGlobal = new AnalisadorSemantico(tokens).analisar();

            System.out.println("SUCESSO: Análises Léxica, Sintática e Semântica concluídas sem erros!");
            System.out.println("Símbolos globais: " + tabelaGlobal.getSimbolos().keySet());

            GeradorCodigoPython gerador = new GeradorCodigoPython(tokens);
            String codigoPython = gerador.gerar();

            System.out.println("\n=== CÓDIGO PYTHON GERADO ===");
            System.out.println(codigoPython);

            String caminhoSaida = caminhoEntrada.replaceFirst("\\.[^.]+$", "") + ".py";
            try (FileWriter writer = new FileWriter(caminhoSaida)) {
                writer.write(codigoPython);
                System.out.println("Arquivo gerado com sucesso: " + caminhoSaida);
            }

        } catch (ErroSintaticoException | ErroSemanticoException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Erro ao ler/gravar arquivo: " + e.getMessage());
            System.exit(1);
        }
    }
}
