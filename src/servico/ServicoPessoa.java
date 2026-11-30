package servico;

import java.util.ArrayList;
import java.util.List;

import modelo.Grupo;
import modelo.Pessoa;
import repositorio.Repositorio;
import repositorio.RepositorioPessoa;

public class ServicoPessoa {
	protected static RepositorioPessoa repPessoa = new RepositorioPessoa();

	private ServicoPessoa() {
	}

	public static Pessoa localizar(int id) {
		return repPessoa.localizar(id);
	}

	public static Pessoa localizar(String nome) {
		return repPessoa.localizarNome(nome);
	}

	public static void cadastrar(String nome) throws Exception {
		try {
			Repositorio.begin();

			nome = validarNome(nome);
			if (repPessoa.localizarNome(nome) != null)
				throw new Exception("criar pessoa - nome ja existe: " + nome);

			repPessoa.persistir(new Pessoa(nome));
			Repositorio.commit();

		} catch (Exception e) {
			Repositorio.rollback();
			throw e;
		}
	}

	public static void alterar(int id, String nome) throws Exception {
		try {
			Repositorio.begin();

			Pessoa p = repPessoa.localizar(id);
			if (p == null)
				throw new Exception("alterar pessoa - pessoa inexistente: " + id);

			nome = validarNome(nome);
			Pessoa outra = repPessoa.localizarNome(nome);
			if (outra != null && outra.getId() != id)
				throw new Exception("alterar pessoa - nome ja existe: " + nome);

			p.setNome(nome);
			repPessoa.atualizar(p);
			Repositorio.commit();

		} catch (Exception e) {
			Repositorio.rollback();
			throw e;
		}
	}

	public static void apagar(int id) throws Exception {
		try {
			Repositorio.begin();

			Pessoa p = repPessoa.localizar(id);
			if (p == null)
				throw new Exception("apagar pessoa - pessoa inexistente: " + id);

			if (!p.getMensagens().isEmpty())
				throw new Exception("apagar pessoa - ela possui " + p.getMensagens().size() + " mensagem(ns)");

			for (Grupo g : new ArrayList<>(p.getGrupos()))
				p.removerGrupo(g);

			repPessoa.deletar(p);
			Repositorio.commit();

		} catch (Exception e) {
			Repositorio.rollback();
			throw e;
		}
	}

	public static List<Pessoa> listar() {
		return repPessoa.listar();
	}

	public static List<Pessoa> consultarPessoasComNGrupos(String n) throws Exception {
		int numero;
		try {
			numero = Integer.parseInt(n.trim());
		} catch (NumberFormatException e) {
			throw new Exception("quantidade de grupos deve ser um numero inteiro");
		}
		if (numero < 0)
			throw new Exception("quantidade de grupos nao pode ser negativa");
		return repPessoa.consultarPessoasComNGrupos(numero);
	}

	// retorna o nome sem espacos nas pontas
	private static String validarNome(String nome) throws Exception {
		if (nome == null || nome.isBlank())
			throw new Exception("nome da pessoa e obrigatorio");
		nome = nome.trim();
		if (nome.length() < 3 || nome.length() > 100)
			throw new Exception("nome da pessoa deve ter entre 3 e 100 caracteres");
		if (!nome.matches("[\\p{L} ]+"))
			throw new Exception("nome da pessoa deve ter apenas letras e espacos");
		return nome;
	}
}
