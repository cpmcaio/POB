# Explicação do Projeto POB – Grupos e Mensagens (JPA)

Este documento explica **como o projeto está montado** e **o que cada arquivo faz**.

- Parte 1: visão geral e fluxo de execução
- Parte 2: arquivos estruturais (`pom.xml`, `persistence.xml`, `log4j2.properties`, `util.properties`, `Util.java`, arquivos do Eclipse)
- Parte 3: classes de modelo (`Pessoa`, `Grupo`, `Mensagem`)
- Parte 4: **appconsole linha por linha** (`Cadastrar`, `Listar`, `Consultar`, `Alterar`, `Deletar`)
- Parte 5: ordem de execução recomendada e resumo das tabelas geradas

---

## Parte 1 – Visão geral

```
projeto1Pob/
├── pom.xml                       → dependências (Hibernate, drivers, Log4j) e build Maven
├── src/
│   ├── META-INF/persistence.xml  → "unidades de persistência": qual banco, usuário, senha, classes
│   ├── log4j2.properties         → para onde e quanto o Log4j/Hibernate escreve de log
│   ├── util/
│   │   ├── util.properties       → escolhe o SGBD (postgresql ou mysql)
│   │   └── Util.java             → abre/fecha a conexão (EntityManagerFactory / EntityManager)
│   ├── modelo/                   → as ENTIDADES (viram tabelas)
│   │   ├── Pessoa.java
│   │   ├── Grupo.java
│   │   └── Mensagem.java
│   └── appconsole/               → os PROGRAMAS executáveis (cada um tem main)
│       ├── Cadastrar.java
│       ├── Listar.java
│       ├── Consultar.java
│       ├── Alterar.java
│       └── Deletar.java
├── log4j2.log                    → arquivo de log gerado ao rodar (ignorado pelo git)
├── bin/ , target/                → .class compilados (Eclipse / Maven)
└── .classpath, .project, .settings/ → configuração do Eclipse
```

### Fluxo quando você roda qualquer classe do `appconsole`

1. `main` executa `new Classe()` → toda a lógica está no **construtor**.
2. O construtor chama `Util.conectar()`:
   1. lê `util/util.properties` → descobre `sgbd=postgresql`;
   2. chama `Persistence.createEntityManagerFactory("hibernate-postgresql")`;
   3. o JPA procura `META-INF/persistence.xml`, acha a unidade `hibernate-postgresql`, e o **Hibernate** (provedor) conecta no PostgreSQL usando o driver JDBC;
   4. como `hbm2ddl.auto=update`, o Hibernate cria/atualiza as tabelas a partir das classes `@Entity`;
   5. cria o `EntityManager` (o objeto que faz `persist`, `remove`, `createQuery`...).
3. O construtor pega o manager com `Util.getManager()` e faz o trabalho (transações, consultas).
4. No fim, `Util.desconectar()` fecha o manager e a factory.
5. Durante tudo isso, o Hibernate escreve SQL e avisos em `log4j2.log` (e **não** no console), por causa do `log4j2.properties`.

---

## Parte 2 – Arquivos estruturais

### 2.1 `pom.xml` (Maven)

O Maven lê esse arquivo para baixar as bibliotecas (jars) e saber como compilar.

| Trecho | Significado |
|---|---|
| `<project xmlns=...>` | Cabeçalho padrão de todo POM (namespace/esquema XML do Maven 4.0.0). |
| `<modelVersion>4.0.0</modelVersion>` | Versão do formato do POM (sempre 4.0.0). |
| `<groupId>projeto1Pob</groupId>` | "Organização" do projeto. Junto com o artifactId identifica o projeto. |
| `<artifactId>projeto1Pob</artifactId>` | Nome do projeto/jar gerado. |
| `<version>0.0.1-SNAPSHOT</version>` | Versão; `SNAPSHOT` = em desenvolvimento. |
| `<maven.compiler.release>21</maven.compiler.release>` | Compila para **Java 21**. |
| `<project.build.sourceEncoding>UTF-8` | Lê os `.java` como UTF-8 (acentos funcionam). |
| `<sourceDirectory>src</sourceDirectory>` | O padrão do Maven seria `src/main/java`; aqui o código fica direto em `src` (estilo projeto Eclipse do professor). |
| `<resources><resource><directory>src` + `<exclude>**/*.java` | Tudo que **não** é `.java` dentro de `src` (`persistence.xml`, `log4j2.properties`, `util.properties`) é copiado para o classpath. Sem isso, o JPA não acharia o `META-INF/persistence.xml` e o `Util` não acharia `util.properties`. |
| `maven-compiler-plugin 3.16.0` | Plugin que compila o código (fixa a versão). |

**Dependências:**

| Dependência | Para que serve |
|---|---|
| `org.hibernate.orm:hibernate-core:7.4.9.Final` | O **provedor JPA**. Traz junto a API `jakarta.persistence` (JPA 3.2) – por isso existem `getSingleResultOrNull()` e `PersistenceConfiguration`. É ele que transforma objetos em SQL. |
| `org.postgresql:postgresql:42.7.13` | Driver JDBC do PostgreSQL (classe `org.postgresql.Driver`). |
| `com.mysql:mysql-connector-j:9.7.0` | Driver JDBC do MySQL (classe `com.mysql.cj.jdbc.Driver`). Só é usado se `sgbd=mysql`. |
| `org.apache.logging.log4j:log4j-core:2.26.1` | Implementação do Log4j 2. O Hibernate usa o JBoss Logging, que detecta o Log4j 2 no classpath e passa a logar por ele; o `Util` também usa (`LogManager.getLogger`). |

### 2.2 `src/META-INF/persistence.xml` (JPA)

