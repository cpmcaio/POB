package repositorio;

import jakarta.persistence.TypedQuery;
import modelo.Grupo;

public class RepositorioGrupo extends Repositorio<Grupo> {

	public Grupo localizarNome(String nome) {
		TypedQuery<Grupo> q = manager.createQuery("""
				select g from Grupo g where g.nome = :n""", Grupo.class);
		q.setParameter("n", nome);
		return q.getSingleResultOrNull();
	}
}
