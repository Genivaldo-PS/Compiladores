# Business Process Diagrams (BPDs)

## BPD 1 — Fluxo de Uso do Ambiente Web (Visão do Usuário)
```mermaid
flowchart TD
    Start((Início)) --> A[Acessar Interface Web]
    A --> B{Origem do Código?}
    B -->|Digitar| C[Escrever código no Editor]
    B -->|Exemplo| D[Selecionar template Singular]
    C --> E[Clicar em 'Compilar e Executar']
    D --> E
    E --> F[Enviar código via API REST para Backend Java]
    F --> G{Compilação bem-sucedida?}
    G -->|Não| H[Exibir mensagens de erro com linha/coluna]
    G -->|Sim| I[Exibir saída do console, Tokens e Tabela de Símbolos]
    H --> End((Fim))
    I --> End
```

## BPD 2 — Pipeline Interno do Compilador (Visão do Backend Java)
```mermaid
flowchart TD
    Start((Código Fonte)) --> Lex[1. Analisador Léxico: Gera fluxo de Tokens]
    Lex --> CheckLex{Erro Léxico?}
    CheckLex -->|Sim| Err[Registrar Erro Léxico e abortar]
    CheckLex -->|Não| Sin[2. Analisador Sintático: Constrói AST via EBNF]
    Sin --> CheckSin{Erro Sintático?}
    CheckSin -->|Sim| ErrSin[Registrar Erro Sintático e abortar]
    CheckSin -->|Não| Sem[3. Analisador Semântico: Popula Tabela de Símbolos e valida tipos]
    Sem --> CheckSem{Erro Semântico?}
    CheckSem -->|Sim| ErrSem[Registrar Erro Semântico e abortar]
    CheckSem -->|Não| Gen[4. Interpretador / Gerador de Código: Executa AST]
    Gen --> Out((Saída + Metadados JSON))
    Err --> Out
    ErrSin --> Out
    ErrSem --> Out
```