Arquivo **obrigatório** do JPA, sempre em `META-INF/`. Define **unidades de persistência** (configurações de conexão com nome).

| Linha(s) | Significado |
|---|---|
| 1 | Declaração XML. |
| 2–4 | Raiz `<persistence>` no namespace Jakarta (JPA 3.x). |
| 6 | `<persistence-unit name="hibernate-postgresql">` – o **nome** que o `Util` passa para `createEntityManagerFactory`. |
| 7 | Descrição livre. |
| 8 | `<provider>` – qual implementação JPA usar: Hibernate. |
| 9–11 | `<class>` – lista as entidades gerenciadas (cada uma vira tabela). |
| 12 | `<shared-cache-mode>NONE` – desliga o cache de 2º nível (todo dado vem do banco; mais previsível em aula). |
| 14 | Driver JDBC. |
| 15 | URL: `jdbc:postgresql://localhost:5432/projeto1pob` → host `localhost`, porta `5432`, banco `projeto1pob` (o banco precisa existir; as tabelas não). |
| 16–17 | Usuário e senha do banco. |
| 19 | `hibernate.hbm2ddl.auto=update` – ao conectar, cria tabelas/colunas que faltam; não apaga dados. (Outros valores: `create`, `create-drop`, `validate`, `none`.) |
| 20 | `format_sql=true` – SQL logado fica indentado. |
| 21 | `show_sql=false` – não imprime SQL no **console** (o SQL vai para o log via `log4j2.properties`). |
| 25–43 | Mesma coisa para MySQL (porta 3306, usuário `root`, senha `ifpb`). Linha 31 `exclude-unlisted-classes=false` permite também detectar entidades não listadas. |

### 2.3 `src/log4j2.properties` (logging)

O Log4j 2 procura automaticamente um arquivo chamado `log4j2.properties` na raiz do classpath.

| Linha(s) | Significado |
|---|---|
| 1 | Comentário: níveis do mais detalhado ao mais grave. Um logger com nível X mostra X e tudo que é mais grave. |
| 4 | `appender.file.type = File` – cria um *appender* (destino) do tipo arquivo. |
| 5 | Nome interno do appender: `FileAppender`. |
| 6 | Arquivo de saída: `log4j2.log` (relativo à pasta onde o programa roda = raiz do projeto). |
| 7 | `append = true` – acrescenta ao final, não sobrescreve a cada execução. |
| 8–9 | Formato de cada linha: `%d{...}` data/hora, `[%t]` thread, `%-5p` nível com 5 caracteres, `%c{1}` nome curto da classe, `%m` mensagem, `%n` quebra de linha. |
| 12 | Logger raiz no nível `info` (vale para quem não tem configuração própria, ex.: o `Util`). |
| 13–14 | O logger raiz escreve no `FileAppender` → **nada vai para o console**, o console fica limpo só com os `println` do programa. |
| 17–18 | Pacote `org.hibernate` só registra `WARN` ou pior (esconde o "falatório" do Hibernate). |
| 21–22 | Exceção: `org.hibernate.SQL` em `debug` → todo SQL executado vai para o log. |
| 25–26 | `org.hibernate.orm.jdbc.bind` em `trace` → os **valores** dos parâmetros (`?`) também vão para o log. |

> Dica: abra `log4j2.log` depois de rodar uma classe para ver exatamente quais `insert`, `update`, `delete` e `select` o Hibernate gerou.

### 2.4 `src/util/util.properties`

Arquivo chave=valor lido pelo `Util`.

| Linha | Significado |
|---|---|
| `sgbd=postgresql` | **O único valor efetivamente usado hoje**: decide qual unidade de persistência abrir. Troque para `mysql` para usar o MySQL. |
| `banco`, `usuario`, `senha`, `ip` | Lidos pelo `Util`, mas só seriam usados no modo programático (`alterarConfiguracao`), que está comentado. Hoje quem manda é o `persistence.xml`. |
| `#ip=...` | Linhas comentadas: IPs alternativos (ex.: servidor do laboratório). |

### 2.5 `src/util/Util.java`

Classe utilitária do professor, só com métodos `static` (não precisa instanciar).

| Linha(s) | Código / significado |
|---|---|
| 1–5 | Cabeçalho do professor. |
| 7 | `package util;` |
| 9–21 | Imports: `Properties` (ler .properties), Log4j (`LogManager`, `Logger`), Hibernate (`JdbcSettings`, `HibernatePersistenceProvider`) e JPA (`EntityManager`, `EntityManagerFactory`, `Persistence`, `PersistenceConfiguration`...). |
| 24 | `private static EntityManager manager;` – o único manager da aplicação (padrão *singleton* simples). |
| 25 | `private static EntityManagerFactory factory;` – "fábrica" de managers; é cara de criar (conecta, lê metadados, roda o `hbm2ddl`), por isso só uma. |
| 26 | Logger do Log4j para esta classe. |
| 28 | `@SuppressWarnings("unused")` – silencia o aviso das variáveis `banco`, `usuario`, `senha`, `ip` que são lidas mas não usadas. |
| 29 | `conectar()` – abre a conexão. |
| 30 | `if (manager == null)` – só conecta se ainda não estiver conectado. |
| 32 | Cria um dicionário `Properties`. |
| 34 | Carrega `/util/util.properties` do classpath. |
| 35–37 | Se falhar, lança `RuntimeException` (a mensagem cita `ip.properties` por herança do modelo do professor; o arquivo real é `util.properties`). Obs.: se o arquivo não existir, `getResourceAsStream` retorna `null` e o erro sai como `NullPointerException`, não `IOException`. |
| 39–43 | Lê cada chave do arquivo. |
| 45–51 | Se `postgresql`: loga e cria a factory a partir da unidade `hibernate-postgresql` do `persistence.xml`. As linhas 49–50 comentadas mostram a alternativa: montar a URL com o `ip` e chamar `alterarConfiguracao`. |
| 53–59 | Mesmo para MySQL. |
| 61 | `factory.createEntityManager()` – cria o manager que as classes do appconsole vão usar. |
| 62 | Log de sucesso. |
| 66–73 | `desconectar()`: se o manager existe e está aberto, fecha manager e factory, zera `manager` (permitindo reconectar) e loga. |
| 75–90 | `alterarConfiguracao(url, usuario, senha)` – faz em **código Java** o mesmo que o `persistence.xml` faz em XML (JPA 3.2 `PersistenceConfiguration`): tipo de transação local, provedor Hibernate, classes gerenciadas, URL/usuário/senha, `hbm2ddl=update`, opções de SQL. Útil para trocar o IP sem editar XML. Não é chamado atualmente. |
| 92–94 | `getManager()` – devolve o manager para as classes do appconsole. |

