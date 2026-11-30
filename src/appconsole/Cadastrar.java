/**********************************
 * IFPB - Curso Superior de Tec. em Sist. para Internet
 * Persistência de Objetos
 **********************************/

package appconsole;

import java.time.LocalDate;

import jakarta.persistence.EntityManager;
import modelo.Grupo;
import modelo.Mensagem;
import modelo.Pessoa;
import util.Util;

public class Cadastrar {
	private EntityManager manager;

	public Cadastrar() {
		try {
			Util.conectar();
			manager = Util.getManager();

			System.out.println("cadastrando...");
			Pessoa ana, bruno, carla;
			ana = 	new Pessoa("Ana Souza");
			bruno = new Pessoa("Bruno Lima");
			carla = new Pessoa("Carla Dias");

			manager.getTransaction().begin();
			Grupo turma = new Grupo("Turma POB");
			turma.adicionarPessoa(ana);
			turma.adicionarPessoa(bruno);
			ana.adicionarGrupo(turma);
			bruno.adicionarGrupo(turma);
			new Mensagem(LocalDate.of(2026, 9, 9), "Bom dia turma, aula comeca as 10h", ana, turma);
			new Mensagem(LocalDate.of(2026, 9, 9), "Cheguei!", bruno, turma);
			manager.persist(turma);
			manager.getTransaction().commit();


			manager.getTransaction().begin();
			Grupo projeto = new Grupo("Projeto Final");
			projeto.adicionarPessoa(ana);
			projeto.adicionarPessoa(carla);
			ana.adicionarGrupo(projeto);
			carla.adicionarGrupo(projeto);
			new Mensagem(LocalDate.of(2026, 9, 9), "Vamos revisar o uso do JPA no projeto final", ana, projeto);
			new Mensagem(LocalDate.of(2026, 9, 9), "Combinado, foco no JPA", carla, projeto);
			manager.persist(projeto);
			manager.getTransaction().commit();

			System.out.println("cadastrou 3 pessoas, 2 grupos e 4 mensagens");

		} catch (Exception e) {
			System.out.println("excecao=" + e.getMessage());
		}
		Util.desconectar();
		System.out.println("\nfim da aplicacao");
	}

	// =================================================
	public static void main(String[] args) {
		new Cadastrar();
	}
	// =================================================

}
