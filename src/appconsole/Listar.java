/**********************************
 * IFPB - Curso Superior de Tec. em Sist. para Internet
 * Persistência de Objetos
 **********************************/

package appconsole;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import modelo.Grupo;
import modelo.Mensagem;
import modelo.Pessoa;
import util.Util;

public class Listar {
	private EntityManager manager;

	public Listar() {
		try {
			Util.conectar();
			manager = Util.getManager();

			System.out.println("\nlistagem de pessoas:");
			TypedQuery<Pessoa> query1 = manager.createQuery("select p from Pessoa p order by p.id", Pessoa.class);
			List<Pessoa> resultados1 = query1.getResultList();
			for (Pessoa p : resultados1) {
				System.out.println(p);
				System.out.println("  grupos: " + p.getGrupos());
				System.out.println("  mensagens: " + p.getMensagens());
			}

			System.out.println("\nlistagem de grupos:");
			TypedQuery<Grupo> query2 = manager.createQuery("select g from Grupo g order by g.id", Grupo.class);
			List<Grupo> resultados2 = query2.getResultList();
			for (Grupo g : resultados2) {
				System.out.println(g);
				System.out.println("  membros: " + g.getPessoas());
			}

			System.out.println("\nlistagem de mensagens:");
			TypedQuery<Mensagem> query3 = manager.createQuery("select m from Mensagem m order by m.id", Mensagem.class);
			List<Mensagem> resultados3 = query3.getResultList();
			for (Mensagem m : resultados3) {
				System.out.println(m);
			}

		} catch (Exception e) {
			System.out.println("excecao=" + e.getMessage());
		}
		Util.desconectar();
		System.out.println("\nfim da aplicacao");
	}

	// =================================================
	public static void main(String[] args) {
		new Listar();
	}
	// =================================================

}
