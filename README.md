# Compilador da Linguagem Singular

Compilador completo desenvolvido em Java (Maven) para a linguagem **Singular**, contemplando as etapas de Análise Léxica, Análise Sintática, Análise Semântica e Geração de Código Alvo em **Python 3**.

## Arquitetura do Projeto

```text
backend/
├── pom.xml
├── exemplo_singular.sing
└── src/main/java/ec/comp/
    ├── App.java                      # Orquestrador do pipeline de compilação
    ├── model/                        # Definição de Token e TokenType
    ├── analisador/                   # Analisador Léxico (LexerSingular)
    ├── sintatico/                    # Analisador Sintático Descendente Recursivo (ParserSingular)
    ├── semantico/                    # Analisador Semântico e Tabela de Símbolos
    ├── gerador/                      # Gerador de Código Python (GeradorCodigoPython)
    └── util/                         # Leitura de arquivos fonte (.sing)
```

## Pré-requisitos

* **Java JDK 17+**
* **Apache Maven 3.8+**
* **Python 3** (para executar o código gerado)

## Como Compilar e Executar

Entre na pasta `backend`, compile o projeto com o Maven e execute o compilador passando um arquivo `.sing`:

```bash
cd backend
mvn clean compile
java -cp target/classes ec.comp.App exemplo_singular.sing
```

O compilador validará o código-fonte e gerará automaticamente o arquivo `exemplo_singular.py` no mesmo diretório. Para executá-lo:

```bash
python3 exemplo_singular.py
```

## Principais Recursos da Linguagem Singular Suportados

* **Tipos e Estruturas**: `INT`, `REAL`, `TXT`, `CAR`, `LOG`, `VETOR`, `MATRIZ` e `REGISTRO` (`FIM_REGISTRO`).
* **Modularização**: Declaração de sub-rotinas (`MODULO ... FIM_MODULO`), parâmetros tipados, `RETORNA` e chamadas (`CHAMAR mod <args>`).
* **Controle de Fluxo**: Condicionais (`?` / `!?` / `FIM_?`), laços contados (`# i <- ini DE a ATE b ... FIM_#`) e laços condicionais (`@ ... FIM_@`).
* **Operadores**: Aritméticos (`+`, `-`, `*`, `/`, `\`, `%`, `^`, `++`, `--`), relacionais (`=`, `<>`, `<`, `>`, `<=`, `>=`), lógicos (`E`, `OU`, `XOU`, `NAO`) e concatenação (`&`).