### 2.6 Arquivos do Eclipse / build

| Arquivo | Papel |
|---|---|
| `.project` | Diz ao Eclipse que é um projeto Java + Maven (natures/builders). |
| `.classpath` | Pastas de código e bibliotecas (Maven Dependencies, JRE) para o Eclipse compilar. |
| `.settings/*.prefs` | Preferências: encoding UTF-8, versão do compilador Java, integração m2e (Maven no Eclipse). |
| `bin/` | Saída de compilação do Eclipse. Está no `.gitignore`, mas alguns `.class` antigos foram versionados antes (ex.: `Apagar.class`, `GeradorID.class`, que não existem mais no código). Não interferem no projeto. |
| `target/` | Saída do Maven (`mvn compile`). |
| `.gitignore` | Ignora `/exemplos`, `/target/`, `/bin/` e `log4j2.log`. |

---

## Parte 3 – Classes de modelo (`src/modelo`)

### Relacionamentos

```
Pessoa  N ──────── N  Grupo          (tabela de junção Pessoa_Grupo)
   1                    1
   │                    │
   N                    N
   └──── Mensagem ──────┘            (Mensagem tem pessoa_id e grupo_id)
```

Conceitos usados nas três classes:

- `@Entity` – a classe vira tabela; cada objeto, uma linha.
- `@Id` + `@GeneratedValue(strategy = GenerationType.IDENTITY)` – chave primária gerada pelo banco (auto-incremento). Por isso não há `setId`.
- Construtor vazio (`public Pessoa() {}`) – **obrigatório** no JPA: o Hibernate usa para recriar objetos lidos do banco.
- **Lado dono** de um relacionamento: o lado **sem** `mappedBy`. Só o que muda no lado dono é gravado no banco. O lado com `mappedBy` é só o "espelho" em memória.
- `cascade = {PERSIST, MERGE}` – ao dar `persist`/`merge` em um objeto, o JPA propaga a operação para os objetos ligados por essa lista. **Não** há `REMOVE`, por isso o `Deletar` apaga as mensagens manualmente.
- Coleções `@OneToMany`/`@ManyToMany` são **LAZY** por padrão: só são lidas do banco quando você acessa (ex.: `p.getGrupos()`).

### 3.1 `Pessoa.java`

| Linha(s) | Significado |
|---|---|
| 13–14 | `@Entity public class Pessoa` → tabela `Pessoa`. |
| 16–18 | `id` gerado pelo banco. |
| 19 | `nome` → coluna `nome`. |
| 21–23 | `@ManyToMany` **sem** `mappedBy` → **Pessoa é o lado dono** do N:N. O Hibernate cria a tabela `Pessoa_Grupo` (colunas `Pessoa_id`, `grupos_id`). Mudar `pessoa.grupos` = inserir/apagar linhas nessa tabela. |
| 25–26 | `@OneToMany(mappedBy = "pessoa")` → lado inverso; quem grava é o campo `pessoa` da `Mensagem`. |
| 28–33 | Construtores (vazio para o JPA; com nome para o programa). |
| 35–53 | Getters/setter. |
| 55–60 | `adicionarGrupo(g)`: se ainda não tem, adiciona e chama `g.adicionarPessoa(this)` → **mantém os dois lados sincronizados**. O `contains` evita recursão infinita (Grupo chama Pessoa que chamaria Grupo...). |
| 62–66 | `removerGrupo(g)`: `remove` devolve `true` se removeu; então avisa o grupo. Mesmo truque anti-recursão. |
| 68–79 | `adicionarMensagem` / `removerMensagem`: idem, ajustando `mensagem.setPessoa(...)`. |
| 81–84 | `toString` – usado nos `println`. Não imprime as listas (evitaria laço infinito Pessoa→Grupo→Pessoa...). |

### 3.2 `Grupo.java`

| Linha(s) | Significado |
|---|---|
| 13–18 | Entidade `Grupo` com `id` e `nome`. |
| 20–21 | `@ManyToMany(mappedBy = "grupos")` → lado **inverso** do N:N (o dono é `Pessoa.grupos`). Tem cascade PERSIST/MERGE: `persist(grupo)` também persiste as pessoas novas da lista. |
| 23–24 | `@OneToMany(mappedBy = "grupo")` → mensagens do grupo; cascade PERSIST faz `persist(grupo)` salvar as mensagens novas. |
| 26–31 | Construtores. |
| 33–51 | Getters/setter. |
| 53–58 | `adicionarPessoa(p)`: adiciona aqui e chama `p.adicionarGrupo(this)` – é **essa chamada** que atualiza o lado dono. |
| 60–64 | `removerPessoa(p)`: remove aqui e chama `p.removerGrupo(this)` (atualiza o lado dono → apaga linha de `Pessoa_Grupo`). |
| 66–72 | `localizarPessoa(nome)`: procura membro pelo nome na lista; devolve `null` se não achar. Equivale ao `localizarAutor` do professor; usado no `Alterar`. |
| 74–85 | `adicionarMensagem` / `removerMensagem` sincronizando `mensagem.setGrupo(...)`. |
| 87–90 | `toString`. |

