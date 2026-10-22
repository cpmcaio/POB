package modelo;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;

@Entity
public class Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String nome;

    // lado dono do relacionamento N:N (gera a tabela pessoa_grupo)
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Grupo> grupos = new ArrayList<>();

    @OneToMany(mappedBy = "pessoa", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Mensagem> mensagens = new ArrayList<>();

    public Pessoa() {
    }

    public Pessoa(String nome) {
        this.nome = nome;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public List<Grupo> getGrupos() {
        return grupos;
    }

    public List<Mensagem> getMensagens() {
        return mensagens;
    }

    public void adicionarGrupo(Grupo grupo) {
        if (!grupos.contains(grupo)) {
            grupos.add(grupo);
            grupo.adicionarPessoa(this);
        }
    }

    public void removerGrupo(Grupo grupo) {
        if (grupos.remove(grupo)) {
            grupo.removerPessoa(this);
        }
    }

    public void adicionarMensagem(Mensagem mensagem) {
        if (!mensagens.contains(mensagem)) {
            mensagens.add(mensagem);
            mensagem.setPessoa(this);
        }
    }

    public void removerMensagem(Mensagem mensagem) {
        if (mensagens.remove(mensagem)) {
            mensagem.setPessoa(null);
        }
    }

    @Override
    public String toString() {
        return "Pessoa [id=" + id + ", nome=" + nome + "]";
    }
}
