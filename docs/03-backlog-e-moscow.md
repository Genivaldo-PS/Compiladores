# Backlog do Produto & Priorização MoSCoW

| ID | História de Usuário / Requisito | Fase / Módulo | Prioridade (MoSCoW) |
| :--- | :--- | :--- | :--- |
| **US01** | Como usuário, quero que o sistema reconheça palavras reservadas, operadores (`<-`, `&`, `#`), identificadores e literais. | Backend (Léxico) | **Must Have** |
| **US02** | Como usuário, quero validar a estrutura do código conforme a gramática GLC/EBNF (Registros, Módulos, Blocos). | Backend (Sintático) | **Must Have** |
| **US03** | Como usuário, quero verificar tipos (`INT`, `REAL`, `TXT`, `VETOR`, `REGISTRO`), escopos e chamadas de módulos. | Backend (Semântico) | **Must Have** |
| **US04** | Como usuário, quero executar o programa compilado e visualizar a saída do comando `ESCREVER` no console web. | Backend (Execução) | **Must Have** |
| **US05** | Como desenvolvedor, quero subir o frontend e o backend com um único comando `docker-compose up`. | Infraestrutura | **Must Have** |
| **US06** | Como usuário, quero visualizar a lista de Tokens gerados e a Tabela de Símbolos na interface. | Frontend / API | **Should Have** |
| **US07** | Como usuário, quero carregar códigos de exemplo prontos (como o sistema de notas de alunos) com um clique. | Frontend | **Should Have** |
| **US08** | Como usuário, quero destaque de sintaxe (Syntax Highlighting) para a linguagem Singular no editor. | Frontend | **Could Have** |
| **US09** | Como usuário, quero exportar a Árvore Sintática Abstrata (AST) ou o código traduzido (ex: Java/C). | Backend / Frontend | **Could Have** |
| **US10** | Suporte a otimização avançada de código de máquina nativo (Assembly x86/ARM). | Backend | **Won't Have** *(nesta versão)* |