### 3.3 `Mensagem.java`

| Linha(s) | Significado |
|---|---|
| 9–15 | Entidade com `id`, `datahora` (String) e `texto`. |
| 17–18 | `@ManyToOne Pessoa pessoa` → coluna `pessoa_id` (FK). **Lado dono** do 1:N com Pessoa. |
| 20–21 | `@ManyToOne Grupo grupo` → coluna `grupo_id` (FK). Lado dono do 1:N com Grupo. |
| 23–24 | Construtor vazio (JPA). |
| 26–31 | Construtor completo: chama `setPessoa` e `setGrupo`, que **já adicionam a mensagem nas listas** da pessoa e do grupo. Por isso no `Cadastrar` basta `new Mensagem(...)`, sem guardar em variável. |
| 33–55 | Getters/setters simples. |
| 57–65 | `setPessoa(p)`: (1) se já tinha outra pessoa, tira a mensagem da lista antiga; (2) guarda a nova; (3) se a nova não tem a mensagem na lista, adiciona. Mantém os dois lados coerentes. |
| 71–79 | `setGrupo(g)`: mesma lógica para o grupo. |
| 81–86 | `toString` mostrando só os **nomes** da pessoa e do grupo (ou `null`). |

---

## Parte 4 – appconsole linha por linha

### Esqueleto comum (padrão do professor)

Todas as cinco classes seguem este molde; abaixo ele é explicado uma vez, e nas classes detalho as linhas específicas.

```java
/**********************************                         // cabeçalho padrão do professor
 * IFPB - Curso Superior de Tec. em Sist. para Internet
 * Persistência de Objetos
 **********************************/

package appconsole;                                         // pacote das classes executáveis

import ...;                                                 // EntityManager, TypedQuery, modelo.*, util.Util

public class Xxx {
	private EntityManager manager;                          // manager é ATRIBUTO da classe

	public Xxx() {                                          // toda a lógica fica no CONSTRUTOR
		try {
			Util.conectar();                                // abre factory + manager (Parte 2.5)
			manager = Util.getManager();                    // guarda o manager no atributo
			...                                             // trabalho específico
		} catch (Exception e) {
			System.out.println("excecao=" + e.getMessage()); // qualquer erro é só impresso
		}
		Util.desconectar();                                 // fecha conexão
		System.out.println("\nfim da aplicacao");
	}

	// =================================================
	public static void main(String[] args) {
		new Xxx();                                          // main só instancia
	}
	// =================================================
}
```

**Transações:** toda operação que **altera** o banco (`persist`, `remove`, mudar atributos de objeto gerenciado) precisa estar entre `manager.getTransaction().begin()` e `commit()`. Consultas (`Listar`, `Consultar`) não precisam.

**Dirty checking (update automático):** um objeto lido pelo manager fica *gerenciado*. Se você altera ele dentro de uma transação, no `commit()` o Hibernate compara com o estado original e gera os `UPDATE`/`INSERT`/`DELETE` sozinho — por isso `merge` não é necessário (comentários `//update automatico`).

**`finally` (Alterar e Deletar):** essas classes têm `return` dentro do `try`. Com o molde original, o `return` pularia `Util.desconectar()`. O `finally` sempre executa (mesmo com `return` ou exceção), então a conexão sempre é fechada. Exceção permitida no `CLAUDE.md`.

---

### 4.1 `Cadastrar.java` – insere os dados iniciais

