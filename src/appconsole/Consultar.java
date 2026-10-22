/**********************************
 * IFPB - Curso Superior de Tec. em Sist. para Internet
 * Persistência de Objetos
 **********************************/

package appconsole;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import modelo.Mensagem;
import modelo.Pessoa;
import util.Util;

public class Consultar {
	private EntityManager manager;

	public Consultar() {
		try {
			Util.conectar();
			manager = Util.getManager();

			TypedQuery<Mensagem> query1;
			TypedQuery<Pessoa> query2;
			List<Mensagem> mensagens;
			List<Pessoa> pessoas;
			String jpql;

			System.out.println("\n--mensagens contendo o texto JPA ");
			jpql = "select m from Mensagem m where m.texto like :t";
			query1 = manager.createQuery(jpql, Mensagem.class);
			query1.setParameter("t", "%JPA%");
			mensagens = query1.getResultList();
			for (Mensagem m : mensagens)
				System.out.println(m);

			System.out.println("\n--mensagens da pessoa Ana Souza no grupo Turma POB ");
			jpql = "select m from Mensagem m where m.pessoa.nome = :p and m.grupo.nome = :g";
			query1 = manager.createQuery(jpql, Mensagem.class);
			query1.setParameter("p", "Ana Souza");
			query1.setParameter("g", "Turma POB");
			mensagens = query1.getResultList();
			for (Mensagem m : mensagens)
				System.out.println(m);

			System.out.println("\n--pessoas que participam de 2 grupos ");
			jpql = "select p from Pessoa p where size(p.grupos) = :n";
			query2 = manager.createQuery(jpql, Pessoa.class);
			query2.setParameter("n", 2);
			pessoas = query2.getResultList();
			for (Pessoa p : pessoas)
				System.out.println(p);

		} catch (Exception e) {
			System.out.println("excecao=" + e.getMessage());
		}
		Util.desconectar();
		System.out.println("\nfim da aplicacao");
	}

	// =================================================
	public static void main(String[] args) {
		new Consultar();
	}
	// =================================================

}
