package ec.comp;

import ec.comp.analisador.LexerSingular;
import ec.comp.model.Token;
import ec.comp.model.TokenType;
import ec.comp.sintatico.ErroSintaticoException;
import ec.comp.sintatico.ParserSingular;
import ec.comp.util.LeitorArquivo;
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
            String codigoFonte = LeitorArquivo.ler(args[0]);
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

            ParserSingular parser = new ParserSingular(tokens);
            parser.analisar();

            System.out.println("SUCESSO: Análise Léxica e Sintática concluídas sem erros (" + tokens.size() + " tokens validados).");

        } catch (ErroSintaticoException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo: " + e.getMessage());
            System.exit(1);
        }
    }
}
