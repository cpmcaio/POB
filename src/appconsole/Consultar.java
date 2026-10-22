package appconsole;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import modelo.Mensagem;
import modelo.Pessoa;
import util.Util;

public class Consultar {
    // 1) Quais as mensagens contendo o texto X
    private static void consultarMensagensPorTexto(EntityManager manager, String texto) {
        System.out.println("\n--- Mensagens contendo o texto \"" + texto + "\" ---");

        TypedQuery<Mensagem> q = manager.createQuery(
                "select m from Mensagem m where m.texto like :t", Mensagem.class);
        q.setParameter("t", "%" + texto + "%");
        List<Mensagem> resultado = q.getResultList();
        for (Mensagem mensagem : resultado) {
            System.out.println(mensagem);
        }
    }

    // 2) Quais as mensagens da pessoa X no grupo X
    private static void consultarMensagensPorPessoaEGrupo(EntityManager manager, String nomePessoa, String nomeGrupo) {
        System.out.println("\n--- Mensagens de \"" + nomePessoa + "\" no grupo \"" + nomeGrupo + "\" ---");

        TypedQuery<Mensagem> q = manager.createQuery(
                "select m from Mensagem m where m.pessoa.nome = :p and m.grupo.nome = :g", Mensagem.class);
        q.setParameter("p", nomePessoa);
        q.setParameter("g", nomeGrupo);
        List<Mensagem> resultado = q.getResultList();
        for (Mensagem mensagem : resultado) {
            System.out.println(mensagem + " | Autor: " + mensagem.getPessoa().getNome() + " | Grupo: " + mensagem.getGrupo().getNome());
        }
    }

    // 3) Quais as pessoas com N grupos
    private static void consultarPessoasComNGrupos(EntityManager manager, int n) {
        System.out.println("\n--- Pessoas que participam de " + n + " grupo(s) ---");

        TypedQuery<Pessoa> q = manager.createQuery(
                "select p from Pessoa p where size(p.grupos) = :n", Pessoa.class);
        q.setParameter("n", n);
        List<Pessoa> resultado = q.getResultList();
        for (Pessoa pessoa : resultado) {
            System.out.println(pessoa);
        }
    }

    public static void main(String[] args) {
        Util.conectar();
        EntityManager manager = Util.getManager();
        consultarMensagensPorTexto(manager, "JPA");
        consultarMensagensPorPessoaEGrupo(manager, "Ana Souza", "Turma POB");
        consultarPessoasComNGrupos(manager, 2);

        Util.desconectar();
    }
}
