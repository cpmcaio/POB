/**********************************
 * IFPB - Curso Superior de Tec. em Sist. para Internet
 * Persistência de Objetos
 **********************************/

package appconsole;

import java.util.ArrayList;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import modelo.Grupo;
import modelo.Mensagem;
import modelo.Pessoa;
import util.Util;

public class Deletar {
	private EntityManager manager;

	public Deletar() {
		try {
			Util.conectar();
			manager = Util.getManager();
			System.out.println("\nobjetivo: apagar grupo projeto final\n");

			manager.getTransaction().begin();
			System.out.println("localizar grupo projeto final");
			TypedQuery<Grupo> query = manager.createQuery("select g from Grupo g where g.nome=:n ", Grupo.class);
			query.setParameter("n", "Projeto Final");
			Grupo projeto = query.getSingleResultOrNull();

			if (projeto == null) {
				manager.getTransaction().rollback();
				System.out.println("grupo projeto final nao localizado");
				return;
			}
			System.out.println(projeto);

			System.out.println("desligar membros");
			for (Pessoa p : new ArrayList<>(projeto.getPessoas())) {
				projeto.removerPessoa(p);		//update automatico
			}

			System.out.println("apagar mensagens do grupo");
			for (Mensagem m : new ArrayList<>(projeto.getMensagens())) {
				if (m.getPessoa() != null)
					m.getPessoa().removerMensagem(m);
				manager.remove(m);
			}

			manager.remove(projeto);
			manager.getTransaction().commit();
			System.out.println("apagou grupo");

		} catch (Exception e) {
			System.out.println("excecao=" + e.getMessage());
		} finally {
			Util.desconectar();
			System.out.println("\nfim da aplicacao");
		}
	}

	// =================================================
	public static void main(String[] args) {
		new Deletar();
	}
	// =================================================

}