| Linha | Código | Explicação |
|---|---|---|
| 1–4 | cabeçalho | Comentário padrão. |
| 6 | `package appconsole;` | Pacote. |
| 8 | `import jakarta.persistence.EntityManager;` | Tipo do manager. |
| 9–11 | `import modelo.Grupo/Mensagem/Pessoa;` | Entidades usadas. |
| 12 | `import util.Util;` | Classe de conexão. |
| 14 | `public class Cadastrar {` | Início da classe. |
| 15 | `private EntityManager manager;` | Atributo manager. |
| 17 | `public Cadastrar() {` | Construtor = lógica. |
| 18 | `try {` | Protege contra exceções. |
| 19 | `Util.conectar();` | Conecta ao banco (e cria as tabelas na 1ª vez, por causa do `update`). |
| 20 | `manager = Util.getManager();` | Guarda o manager. |
| 22 | `println("cadastrando...")` | Mensagem de progresso. |
| 23 | `Pessoa ana, bruno, carla;` | Declara as variáveis com o nome do dado (padrão do professor). |
| 24–26 | `ana = new Pessoa("Ana Souza"); ...` | Cria 3 objetos **em memória** (estado *new/transient*; ainda não estão no banco, `id` = 0). |
| 28 | `manager.getTransaction().begin();` | Abre a 1ª transação. |
| 29 | `Grupo turma = new Grupo("Turma POB");` | Cria o grupo. |
| 30 | `turma.adicionarPessoa(ana);` | Coloca Ana em `turma.pessoas` e (internamente) `turma` em `ana.grupos`. |
| 31 | `turma.adicionarPessoa(bruno);` | Idem para Bruno. |
| 32–33 | `ana.adicionarGrupo(turma); bruno.adicionarGrupo(turma);` | Liga o **lado dono** explicitamente (exigência do padrão: os dois lados escritos no código). Como as linhas 30–31 já ligaram, o `contains` faz essas chamadas não duplicarem nada. |
| 34 | `new Mensagem("09/09/2026 10:00", "Bom dia turma...", ana, turma);` | Cria mensagem; o construtor chama `setPessoa`/`setGrupo`, que a colocam em `ana.mensagens` e `turma.mensagens`. Não precisa de variável. |
| 35 | `new Mensagem(..., "Cheguei!", bruno, turma);` | Segunda mensagem. |
| 36 | `manager.persist(turma);` | Persiste o grupo. Pelo **cascade PERSIST**: `turma.pessoas` → persiste Ana e Bruno; `turma.mensagens` → persiste as 2 mensagens. Um único `persist` salva o "grafo" inteiro. |
| 37 | `manager.getTransaction().commit();` | Executa os `INSERT`s: Grupo, Pessoa ×2, Mensagem ×2 e as linhas de `Pessoa_Grupo`. Agora os objetos têm `id`. |
| 40 | `begin()` | 2ª transação. |
| 41 | `Grupo projeto = new Grupo("Projeto Final");` | Novo grupo. |
| 42–45 | `projeto.adicionarPessoa(ana/carla); ana/carla.adicionarGrupo(projeto);` | Ana (já salva) e Carla (nova) entram no grupo, os dois lados. |
| 46–47 | `new Mensagem(...)` ×2 | Mensagens de Ana e Carla no projeto (ambas contêm "JPA" – usadas no `Consultar`). |
| 48 | `manager.persist(projeto);` | Persiste projeto; cascade persiste Carla e as mensagens. Ana já é gerenciada, então nada é reinserido – só a nova ligação Ana↔Projeto vira linha em `Pessoa_Grupo`. |
| 49 | `commit()` | Grava. |
| 51 | `println("cadastrou 3 pessoas, 2 grupos e 4 mensagens")` | Resumo. |
| 53–55 | `catch (Exception e) { println("excecao=" + ...) }` | Se der erro (banco desligado, etc.), mostra a mensagem. |
| 56 | `Util.desconectar();` | Fecha a conexão. |
| 57 | `println("\nfim da aplicacao")` | Fim. |
| 60–64 | `main` entre separadores | Só `new Cadastrar();`. |

> Rodar `Cadastrar` duas vezes **duplica** os dados (não há verificação de nome existente) e faz `getSingleResultOrNull` lançar exceção nas outras classes (mais de um resultado).

**Estado do banco após o Cadastrar:**

| Pessoa | Grupos | Mensagens |
|---|---|---|
| Ana Souza | Turma POB, Projeto Final | "Bom dia turma...", "Vamos revisar o uso do JPA..." |
| Bruno Lima | Turma POB | "Cheguei!" |
| Carla Dias | Projeto Final | "Combinado, foco no JPA" |

---

### 4.2 `Listar.java` – mostra tudo

| Linha | Código | Explicação |
|---|---|---|
| 1–6 | cabeçalho e pacote | |
| 8 | `import java.util.List;` | Para as listas de resultados. |
| 10 | `import jakarta.persistence.EntityManager;` | |
| 11 | `import jakarta.persistence.TypedQuery;` | Consulta **tipada** (o resultado já vem como `Pessoa`, `Grupo`...). |
| 12–15 | imports do modelo e Util | |
| 17–18 | classe + atributo manager | |
| 20–23 | construtor, `try`, conectar, pegar manager | |
| 25 | `println("\nlistagem de pessoas:")` | Título. |
| 26 | `TypedQuery<Pessoa> query1 = manager.createQuery("select p from Pessoa p order by p.id", Pessoa.class);` | Cria consulta **JPQL** (fala de classes/atributos, não de tabelas): todas as pessoas, ordenadas por id. |
| 27 | `List<Pessoa> resultados1 = query1.getResultList();` | Executa o `SELECT` e devolve a lista. |
| 28 | `for (Pessoa p : resultados1) {` | Percorre. |
| 29 | `System.out.println(p);` | Usa `Pessoa.toString()`. |
| 30 | `println("  grupos: " + p.getGrupos());` | Acessar a coleção LAZY faz o Hibernate executar outro `SELECT` (junção com `Pessoa_Grupo`). A lista imprime cada `Grupo.toString()`. |
| 31 | `println("  mensagens: " + p.getMensagens());` | Idem, carrega as mensagens da pessoa. |
| 32 | `}` | |
| 34 | título de grupos | |
| 35–36 | `query2` / `resultados2` | Todos os grupos por id. |
| 37–40 | `for` imprimindo grupo e `g.getPessoas()` | Membros de cada grupo. |
| 42 | título de mensagens | |
| 43–44 | `query3` / `resultados3` | Todas as mensagens por id. |
| 45–47 | `for` imprimindo `m` | `Mensagem.toString()` mostra texto, nome da pessoa e do grupo (o Hibernate carrega pessoa/grupo – `@ManyToOne` é EAGER por padrão). |
| 49–54 | catch, desconectar, fim | |
| 56–60 | `main` | `new Listar();` |

---

### 4.3 `Consultar.java` – as 3 consultas exigidas

