/**********************************
 * IFPB - Bacharelado em Eng. de Software
 * Prof. Fausto Maranhão Ayres
 **********************************/
package repositorio;

import java.lang.reflect.ParameterizedType;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import util.Util;

public abstract class Repositorio<T> implements CRUDInterface<T> {
	protected static EntityManager manager;

	public static void conectar() throws Exception {
		Util.conectar();
		manager = Util.getManager();
	}
	public static void desconectar() throws Exception {
		Util.desconectar();
		manager = null;
	}

	public void persistir(T objeto) {
		manager.persist(objeto);
	}
	@SuppressWarnings("unchecked")
	public T localizar(int id) {
		// inferindo o tipo da classe T
		ParameterizedType type = (ParameterizedType) getClass().getGenericSuperclass();
		Class<T> classe = (Class<T>) type.getActualTypeArguments()[0];

		T resultado = (T) manager.find(classe, id);
		return resultado;
	}
	public T atualizar(T objeto) {
		return manager.merge(objeto);
	}
	
	public void deletar(T objeto) {
		manager.remove(objeto);
	}
	
	@SuppressWarnings("unchecked")
	public List<T> listar() {
		ParameterizedType type = (ParameterizedType) getClass().getGenericSuperclass();
		Class<T> classe = (Class<T>) type.getActualTypeArguments()[0];

		TypedQuery<T> q = manager.createQuery("select x from " + classe.getSimpleName() + " x	order by x.id", classe);
		List<T> resultados = q.getResultList();
		return resultados;
	}

	//**********************************************
	// transação
	//**********************************************
	public static void begin() {
		if (!manager.getTransaction().isActive())
			manager.getTransaction().begin();
	}

	public static void commit() {
		if (manager.getTransaction().isActive()) {
			manager.getTransaction().commit();
			manager.clear(); // limpar cache de memoria
		}
	}

	public static void rollback() {
		if (manager.getTransaction().isActive())
			manager.getTransaction().rollback();
	}

}
