package appconsole;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import modelo.Grupo;
import modelo.Mensagem;
import modelo.Pessoa;
import util.Util;

public class Apagar {

    public static void main(String[] args) {
        Util.conectar();
        EntityManager manager = Util.getManager();

        try {
            System.out.println("=== APAGANDO OBJETO COM RELACIONAMENTOS ===\n");

            manager.getTransaction().begin();

            TypedQuery<Grupo> q = manager.createQuery("select g from Grupo g where g.nome = :n", Grupo.class);
            q.setParameter("n", "Projeto Final");
            Grupo grupo = q.getSingleResultOrNull();

            if (grupo == null) {
                manager.getTransaction().rollback();
                System.out.println("Grupo 'Projeto Final' nao encontrado. Execute o Cadastrar antes.");
                return;
            }

            System.out.println("Grupo a ser apagado: " + grupo);
            System.out.println("Membros: " + grupo.getPessoas().size() + " | Mensagens: " + grupo.getMensagens().size());

            List<Pessoa> membros = new ArrayList<>(grupo.getPessoas());
            for (Pessoa pessoa : membros) {
                grupo.removerPessoa(pessoa);
            }

            List<Mensagem> mensagensDoGrupo = new ArrayList<>(grupo.getMensagens());
            for (Mensagem mensagem : mensagensDoGrupo) {
                Pessoa autor = mensagem.getPessoa();
                if (autor != null) {
                    autor.removerMensagem(mensagem);
                }
                manager.remove(mensagem);
            }

            manager.remove(grupo);
            manager.getTransaction().commit();

            System.out.println("\nGrupo, vinculos e mensagens relacionadas apagados com sucesso.");

        } catch (Exception e) {
            if (manager.getTransaction().isActive())
                manager.getTransaction().rollback();
            System.out.println("Erro ao apagar: " + e.getMessage());
            e.printStackTrace();
        } finally {
            Util.desconectar();
        }
    }
}
