package ec.comp;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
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
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class App {
    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            executarCLI(args[0]);
            return;
        }
        iniciarServidorWeb(8080);
    }

    private static void executarCLI(String caminhoEntrada) {
        try {
            String codigoFonte = LeitorArquivo.ler(caminhoEntrada);
            ResultadoCompilacao res = compilar(codigoFonte, false);
            if (!res.sucesso) {
                System.err.println(res.erro);
                System.exit(1);
            }
            System.out.println("SUCESSO: Analises Lexica, Sintatica e Semantica concluidas!");
            System.out.println("Simbolos globais: " + res.simbolos);
            System.out.println("\n=== CODIGO PYTHON GERADO ===");
            System.out.println(res.codigoPython);

            String caminhoSaida = caminhoEntrada.replaceFirst("\\.[^.]+$", "") + ".py";
            try (FileWriter writer = new FileWriter(caminhoSaida)) {
                writer.write(res.codigoPython);
                System.out.println("Arquivo salvo: " + caminhoSaida);
            }
        } catch (IOException e) {
            System.err.println("Erro de I/O: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void iniciarServidorWeb(int porta) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(porta), 0);
        server.createContext("/api/compilar", App::handleCompilar);
        server.setExecutor(null);
        System.out.println("Servidor Compilador Singular ativo na porta " + porta);
        server.start();
    }

    private static void handleCompilar(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        String codigoFonte = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        ResultadoCompilacao res = compilar(codigoFonte, true);

        String json = "{"
                + "\"sucesso\":" + res.sucesso + ","
                + "\"erro\":" + jsonEscape(res.erro) + ","
                + "\"simbolos\":" + jsonEscape(res.simbolos) + ","
                + "\"codigoPython\":" + jsonEscape(res.codigoPython) + ","
                + "\"saidaExecucao\":" + jsonEscape(res.saidaExecucao)
                + "}";

        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static ResultadoCompilacao compilar(String codigoFonte, boolean executarPython) {
        ResultadoCompilacao res = new ResultadoCompilacao();
        try {
            LexerSingular lexer = new LexerSingular(codigoFonte);
            List<Token> tokens = new ArrayList<>();
            Token token;
            do {
                token = lexer.proximoToken();
                if (token.getTipo() == TokenType.ERRO) {
                    res.sucesso = false;
                    res.erro = String.format("Erro Lexico [Linha %d, Coluna %d]: %s",
                            token.getLinha(), token.getColuna(), token.getLexema());
                    return res;
                }
                tokens.add(token);
            } while (token.getTipo() != TokenType.EOF);

            new ParserSingular(tokens).analisar();
            TabelaSimbolos tabelaGlobal = new AnalisadorSemantico(tokens).analisar();

            res.sucesso = true;
            res.simbolos = tabelaGlobal.getSimbolos().keySet().toString();
            res.codigoPython = new GeradorCodigoPython(tokens).gerar();

            if (executarPython) {
                res.saidaExecucao = rodarPython(res.codigoPython);
            }
        } catch (RuntimeException e) {
            res.sucesso = false;
            res.erro = e.getMessage();
        }
        return res;
    }

    private static String rodarPython(String codigoPython) {
        try {
            Path temp = Files.createTempFile("singular_", ".py");
            Files.writeString(temp, codigoPython, StandardCharsets.UTF_8);
            ProcessBuilder pb = new ProcessBuilder("python3", temp.toAbsolutePath().toString());
            pb.redirectErrorStream(true);
            Process p = pb.start();
            boolean terminou = p.waitFor(5, TimeUnit.SECONDS);
            if (!terminou) {
                p.destroyForcibly();
                Files.deleteIfExists(temp);
                return "Tempo limite de execucao excedido (5s).";
            }
            String saida = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            Files.deleteIfExists(temp);
            return saida;
        } catch (Exception e) {
            return "Nao foi possivel executar python3 no servidor: " + e.getMessage();
        }
    }

    private static String jsonEscape(String s) {
        if (s == null) return "\"\"";
        return "\"" + s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t") + "\"";
    }

    private static class ResultadoCompilacao {
        boolean sucesso;
        String erro = "";
        String simbolos = "";
        String codigoPython = "";
        String saidaExecucao = "";
    }
}
