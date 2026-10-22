package appconsole;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import modelo.Grupo;
import modelo.Mensagem;
import modelo.Pessoa;
import util.Util;

public class Listar {
	public static void main(String[] args) {
		Util.conectar();
		EntityManager manager = Util.getManager();

		System.out.println("--- PESSOAS ---");
		TypedQuery<Pessoa> query1 = manager.createQuery("select p from Pessoa p order by p.id", Pessoa.class);
		List<Pessoa> pessoas = query1.getResultList();
		for (Pessoa pessoa : pessoas) {
			System.out.println(pessoa);
			System.out.println("  grupos: " + pessoa.getGrupos());
			System.out.println("  mensagens: " + pessoa.getMensagens());
		}

		System.out.println("\n--- GRUPOS ---");
		TypedQuery<Grupo> query2 = manager.createQuery("select g from Grupo g order by g.id", Grupo.class);
		List<Grupo> grupos = query2.getResultList();
		for (Grupo grupo : grupos) {
			System.out.println(grupo);
			System.out.println("  membros: " + grupo.getPessoas());
		}

		System.out.println("\n--- MENSAGENS ---");
		TypedQuery<Mensagem> query3 = manager.createQuery("select m from Mensagem m order by m.id", Mensagem.class);
		List<Mensagem> mensagens = query3.getResultList();
		for (Mensagem mensagem : mensagens) {
			System.out.println(mensagem);
		}
		Util.desconectar();
	}
}