| Linha | Código | Explicação |
|---|---|---|
| 1–15 | cabeçalho, pacote, imports | `List`, `EntityManager`, `TypedQuery`, `Mensagem`, `Pessoa`, `Util`. |
| 16–17 | classe + atributo manager | |
| 19–22 | construtor, try, conectar, manager | |
| 24 | `TypedQuery<Mensagem> query1;` | Variável para consultas que retornam `Mensagem` (reaproveitada nas consultas 1 e 2). |
| 25 | `TypedQuery<Pessoa> query2;` | Para a consulta que retorna `Pessoa`. |
| 26 | `List<Mensagem> mensagens;` | Resultado das consultas de mensagem. |
| 27 | `List<Pessoa> pessoas;` | Resultado da consulta de pessoa. |
| 28 | `String jpql;` | Texto da consulta, reatribuído a cada uma. (Variáveis no topo – padrão exigido.) |
| **Consulta 1** | | **Mensagens contendo o texto X** |
| 30 | `println("\n--mensagens contendo o texto JPA ")` | Título. |
| 31 | `jpql = "select m from Mensagem m where m.texto like :t";` | `like` compara padrão de texto; `:t` é um **parâmetro nomeado** (evita concatenar strings / SQL injection). |
| 32 | `query1 = manager.createQuery(jpql, Mensagem.class);` | Cria a consulta tipada. |
| 33 | `query1.setParameter("t", "%JPA%");` | `%` = "qualquer coisa"; logo `%JPA%` = contém "JPA" em qualquer posição (diferencia maiúsc./minúsc.). |
| 34 | `mensagens = query1.getResultList();` | Executa. |
| 35–36 | `for (Mensagem m : mensagens) println(m);` | Esperado: as 2 mensagens do Projeto Final. |
| **Consulta 2** | | **Mensagens da pessoa X no grupo X** |
| 38 | título | |
| 39 | `jpql = "select m from Mensagem m where m.pessoa.nome = :p and m.grupo.nome = :g";` | **Navegação por caminho**: `m.pessoa.nome` faz o Hibernate gerar JOIN com `Pessoa` (via `pessoa_id`); idem `m.grupo.nome` com `Grupo`. |
| 40 | `query1 = manager.createQuery(jpql, Mensagem.class);` | Reaproveita `query1`. |
| 41–42 | `setParameter("p", "Ana Souza"); setParameter("g", "Turma POB");` | Valores dos dois parâmetros. |
| 43–45 | executa e imprime | Esperado: "Bom dia turma, aula comeca as 10h". |
| **Consulta 3** | | **Pessoas com N grupos** |
| 47 | título | |
| 48 | `jpql = "select p from Pessoa p where size(p.grupos) = :n";` | `size(colecao)` é função JPQL que conta elementos da coleção; vira um subselect `count(*)` em `Pessoa_Grupo`. |
| 49 | `query2 = manager.createQuery(jpql, Pessoa.class);` | Consulta que retorna `Pessoa`. |
| 50 | `query2.setParameter("n", 2);` | N = 2 (int). |
| 51–53 | executa e imprime | Esperado: Ana Souza (antes do Alterar/Deletar). |
| 55–60 | catch, desconectar, fim | |
| 62–66 | `main` | `new Consultar();` |

---

### 4.4 `Alterar.java` – remove Bruno do grupo Turma POB

| Linha | Código | Explicação |
|---|---|---|
| 1–12 | cabeçalho, pacote, imports | `EntityManager`, `TypedQuery`, `Grupo`, `Pessoa`, `Util`. |
| 14–15 | classe + atributo manager | |
| 17–20 | construtor, try, conectar, manager | |
| 21 | `println("\nobjetivo: remover bruno do grupo turma pob\n")` | Objetivo (padrão do professor). |
| 23 | `manager.getTransaction().begin();` | Abre transação antes de buscar: os objetos buscados ficam gerenciados e as alterações serão gravadas no commit. |
| 25 | `TypedQuery<Pessoa> query1 = manager.createQuery("select p from Pessoa p where p.nome=:n ", Pessoa.class);` | Busca pessoa por nome. |
| 26 | `query1.setParameter("n", "Bruno Lima");` | |
| 27 | `Pessoa bruno = query1.getSingleResultOrNull();` | JPA 3.2: devolve **o** resultado ou `null` se não houver (o antigo `getSingleResult` lançava exceção). Se houver **mais de um**, ainda lança `NonUniqueResultException`. |
| 29–31 | `query2` … `Grupo turma = query2.getSingleResultOrNull();` | Mesma coisa para o grupo "Turma POB". |
| 33 | `if (bruno == null \|\| turma == null) {` | Algum não existe? |
| 34 | `manager.getTransaction().rollback();` | Cancela a transação aberta (nada foi alterado). |
| 35 | `println("\nnao foi possivel localizar ...")` | Avisa. |
| 36 | `return;` | Sai do construtor → o `finally` ainda executa. |
| 39 | `if (turma.localizarPessoa(bruno.getNome()) == null) {` | Checa se a **relação existe** antes de desfazer (equivale ao `localizarAutor` do professor). Acessa `turma.pessoas` (carrega do banco). |
| 40–42 | rollback, mensagem, return | Se Bruno não é membro (ex.: rodou o Alterar duas vezes). |
| 45 | `println(bruno + " participa de " + bruno.getGrupos().size() + " grupo(s)")` | Estado **antes**: Bruno em 1 grupo. |
| 46 | `println(turma + " tem " + turma.getPessoas().size() + " membro(s)")` | Turma com 2 membros. |
| 48 | `// desrelacionar pessoa e grupo` | Comentário. |
| 49 | `turma.removerPessoa(bruno);` | Tira Bruno de `turma.pessoas` e, internamente, chama `bruno.removerGrupo(turma)` → tira a turma de `bruno.grupos` (**lado dono**). |
| 50 | `bruno.removerGrupo(turma);` | Escrito explicitamente para mostrar os dois lados; como já foi removido, `remove` retorna `false` e nada acontece. |
| 51–52 | `//manager.merge(...)` comentados | Não precisa: `bruno` e `turma` estão gerenciados → **dirty checking**. |
| 53 | `manager.getTransaction().commit();` | O Hibernate percebe que `bruno.grupos` mudou e executa `DELETE FROM Pessoa_Grupo WHERE Pessoa_id=?` (e reinsere as linhas que restaram, se houver). A mensagem "Cheguei!" de Bruno **continua** existindo – só a participação foi desfeita. |
| 55–57 | prints "após" | Bruno com 0 grupos, Turma com 1 membro. |
| 59–60 | `catch` | Imprime erro. |
| 61–64 | `finally { Util.desconectar(); println("\nfim da aplicacao"); }` | Sempre fecha, até após `return`. |
| 67–71 | `main` | `new Alterar();` |

