package servico;

import java.util.ArrayList;
import java.util.List;

import modelo.Grupo;
import modelo.Mensagem;
import modelo.Pessoa;
import repositorio.Repositorio;
import repositorio.RepositorioGrupo;
import repositorio.RepositorioMensagem;
import repositorio.RepositorioPessoa;

public class ServicoGrupo {
	protected static RepositorioGrupo repGrupo = new RepositorioGrupo();
	protected static RepositorioPessoa repPessoa = new RepositorioPessoa();
	protected static RepositorioMensagem repMensagem = new RepositorioMensagem();

	private ServicoGrupo() {
	}

	public static Grupo localizar(int id) {
		return repGrupo.localizar(id);
	}

	public static Grupo localizar(String nome) {
		return repGrupo.localizarNome(nome);
	}

	public static void cadastrar(String nome) throws Exception {
		try {
			Repositorio.begin();

			nome = validarNome(nome);
			if (repGrupo.localizarNome(nome) != null)
				throw new Exception("criar grupo - nome ja existe: " + nome);

			repGrupo.persistir(new Grupo(nome));
			Repositorio.commit();

		} catch (Exception e) {
			Repositorio.rollback();
			throw e;
		}
	}

	public static void alterar(int id, String nome) throws Exception {
		try {
			Repositorio.begin();

			Grupo g = repGrupo.localizar(id);
			if (g == null)
				throw new Exception("alterar grupo - grupo inexistente: " + id);

			nome = validarNome(nome);
			Grupo outro = repGrupo.localizarNome(nome);
			if (outro != null && outro.getId() != id)
				throw new Exception("alterar grupo - nome ja existe: " + nome);

			g.setNome(nome);
			repGrupo.atualizar(g);
			Repositorio.commit();

		} catch (Exception e) {
			Repositorio.rollback();
			throw e;
		}
	}

	public static void apagar(int id) throws Exception {
		try {
			Repositorio.begin();

			Grupo g = repGrupo.localizar(id);
			if (g == null)
				throw new Exception("apagar grupo - grupo inexistente: " + id);

			for (Pessoa p : new ArrayList<>(g.getPessoas()))
				g.removerPessoa(p);

			for (Mensagem m : new ArrayList<>(g.getMensagens())) {
				m.setPessoa(null);
				m.setGrupo(null);
				repMensagem.deletar(m);
			}

			repGrupo.deletar(g);
			Repositorio.commit();

		} catch (Exception e) {
			Repositorio.rollback();
			throw e;
		}
	}

	public static void adicionarMembro(int idGrupo, int idPessoa) throws Exception {
		try {
			Repositorio.begin();

			Grupo g = repGrupo.localizar(idGrupo);
			Pessoa p = repPessoa.localizar(idPessoa);
			if (g == null || p == null)
				throw new Exception("adicionar membro - grupo ou pessoa inexistente");
			if (g.getPessoas().contains(p))
				throw new Exception("adicionar membro - " + p.getNome() + " ja participa do grupo");

			g.adicionarPessoa(p);
			Repositorio.commit();

		} catch (Exception e) {
			Repositorio.rollback();
			throw e;
		}
	}

	public static void removerMembro(int idGrupo, int idPessoa) throws Exception {
		try {
			Repositorio.begin();

			Grupo g = repGrupo.localizar(idGrupo);
			Pessoa p = repPessoa.localizar(idPessoa);
			if (g == null || p == null)
				throw new Exception("remover membro - grupo ou pessoa inexistente");
			if (!g.getPessoas().contains(p))
				throw new Exception("remover membro - " + p.getNome() + " nao participa do grupo");

			g.removerPessoa(p);
			Repositorio.commit();

		} catch (Exception e) {
			Repositorio.rollback();
			throw e;
		}
	}

	public static List<Grupo> listar() {
		return repGrupo.listar();
	}

	// retorna o nome sem espacos nas pontas
	private static String validarNome(String nome) throws Exception {
		if (nome == null || nome.isBlank())
			throw new Exception("nome do grupo e obrigatorio");
		nome = nome.trim();
		if (nome.length() < 3 || nome.length() > 50)
			throw new Exception("nome do grupo deve ter entre 3 e 50 caracteres");
		return nome;
	}
}
