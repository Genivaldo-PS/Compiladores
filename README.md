# Compilador Singular

Compilador desenvolvido para a linguagem **Singular** em **Java** (Maven), traduzindo código `.singular` para **Python 3**, com interface web e suporte a Docker.

## Estrutura do Repositório

```text
Compiladores/
├── backend/              # Compilador em Java (Maven, Dockerfile e ec.comp.App)
├── frontend/             # Interface Web e Dockerfile para testes no navegador
├── docs/                 # Relatórios técnicos e documentações em PDF
├── docker-compose.yml    # Orquestração do backend e frontend
├── .gitignore            # Arquivos ignorados pelo Git
└── README.md             # Documentação principal
```

## Como Executar

### Via Docker Compose (Recomendado)
```bash
docker-compose up --build
```
* **Backend:** Disponível na porta `8080` (`POST /api/compilar`).
* **Frontend:** Acessível via navegador.

### Via Maven (Local)
```bash
cd backend
mvn clean compile
mvn exec:java -Dexec.mainClass="ec.comp.App"
```

## Autor
* **Genivaldo Peres da Silva**
* Repositório: [github.com/Genivaldo-PS/Compiladores](https://github.com/Genivaldo-PS/Compiladores)