---

### 4.5 `Deletar.java` – apaga o grupo Projeto Final

| Linha | Código | Explicação |
|---|---|---|
| 1–15 | cabeçalho, pacote, imports | `ArrayList` (para copiar listas), `EntityManager`, `TypedQuery`, entidades, `Util`. |
| 17–18 | classe + atributo manager | |
| 20–23 | construtor, try, conectar, manager | |
| 24 | `println("\nobjetivo: apagar grupo projeto final\n")` | Objetivo. |
| 26 | `manager.getTransaction().begin();` | Abre transação. |
| 27 | `println("localizar grupo projeto final")` | Progresso. |
| 28 | `TypedQuery<Grupo> query = manager.createQuery("select g from Grupo g where g.nome=:n ", Grupo.class);` | Só uma consulta → nome `query` (padrão). |
| 29 | `query.setParameter("n", "Projeto Final");` | |
| 30 | `Grupo projeto = query.getSingleResultOrNull();` | Busca única. |
| 32–36 | `if (projeto == null) { rollback; println; return; }` | Não achou → cancela e sai (o `finally` fecha). |
| 37 | `System.out.println(projeto);` | Mostra o grupo encontrado. |
| 39 | `println("desligar membros")` | |
| 40 | `for (Pessoa p : new ArrayList<>(projeto.getPessoas())) {` | Percorre uma **cópia** da lista: dentro do laço a lista original é modificada, e modificar a lista que está sendo percorrida causaria `ConcurrentModificationException`. |
| 41 | `projeto.removerPessoa(p);` | Tira `p` do grupo e o grupo de `p.grupos` (lado dono) → no commit, apaga as linhas de `Pessoa_Grupo` desse grupo. Sem isso, a FK em `Pessoa_Grupo` impediria apagar o grupo. |
| 42 | `}` | |
| 44 | `println("apagar mensagens do grupo")` | |
| 45 | `for (Mensagem m : new ArrayList<>(projeto.getMensagens())) {` | Cópia da lista de mensagens, mesmo motivo. |
| 46–47 | `if (m.getPessoa() != null) m.getPessoa().removerMensagem(m);` | Tira a mensagem da lista do autor (memória coerente; o autor continua existindo). |
| 48 | `manager.remove(m);` | Marca a mensagem para `DELETE`. Necessário porque `Grupo.mensagens` **não** tem `cascade REMOVE`, e a FK `grupo_id` impediria apagar o grupo com mensagens. |
| 49 | `}` | |
| 51 | `manager.remove(projeto);` | Marca o grupo para `DELETE`. |
| 52 | `commit()` | Executa, na ordem correta: `DELETE` em `Pessoa_Grupo`, `DELETE` das mensagens, `DELETE` do grupo. Ana e Carla continuam cadastradas. |
| 53 | `println("apagou grupo")` | |
| 55–60 | catch + `finally` (desconectar, fim) | |
| 63–67 | `main` | `new Deletar();` |

---

## Parte 5 – Ordem de execução e tabelas

**Ordem recomendada para apresentar:**

1. (Banco `projeto1pob` criado e vazio no PostgreSQL.)
2. `Cadastrar` → cria tabelas e dados.
3. `Listar` → mostra tudo.
4. `Consultar` → 3 consultas (com o banco recém-cadastrado: 2 msgs com "JPA", 1 msg de Ana na Turma POB, Ana com 2 grupos).
5. `Alterar` → Bruno sai da Turma POB.
6. `Deletar` → some o Projeto Final (e suas 2 mensagens).
7. `Listar` / `Consultar` de novo para comparar.

Para recomeçar do zero: apague as tabelas (ou o banco) e rode `Cadastrar` uma única vez.

**Tabelas geradas pelo Hibernate (`hbm2ddl.auto=update`):**

| Tabela | Colunas | Origem |
|---|---|---|
| `Pessoa` | `id` (PK, identity), `nome` | `@Entity Pessoa` |
| `Grupo` | `id` (PK, identity), `nome` | `@Entity Grupo` |
| `Mensagem` | `id` (PK), `datahora`, `texto`, `pessoa_id` (FK→Pessoa), `grupo_id` (FK→Grupo) | `@Entity Mensagem` + 2 `@ManyToOne` |
| `Pessoa_Grupo` | `Pessoa_id` (FK→Pessoa), `grupos_id` (FK→Grupo) | `@ManyToMany` em `Pessoa.grupos` (lado dono) |

---

## Parte 6 – Resumo dos comandos JPA (CRUD e SQL equivalente)

### 6.1 Ciclo de vida de um objeto

| Estado | Como chega nele | O que significa |
|---|---|---|
| **new / transient** | `new Pessoa("Ana")` | Só existe na memória; o JPA não conhece. |
| **managed** (gerenciado) | `persist`, `find`, resultado de `createQuery`, `merge` | O manager acompanha o objeto; mudanças viram SQL no `commit` (dirty checking). |
| **detached** (desligado) | `manager.close()`, `clear()`, `detach(obj)` | Tem `id`, existe no banco, mas o manager não acompanha mais. Para voltar: `merge`. |
| **removed** | `remove(obj)` | Marcado para `DELETE` no próximo `commit`/`flush`. |

### 6.2 Transações

