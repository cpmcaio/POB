/**********************************
 * IFPB - Curso Superior de Tec. em Sist. para Internet
 * Persistência de Objetos
 **********************************/

package appconsole;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import modelo.Grupo;
import modelo.Pessoa;
import util.Util;

public class Alterar {
	private EntityManager manager;

	public Alterar() {
		try {
			Util.conectar();
			manager = Util.getManager();
			System.out.println("\nobjetivo: remover bruno do grupo turma pob\n");

			manager.getTransaction().begin();

			TypedQuery<Pessoa> query1 = manager.createQuery("select p from Pessoa p where p.nome=:n ", Pessoa.class);
			query1.setParameter("n", "Bruno Lima");
			Pessoa bruno = query1.getSingleResultOrNull();

			TypedQuery<Grupo> query2 = manager.createQuery("select g from Grupo g where g.nome=:n ", Grupo.class);
			query2.setParameter("n", "Turma POB");
			Grupo turma = query2.getSingleResultOrNull();

			if (bruno == null || turma == null) {
				manager.getTransaction().rollback();
				System.out.println("\nnao foi possivel localizar pessoa bruno ou grupo turma pob");
				return;
			}

			if (turma.localizarPessoa(bruno.getNome()) == null) {
				manager.getTransaction().rollback();
				System.out.println("\nbruno e turma pob nao estao relacionados");
				return;
			}

			System.out.println(bruno + " participa de " + bruno.getGrupos().size() + " grupo(s)");
			System.out.println(turma + " tem " + turma.getPessoas().size() + " membro(s)");

			// desrelacionar pessoa e grupo
			turma.removerPessoa(bruno);
			bruno.removerGrupo(turma);
			//manager.merge(turma);		//update automatico
			//manager.merge(bruno);		//update automatico
			manager.getTransaction().commit();

			System.out.println("\napos desrelacionar pessoa e grupo");
			System.out.println(bruno + " participa de " + bruno.getGrupos().size() + " grupo(s)");
			System.out.println(turma + " tem " + turma.getPessoas().size() + " membro(s)");

		} catch (Exception e) {
			System.out.println("excecao=" + e.getMessage());
		} finally {
			Util.desconectar();
			System.out.println("\nfim da aplicacao");
		}
	}

	// =================================================
	public static void main(String[] args) {
		new Alterar();
	}
	// =================================================

}
