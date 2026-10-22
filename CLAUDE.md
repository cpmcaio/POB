# Projeto POB – Grupos e Mensagens (JPA)

Disciplina de Persistência de Objetos (IFPB – TSI). Entidades: `Pessoa`, `Grupo`, `Mensagem`
(Pessoa N:N Grupo; Mensagem pertence a uma Pessoa e a um Grupo).
Classes de console em `appconsole`: Cadastrar, Listar, Consultar, Alterar, Deletar.

## Objetivo

Os arquivos devem seguir o **padrão do professor (Prof. Fausto Ayres)**, cujo modelo é um
projeto de biblioteca (Livro/Autor). A lógica JPA atual já está correta; o que falta é a
**estrutura e o estilo**.

## Padrão do professor (seguir à risca)

```java
/**********************************
 * IFPB - Curso Superior de Tec. em Sist. para Internet
 * Persistência de Objetos
 **********************************/

package appconsole;

public class Alterar {
	private EntityManager manager;

	public Alterar() {
		try {
			Util.conectar();
			manager = Util.getManager();
			System.out.println("\nobjetivo: ...\n");
			// lógica
		} catch (Exception e) {
			System.out.println("excecao=" + e.getMessage());
		}
		Util.desconectar();
		System.out.println("\nfim da aplicacao");
	}

	// =================================================
	public static void main(String[] args) {
		new Alterar();
	}
	// =================================================
}
```

Regras:
- Lógica no **construtor**; `main` só faz `new Classe()`; separadores `// ===` em volta do `main`.
- `manager` é **atributo** da classe (`private EntityManager manager;`).
- Indentação com **tabs**.
- Queries nomeadas `query1`, `query2`, ... (ou `query` se houver só uma); listas `resultados1`, ...
- Variáveis com nome do dado buscado (ex.: `bruno`, `turma`), não genéricos (`pessoa`, `grupo`).
- Mensagens de console em minúsculas: `"objetivo: ..."`, `"\n--descricao da consulta"`, `"fim da aplicacao"`.
- Busca única com `getSingleResultOrNull()`; se `null` → `rollback()`, mensagem e `return`.
- Em Alterar, checar antes se a relação existe/não existe (o professor usa `localizarAutor`).
- Em Cadastrar, ligar os dois lados da relação explicitamente no próprio código.
- Arquivo de remoção chama-se **Deletar.java** (renomear o atual `Apagar.java`).
- Consultar: sem métodos auxiliares; variáveis declaradas no topo do construtor
  (`query1`, `query2`, listas, `String jpql`) e consultas em sequência, cada uma com título `"\n--..."`.

## Exceção permitida

No padrão original, um `return` dentro do `try` pula o `Util.desconectar()`. Pode-se usar
`finally { Util.desconectar(); System.out.println("\nfim da aplicacao"); }` para evitar isso,
mantendo o restante do molde.

## Consultas exigidas (Consultar)

1. Mensagens contendo o texto X
2. Mensagens da pessoa X no grupo X
3. Pessoas com N grupos
