# Visão do Produto — Compilador Linguagem Singular

## 1. Contextualização
O projeto consiste no desenvolvimento de um compilador e ambiente integrado web para a **Linguagem de Programação Singular**, concebida na disciplina de Compiladores do Instituto Federal de Mato Grosso (IFMT - Campus Cuiabá - Octayde Jorge da Silva).

## 2. Problema e Oportunidade
Linguagens de programação tradicionais frequentemente sobrecarregam símbolos e operadores (como o uso de `+` tanto para soma quanto para concatenação, ou `=` para atribuição e comparação), gerando ambiguidades para iniciantes e complexidade na análise sintática. A **Singular** resolve esse problema aplicando **ortogonalidade rigorosa**: cada símbolo possui uma única função exclusiva.

## 3. Objetivo do Produto
Fornecer uma plataforma web containerizada (Docker) com backend em **Java** que permita escrever, compilar, inspecionar etapas internas (tokens, árvore sintática, tabela de símbolos) e executar programas escritos na linguagem Singular.

## 4. Características Principais da Linguagem
* **Atribuição exclusiva:** `<-`
* **Concatenação exclusiva:** `&` (separada da soma `+`)
* **Parâmetros de módulos:** `< >`
* **Acesso a vetores:** `[ ]`
* **Acesso a campos de registros:** `{ }`
* **Estruturas de controle simbólicas:** `# ... FIM_#` (repetição), `? ... !? ... FIM_?` (seleção), `@ ... FIM_@` (condicional).