| Comando | Para que serve | Usado em |
|---|---|---|
| `manager.getTransaction().begin()` | Inicia transação (obrigatório para alterar o banco). | Cadastrar, Alterar, Deletar |
| `manager.getTransaction().commit()` | Envia todos os SQL pendentes (`flush`) e confirma. | Cadastrar, Alterar, Deletar |
| `manager.getTransaction().rollback()` | Desfaz/cancela a transação. | Alterar, Deletar (quando não acha o objeto) |
| `manager.flush()` | Envia o SQL pendente **sem** confirmar (o commit já faz isso). | — |

### 6.3 CRUD

| Operação | Comando JPA | SQL gerado (aprox.) | Onde aparece |
|---|---|---|---|
| **Create** | `manager.persist(obj)` | `INSERT INTO Tabela (...) VALUES (...)` (+ cascade PERSIST nas listas) | `Cadastrar` (`persist(turma)`, `persist(projeto)`) |
| **Read** por id | `manager.find(Pessoa.class, id)` | `SELECT ... FROM Pessoa WHERE id = ?` | — (alternativa à query por nome) |
| **Read** lista | `manager.createQuery(jpql, Classe.class).getResultList()` | `SELECT ... FROM ... [WHERE] [ORDER BY]` | `Listar`, `Consultar` |
| **Read** único | `query.getSingleResultOrNull()` | `SELECT ... WHERE ...` → objeto ou `null` | `Alterar`, `Deletar` |
| **Read** único (antigo) | `query.getSingleResult()` | idem, mas lança `NoResultException` se vazio | — |
| **Update** | alterar objeto gerenciado + `commit()` | `UPDATE Tabela SET ... WHERE id = ?` (ou `INSERT`/`DELETE` em tabela de junção) | `Alterar` (`removerPessoa` → apaga linha de `Pessoa_Grupo`) |
| **Update** de objeto desligado | `manager.merge(obj)` | `SELECT` + `UPDATE` | comentado no `Alterar` (desnecessário) |
| **Delete** | `manager.remove(obj)` | `DELETE FROM Tabela WHERE id = ?` | `Deletar` (mensagens e grupo) |
| Recarregar do banco | `manager.refresh(obj)` | `SELECT ... WHERE id = ?` (sobrescreve memória) | — |

### 6.4 Montando consultas

| Comando | Explicação |
|---|---|
| `TypedQuery<T> q = manager.createQuery(jpql, T.class)` | Cria consulta JPQL tipada. |
| `q.setParameter("nome", valor)` | Preenche `:nome` na JPQL (vira `?` no SQL). |
| `q.getResultList()` | Executa e devolve `List<T>` (vazia se nada). |
| `q.getSingleResultOrNull()` | Devolve 1 objeto ou `null`; erro se houver mais de 1. |
| `q.setMaxResults(n)` / `q.setFirstResult(k)` | Limita/pagina (`LIMIT` / `OFFSET`). |

### 6.5 JPQL × SQL

JPQL usa **nomes de classes e atributos**; o Hibernate traduz para tabelas e colunas.

| JPQL (no projeto) | SQL equivalente (simplificado) |
|---|---|
| `select p from Pessoa p order by p.id` | `SELECT * FROM Pessoa ORDER BY id` |
| `select g from Grupo g where g.nome = :n` | `SELECT * FROM Grupo WHERE nome = ?` |
| `select m from Mensagem m where m.texto like :t` | `SELECT * FROM Mensagem WHERE texto LIKE ?` (`'%JPA%'`) |
| `select m from Mensagem m where m.pessoa.nome = :p and m.grupo.nome = :g` | `SELECT m.* FROM Mensagem m JOIN Pessoa p ON m.pessoa_id = p.id JOIN Grupo g ON m.grupo_id = g.id WHERE p.nome = ? AND g.nome = ?` |
| `select p from Pessoa p where size(p.grupos) = :n` | `SELECT * FROM Pessoa p WHERE (SELECT COUNT(*) FROM Pessoa_Grupo pg WHERE pg.Pessoa_id = p.id) = ?` |

Outros recursos de JPQL úteis (não usados no projeto):

| JPQL | Significado |
|---|---|
| `select p from Pessoa p join p.grupos g where g.nome = :g` | JOIN explícito por coleção (pessoas de um grupo). |
| `select count(m) from Mensagem m` | Agregação (`count`, `sum`, `avg`, `max`, `min`) → `TypedQuery<Long>`. |
| `select g.nome, count(m) from Grupo g join g.mensagens m group by g.nome` | Agrupamento (`GROUP BY` / `HAVING`). |
| `where p.grupos is empty` | Pessoas sem grupo. |
| `where :g member of p.grupos` | Teste de pertencimento numa coleção. |
| `join fetch p.grupos` | Carrega a coleção LAZY na mesma consulta (evita vários SELECTs). |
| `update Pessoa p set p.nome = :n where p.id = :id` / `delete from Mensagem m where ...` | Update/delete em massa com `executeUpdate()` (ignora cascade e sincronização em memória). |

### 6.6 Anotações de mapeamento usadas

| Anotação | Efeito no banco |
|---|---|
| `@Entity` | Classe → tabela. |
| `@Id` | Chave primária. |
| `@GeneratedValue(strategy = IDENTITY)` | PK auto-incremento do banco. |
| `@ManyToOne` | Coluna FK (`pessoa_id`, `grupo_id`) – lado dono. |
| `@OneToMany(mappedBy = "...")` | Lado inverso do 1:N; não gera coluna. |
| `@ManyToMany` (sem `mappedBy`) | Gera tabela de junção (`Pessoa_Grupo`) – lado dono. |
| `@ManyToMany(mappedBy = "...")` | Lado inverso do N:N. |
| `cascade = {PERSIST, MERGE}` | Propaga `persist`/`merge` para os objetos relacionados. |
