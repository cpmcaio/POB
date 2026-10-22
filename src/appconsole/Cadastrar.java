package appconsole;

import jakarta.persistence.EntityManager;
import modelo.Grupo;
import modelo.Mensagem;
import modelo.Pessoa;
import util.Util;

public class Cadastrar {

    public static void main(String[] args) {
        Util.conectar();
        EntityManager manager = Util.getManager();

        try {
            System.out.println("=== CADASTRANDO OBJETOS COM RELACIONAMENTOS ===\n");
            manager.getTransaction().begin();

            // ---------- Pessoas ----------
            Pessoa ana = new Pessoa("Ana Souza");
            Pessoa bruno = new Pessoa("Bruno Lima");
            Pessoa carla = new Pessoa("Carla Dias");

            // ---------- Grupos ----------
            Grupo turma = new Grupo("Turma POB");
            Grupo projeto = new Grupo("Projeto Final");

            // ---------- Relacionamento N:N Pessoa <-> Grupo ----------
            ana.adicionarGrupo(turma);
            bruno.adicionarGrupo(turma);
            ana.adicionarGrupo(projeto);
            carla.adicionarGrupo(projeto);

            // ---------- Mensagens ----------
            new Mensagem("09/09/2026 10:00", "Bom dia turma, aula comeca as 10h", ana, turma);
            new Mensagem("09/09/2026 10:05", "Cheguei!", bruno, turma);
            new Mensagem("09/09/2026 14:00", "Vamos revisar o uso do JPA no projeto final", ana, projeto);
            new Mensagem("09/09/2026 14:10", "Combinado, foco no JPA", carla, projeto);

            // o cascade PERSIST grava grupos e mensagens junto com as pessoas
            manager.persist(ana);
            manager.persist(bruno);
            manager.persist(carla);

            manager.getTransaction().commit();

            System.out.println("Cadastro concluido: 3 pessoas, 2 grupos e 4 mensagens.");

        } catch (Exception e) {
            if (manager.getTransaction().isActive())
                manager.getTransaction().rollback();
            System.out.println("Erro ao cadastrar: " + e.getMessage());
            e.printStackTrace();
        } finally {
            Util.desconectar();
        }
    }
}
