# Diagrama de Caso de Uso

## Atores
* **Usuário (Estudante / Desenvolvedor):** Escreve códigos em Singular, solicita a compilação e analisa os resultados léxicos, sintáticos, semânticos e de execução.

## Diagrama (Mermaid)
```mermaid
flowchart LR
    Usuario(["👤 Usuário (Desenvolvedor)"])

    subgraph Sistema ["Ambiente Compilador Singular"]
        UC1("UC01: Editar Código-Fonte Singular")
        UC2("UC02: Carregar Programa Exemplo")
        UC3("UC03: Compilar Código")
        UC4("UC04: Realizar Análise Léxica (Tokens)")
        UC5("UC05: Realizar Análise Sintática (AST)")
        UC6("UC06: Realizar Análise Semântica")
        UC7("UC07: Executar / Gerar Código Alvo")
        UC8("UC08: Visualizar Erros e Diagnósticos")
    end

    Usuario --> UC1
    Usuario --> UC2
    Usuario --> UC3

    UC3 -.->|"<<include>>"| UC4
    UC3 -.->|"<<include>>"| UC5
    UC3 -.->|"<<include>>"| UC6
    UC3 -.->|"<<include>>"| UC7
    UC8 -.->|"<<extend>>"| UC3
```
