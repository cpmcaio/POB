package modelo;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "mensagem20242370033_20242370010")
public class Mensagem {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	private LocalDate data;
	private String texto;

	@ManyToOne(fetch = FetchType.LAZY)
	private Pessoa pessoa;

	@ManyToOne(fetch = FetchType.LAZY)
	private Grupo grupo;

	public Mensagem() {
	}

	public Mensagem(LocalDate data, String texto, Pessoa pessoa, Grupo grupo) {
        this.data = data;
        this.texto = texto;
        setPessoa(pessoa);
        setGrupo(grupo);
    }

	public int getId() {
    	return id;
    }

    public LocalDate getData() {
    	return data;
    }

    public void setData(LocalDate data) {
    	this.data = data;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public Pessoa getPessoa() {
    	return pessoa;
    }

    public void setPessoa(Pessoa pessoa) {
        if (this.pessoa != null && this.pessoa != pessoa) {
            this.pessoa.getMensagens().remove(this);
        }
        this.pessoa = pessoa;
        if (pessoa != null && !pessoa.getMensagens().contains(this)) {
            pessoa.getMensagens().add(this);
        }
    }

    public Grupo getGrupo() {
        return grupo;
    }
    
    public void setGrupo(Grupo grupo) {
        if (this.grupo != null && this.grupo != grupo) {
            this.grupo.getMensagens().remove(this);
        }
        this.grupo = grupo;
        if (grupo != null && !grupo.getMensagens().contains(this)) {
            grupo.getMensagens().add(this);
        }
    }

    @Override
    public String toString() {
        return "Mensagem [id=" + id + ", data=" + data + ", texto=" + texto +
                ", pessoa=" + (pessoa != null ? pessoa.getNome() : "null") +
                ", grupo=" + (grupo != null ? grupo.getNome() : "null") + "]";
    }
}
