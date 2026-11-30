package repositorio;

import java.util.List;

import jakarta.persistence.TypedQuery;
import modelo.Pessoa;

public class RepositorioPessoa extends Repositorio<Pessoa> {

	public Pessoa localizarNome(String nome) {
		TypedQuery<Pessoa> q = manager.createQuery("""
				select p from Pessoa p where p.nome = :n""", Pessoa.class);
		q.setParameter("n", nome);
		return q.getSingleResultOrNull();
	}

	// consulta 3: pessoas que participam de N grupos
	public List<Pessoa> consultarPessoasComNGrupos(int n) {
		TypedQuery<Pessoa> q = manager.createQuery("""
				select p from Pessoa p
				where size(p.grupos) = :n
				order by p.id""", Pessoa.class);
		q.setParameter("n", n);
		return q.getResultList();
	}
}
