package repositorio;
import java.util.List;

//assinatura "padrao" dos metodos crud de todos repositorios
public interface CRUDInterface<T> {
	public void persistir(T obj);
	public T localizar(int id);
	public T atualizar(T obj);
	public void deletar(T obj) ;
	public List<T> listar();
}
