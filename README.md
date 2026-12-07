# Compilador da Linguagem Singular — IFMT

Compilador completo desenvolvido em Java (Maven) para a linguagem **Singular**, contemplando as etapas de Análise Léxica, Análise Sintática, Análise Semântica, Geração de Código Alvo em **Python 3** e Interface Web interativa.

## Arquitetura do Projeto

```text
Compiladores/
├── docker-compose.yml                # Orquestração dos containers Backend e Frontend
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   ├── exemplo_singular.sing
│   └── src/main/java/ec/comp/
│       ├── App.java                  # Orquestrador (CLI e Servidor HTTP REST)
│       ├── model/                    # Definição de Token e TokenType
│       ├── analisador/               # Analisador Léxico (LexerSingular)
│       ├── sintatico/                # Analisador Sintático (ParserSingular)
│       ├── semantico/                # Analisador Semântico e TabelaSimbolos
│       ├── gerador/                  # Gerador de Código Python (GeradorCodigoPython)
│       └── util/                     # Leitura de arquivos fonte (.sing)
└── frontend/
    ├── Dockerfile
    └── index.html                    # Editor Web, Visualizador Python e Console
```

## Pré-requisitos

* **Java JDK 17+** (ou 21)
* **Apache Maven 3.8+**
* **Python 3** (para execução do código gerado)
* **Docker & Docker Compose** *(opcional)*

## Como Executar

### 1. Modo Linha de Comando (CLI)
Compile o projeto e execute passando um arquivo `.sing`:

```bash
cd backend
mvn clean compile
java -cp target/classes ec.comp.App exemplo_singular.sing
python3 exemplo_singular.py
```

### 2. Modo Ambiente Web (Local)
Inicie o servidor backend (porta `8080`) e o servidor frontend (porta `3000`):

```bash
# Terminal 1 (Backend)
mvn -f backend/pom.xml clean compile
java -cp backend/target/classes ec.comp.App

# Terminal 2 (Frontend)
python3 -m http.server 3000 --directory frontend
```
Acesse **`http://localhost:3000`** no navegador.

### 3. Modo Docker Compose
```bash
docker compose up --build
```
Acesse **`http://localhost:3000`** no navegador.

## Recursos da Linguagem Singular Suportados

* **Tipos e Estruturas**: `INT`, `REAL`, `TXT`, `CAR`, `LOG`, `VETOR`, `MATRIZ` e `REGISTRO` (`FIM_REGISTRO`).
* **Modularização**: Sub-rotinas (`MODULO ... FIM_MODULO`), parâmetros tipados, `RETORNA` e chamadas (`CHAMAR mod <args>`).
* **Controle de Fluxo**: Condicionais (`?` / `!?` / `FIM_?`), laços contados (`# i <- ini DE a ATE b ... FIM_#`) e laços condicionais (`@ ... FIM_@`).
* **Operadores**: Aritméticos (`+`, `-`, `*`, `/`, `\`, `%`, `^`, `++`, `--`), relacionais (`=`, `<>`, `<`, `>`, `<=`, `>=`), lógicos (`E`, `OU`, `XOU`, `NAO`) e concatenação (`&`).
