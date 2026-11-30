package servico;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

import modelo.Grupo;
import modelo.Mensagem;
import modelo.Pessoa;
import repositorio.Repositorio;
import repositorio.RepositorioGrupo;
import repositorio.RepositorioMensagem;
import repositorio.RepositorioPessoa;

public class ServicoMensagem {
	protected static RepositorioMensagem repMensagem = new RepositorioMensagem();
	protected static RepositorioPessoa repPessoa = new RepositorioPessoa();
	protected static RepositorioGrupo repGrupo = new RepositorioGrupo();

	// STRICT rejeita datas como 31/02/2026
	private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/uuuu")
			.withResolverStyle(ResolverStyle.STRICT);

	private ServicoMensagem() {
	}

	public static Mensagem localizar(int id) {
		return repMensagem.localizar(id);
	}

	public static void cadastrar(String data, String texto, int idPessoa, int idGrupo) throws Exception {
		try {
			Repositorio.begin();

			LocalDate dia = validarData(data);
			texto = validarTexto(texto);

			Pessoa p = repPessoa.localizar(idPessoa);
			if (p == null)
				throw new Exception("criar mensagem - pessoa inexistente: " + idPessoa);
			Grupo g = repGrupo.localizar(idGrupo);
			if (g == null)
				throw new Exception("criar mensagem - grupo inexistente: " + idGrupo);
			if (!g.getPessoas().contains(p))
				throw new Exception("criar mensagem - " + p.getNome() + " nao e membro do grupo " + g.getNome());

			repMensagem.persistir(new Mensagem(dia, texto, p, g));
			Repositorio.commit();

		} catch (Exception e) {
			Repositorio.rollback();
			throw e;
		}
	}

	public static void alterar(int id, String data, String texto) throws Exception {
		try {
			Repositorio.begin();

			Mensagem m = repMensagem.localizar(id);
			if (m == null)
				throw new Exception("alterar mensagem - mensagem inexistente: " + id);

			LocalDate dia = validarData(data);
			texto = validarTexto(texto);

			m.setData(dia);
			m.setTexto(texto);
			repMensagem.atualizar(m);
			Repositorio.commit();

		} catch (Exception e) {
			Repositorio.rollback();
			throw e;
		}
	}

	public static void apagar(int id) throws Exception {
		try {
			Repositorio.begin();

			Mensagem m = repMensagem.localizar(id);
			if (m == null)
				throw new Exception("apagar mensagem - mensagem inexistente: " + id);

			// retirar das colecoes da pessoa e do grupo antes de apagar
			m.setPessoa(null);
			m.setGrupo(null);
			repMensagem.deletar(m);
			Repositorio.commit();

		} catch (Exception e) {
			Repositorio.rollback();
			throw e;
		}
	}

	public static List<Mensagem> listar() {
		return repMensagem.listar();
	}

	public static String formatar(LocalDate data) {
		return data == null ? "" : data.format(FORMATO);
	}

	public static List<Mensagem> consultarPorTexto(String texto) throws Exception {
		if (texto == null || texto.isBlank())
			throw new Exception("informe o texto a procurar");
		return repMensagem.consultarPorTexto(texto.trim());
	}

	public static List<Mensagem> consultarPorPessoaEGrupo(String pessoa, String grupo) throws Exception {
		if (pessoa == null || pessoa.isBlank() || grupo == null || grupo.isBlank())
			throw new Exception("informe o nome da pessoa e o nome do grupo");
		return repMensagem.consultarPorPessoaEGrupo(pessoa.trim(), grupo.trim());
	}

	private static LocalDate validarData(String data) throws Exception {
		if (data == null || data.isBlank())
			throw new Exception("data da mensagem e obrigatoria");
		LocalDate dia;
		try {
			dia = LocalDate.parse(data.trim(), FORMATO);
		} catch (DateTimeParseException e) {
			throw new Exception("data invalida (use dd/mm/aaaa): " + data);
		}
		if (dia.isAfter(LocalDate.now()))
			throw new Exception("data da mensagem nao pode estar no futuro");
		return dia;
	}

	// retorna o texto sem espacos nas pontas
	private static String validarTexto(String texto) throws Exception {
		if (texto == null || texto.isBlank())
			throw new Exception("texto da mensagem e obrigatorio");
		texto = texto.trim();
		if (texto.length() > 255)
			throw new Exception("texto da mensagem deve ter no maximo 255 caracteres");
		return texto;
	}
}
