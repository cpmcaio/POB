package appconsole;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import modelo.Grupo;
import modelo.Pessoa;
import util.Util;

public class Alterar {

    public static void main(String[] args) {
        Util.conectar();
        EntityManager manager = Util.getManager();

        try {
            manager.getTransaction().begin();

            TypedQuery<Pessoa> q1 = manager.createQuery("select p from Pessoa p where p.nome = :n", Pessoa.class);
            q1.setParameter("n", "Bruno Lima");
            Pessoa pessoa = q1.getSingleResultOrNull();

            TypedQuery<Grupo> q2 = manager.createQuery("select g from Grupo g where g.nome = :n", Grupo.class);
            q2.setParameter("n", "Turma POB");
            Grupo grupo = q2.getSingleResultOrNull();

            if (pessoa == null || grupo == null) {
                manager.getTransaction().rollback();
                System.out.println("Pessoa/Grupo nao encontrados. Execute o Cadastrar antes.");
                return;
            }

            System.out.println("=== ANTES DA ALTERACAO ===");
            System.out.println(pessoa.getNome() + " participa de " + pessoa.getGrupos().size() + " grupo(s)");
            System.out.println(grupo.getNome() + " tem " + grupo.getPessoas().size() + " membro(s)");

            grupo.removerPessoa(pessoa);    // update automatico no commit
            manager.getTransaction().commit();

            System.out.println("\n=== DEPOIS DA ALTERACAO ===");
            System.out.println(pessoa.getNome() + " participa de " + pessoa.getGrupos().size() + " grupo(s)");
            System.out.println(grupo.getNome() + " tem " + grupo.getPessoas().size() + " membro(s)");

        } catch (Exception e) {
            if (manager.getTransaction().isActive())
                manager.getTransaction().rollback();
            System.out.println("Erro ao alterar: " + e.getMessage());
            e.printStackTrace();
        } finally {
            Util.desconectar();
        }
    }
}
