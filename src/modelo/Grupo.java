package modelo;
import java.util.List;
import java.util.ArrayList;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "grupo20242370033_20242370010")
public class Grupo {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	private String nome;

	@ManyToMany(mappedBy = "grupos", fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
	private List<Pessoa> pessoas = new ArrayList<Pessoa>();

	@OneToMany(mappedBy = "grupo", fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
	private List<Mensagem> mensagens = new ArrayList<Mensagem>();

	public Grupo() {
	}

	public Grupo(String nome) {
		this.nome = nome;
	}

	public int getId(){
		return id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public List<Pessoa> getPessoas() {
		return pessoas;
	}

	public List<Mensagem> getMensagens() {
		return mensagens;
	}

    public void adicionarPessoa(Pessoa pessoa) {
        if (!pessoas.contains(pessoa)) {
            pessoas.add(pessoa);
            pessoa.adicionarGrupo(this);
        }
    }

    public void removerPessoa(Pessoa pessoa) {
        if (pessoas.remove(pessoa)) {
            pessoa.removerGrupo(this);
        }
    }

    public Pessoa localizarPessoa(String nome) {
        for (Pessoa p : pessoas) {
            if (p.getNome().equals(nome))
                return p;
        }
        return null;
    }

    public void adicionarMensagem(Mensagem mensagem) {
        if (!mensagens.contains(mensagem)) {
            mensagens.add(mensagem);
            mensagem.setGrupo(this);
        }
    }

    public void removerMensagem(Mensagem mensagem) {
        if (mensagens.remove(mensagem)) {
            mensagem.setGrupo(null);
        }
    }

    @Override
    public String toString() {
        return "Grupo [id=" + id + ", nome=" + nome + "]";
    }

}
