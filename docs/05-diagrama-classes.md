# Diagrama de Classes — Núcleo do Compilador (Java)

```mermaid
classDiagram
    class CompiladorFacade {
        +compilar(String codigoFonte) ResultadoCompilacao
    }

    class ResultadoCompilacao {
        -boolean sucesso
        -List~Token~ tokens
        -List~ErroCompilacao~ erros
        -String saidaConsole
        -TabelaSimbolos tabelaSimbolos
    }

    class AnalisadorLexico {
        -String codigoFonte
        -int posicaoAtual
        -int linha
        -int coluna
        +tokenizar() List~Token~
        -proximoToken() Token
    }

    class Token {
        -TipoToken tipo
        -String lexema
        -int linha
        -int coluna
        +getTipo() TipoToken
        +getLexema() String
    }

    class TipoToken {
        <<enumeration>>
        REGISTRO
        FIM_REGISTRO
        INT
        REAL
        TXT
        VETOR
        MODULO
        RETORNA
        FIM_MODULO
        INICIO
        FIM
        ESCREVER
        ATE
        DE
        CHAMAR
        ATRIBUICAO
        CONCATENACAO
        IDENTIFICADOR
        LITERAL_NUMERICO
        LITERAL_STRING
        EOF
    }

    class AnalisadorSintatico {
        -List~Token~ tokens
        -int indiceAtual
        +parse() ProgramaNode
        -declaracaoGlobal() NoAST
        -declaracaoModulo() ModuloNode
        -blocoModulo() BlocoNode
        -comando() ComandoNode
        -expressao() ExpressaoNode
    }

    class NoAST {
        <<abstract>>
        #int linha
        +aceitar(VisitorAST visitor) Object
    }

    class AnalisadorSemantico {
        -TabelaSimbolos tabelaAtual
        +analisar(ProgramaNode raiz) void
        -verificarTipos(ExpressaoNode expr) TipoDado
    }

    class TabelaSimbolos {
        -TabelaSimbolos escopoPai
        -Map~String, Simbolo~ simbolos
        +definir(Simbolo simbolo) void
        +resolver(String nome) Simbolo
    }

    class Simbolo {
        -String nome
        -String categoria
        -String tipo
        -Map~String, Simbolo~ camposRegistro
    }

    class Interpretador {
        -StringBuilder saidaConsole
        +executar(ProgramaNode raiz) String
    }

    CompiladorFacade --> AnalisadorLexico : usa
    CompiladorFacade --> AnalisadorSintatico : usa
    CompiladorFacade --> AnalisadorSemantico : usa
    CompiladorFacade --> Interpretador : usa
    CompiladorFacade ..> ResultadoCompilacao : retorna

    AnalisadorLexico --> Token : cria
    Token --> TipoToken : possui

    AnalisadorSintatico --> Token : consome
    AnalisadorSintatico --> NoAST : constrói

    AnalisadorSemantico --> NoAST : percorre
    AnalisadorSemantico --> TabelaSimbolos : gerencia
    TabelaSimbolos "1" *-- "*" Simbolo : armazena
    TabelaSimbolos --> TabelaSimbolos : escopoPai

    Interpretador --> NoAST : avalia
```
