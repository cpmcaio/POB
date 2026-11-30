package repositorio;

import java.util.List;

import jakarta.persistence.TypedQuery;
import modelo.Mensagem;

public class RepositorioMensagem extends Repositorio<Mensagem> {

	// consulta 1: mensagens contendo um texto
	public List<Mensagem> consultarPorTexto(String texto) {
		TypedQuery<Mensagem> q = manager.createQuery("""
				select m from Mensagem m
				where m.texto like :t
				order by m.id""", Mensagem.class);
		q.setParameter("t", "%" + texto + "%");
		return q.getResultList();
	}

	// consulta 2: mensagens de uma pessoa em um grupo
	public List<Mensagem> consultarPorPessoaEGrupo(String pessoa, String grupo) {
		TypedQuery<Mensagem> q = manager.createQuery("""
				select m from Mensagem m
				where m.pessoa.nome = :p and m.grupo.nome = :g
				order by m.id""", Mensagem.class);
		q.setParameter("p", pessoa);
		q.setParameter("g", grupo);
		return q.getResultList();
	}
}
