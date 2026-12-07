# Compilador Singular

Compilador desenvolvido para a linguagem de programação **Singular**, escrito em **Java** e projetado para gerar código-alvo executável em **Python 3**. O projeto opera tanto via linha de comando (CLI) quanto como um servidor HTTP integrado para compilação remota.

## Arquitetura e Funcionalidades

O compilador realiza as seguintes etapas de tradução:
1. **Análise Léxica:** Tokenização do código-fonte `.singular`.
2. **Análise Sintática:** Validação gramatical e construção da árvore de derivação/sintática.
3. **Análise Semântica:** Verificação de tipos, escopo e tabela de símbolos globais.
4. **Geração de Código:** Tradução estruturada para código Python 3.

### Modos de Operação (`ec.comp.App`)
* **Modo CLI (Linha de Comando):** Recebe o caminho de um arquivo `.singular`, executa todas as fases de análise, exibe a tabela de símbolos e gera automaticamente um arquivo `.py` com o mesmo nome na pasta de origem.
* **Modo Servidor Web (API HTTP):** Inicia um servidor na porta `8080` expondo o endpoint `POST /api/compilar`, retornando em JSON o status da compilação, símbolos, código Python gerado e a saída da execução.

## Estrutura do Repositório

```text
singular-compiler/
├── docs/                  # Relatórios técnicos, especificações e gramática em PDF
├── src/                   # Código-fonte do compilador em Java (pacote ec.comp)
│   └── ec/comp/App.java   # Classe principal (CLI e Servidor HTTP)
├── tests/                 # Exemplos de códigos-fonte na linguagem Singular
├── Dockerfile             # Ambiente conteinerizado com OpenJDK 17 e Python 3
├── .gitignore             # Regras para ignorar binários e arquivos gerados
└── README.md              # Documentação principal do projeto
```

## Como Executar

### Opção 1: Via Docker (Recomendado)

O contêiner já inclui o **OpenJDK 17** e o **Python 3** configurados.

1. **Construir a imagem:**
   ```bash
   docker build -t compilador-singular .
   ```

2. **Iniciar o servidor web na porta 8080:**
   ```bash
   docker run -p 8080:8080 compilador-singular
   ```

3. **Executar via linha de comando (CLI) no contêiner:**
   ```bash
   docker run --rm compilador-singular java -cp bin ec.comp.App tests/exemplo.singular
   ```

### Opção 2: Localmente (Java + Python instalados)

1. **Compilar o projeto:**
   ```bash
   mkdir -p bin
   javac -d bin $(find src -name "*.java")
   ```

2. **Rodar em modo CLI (gera o arquivo `.py` automaticamente):**
   ```bash
   java -cp bin ec.comp.App tests/exemplo.singular
   ```

3. **Rodar em modo Servidor HTTP (porta 8080):**
   ```bash
   java -cp bin ec.comp.App
   ```

### Testando o Endpoint HTTP (`/api/compilar`)

Com o servidor ativo na porta `8080`, envie o código-fonte Singular no corpo de uma requisição `POST`:

```bash
curl -X POST http://localhost:8080/api/compilar \
  -H "Content-Type: text/plain" \
  --data-binary @tests/exemplo.singular
```

## Autor

* **Genivaldo Peres da Silva**
