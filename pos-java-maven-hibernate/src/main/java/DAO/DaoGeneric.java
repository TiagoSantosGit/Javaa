package DAO;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import posjavamavenhibernate.HibernateUtil;

/**
 * Persiste e consulta entidades usando um gerenciador Jakarta Persistence.
 *
 * @param <E> tipo de entidade atendido pelo DAO
 */
public class DaoGeneric<E> {
    private final EntityManager entityManager;

    /** Cria o DAO com um gerenciador da unidade configurada na aplicação. */
    public DaoGeneric() {
        this(HibernateUtil.getEntityManager());
    }

    /**
     * Usa um gerenciador fornecido pelo chamador.
     * @param entityManager gerenciador JPA, cuja abertura e fechamento cabem ao chamador
     */
    public DaoGeneric(EntityManager entityManager) {
        this.entityManager = Objects.requireNonNull(entityManager, "entityManager");
    }

    /**
     * Persiste uma entidade nova em uma transação.
     * @param entidade entidade a persistir
     */
    public void salvar(E entidade) {
        emTransacao(() -> {
            entityManager.persist(entidade);
            return null;
        });
    }

    /**
     * Localiza outra instância gerenciada pelo identificador da entidade.
     * @param entidade entidade que fornece o tipo e o identificador
     * @return instância gerenciada ou {@code null} se não for encontrada
     */
    public E pesquisar(E entidade) {
        return entityManager.find(tipo(entidade), id(entidade));
    }

    /**
     * Busca uma entidade por identificador e tipo.
     * @param id identificador solicitado
     * @param entidade classe persistente
     * @return entidade encontrada
     * @throws NoResultException se o registro não existir
     */
    public E pesquisar2(Long id, Class<E> entidade) {
        E resultado = entityManager.find(entidade, id);
        if (resultado == null) {
            throw new NoResultException("Entidade não encontrada: " + entidade.getSimpleName() + " " + id);
        }
        return resultado;
    }

    /**
     * Copia o estado da entidade para uma instância gerenciada e confirma a atualização.
     * @param entidade instância a atualizar
     * @return instância gerenciada resultante do merge
     */
    public E updateMerge(E entidade) {
        return emTransacao(() -> entityManager.merge(entidade));
    }

    /**
     * Remove a entidade localizada pelo identificador informado.
     * @param entidade entidade que fornece o tipo e o identificador
     */
    public void deletarPoID(E entidade) {
        emTransacao(() -> {
            E gerenciada = pesquisar(entidade);
            if (gerenciada != null) {
                entityManager.remove(gerenciada);
            }
            return null;
        });
    }

    /**
     * Lista todas as entidades do tipo informado.
     * @param entidade classe persistente
     * @return lista dos registros encontrados
     */
    public List<E> listar(Class<E> entidade) {
        var consulta = entityManager.getCriteriaBuilder().createQuery(entidade);
        consulta.select(consulta.from(entidade));
        return entityManager.createQuery(consulta).getResultList();
    }

    /**
     * Retorna o gerenciador para consultas específicas de um DAO derivado.
     * @return gerenciador usado pelo DAO
     */
    public EntityManager getEntityManager() {
        return entityManager;
    }

    @SuppressWarnings("unchecked")
    private Class<E> tipo(E entidade) {
        return (Class<E>) entidade.getClass();
    }

    private Object id(E entidade) {
        return entityManager.getEntityManagerFactory().getPersistenceUnitUtil().getIdentifier(entidade);
    }

    private <T> T emTransacao(Supplier<T> operacao) {
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        try {
            T resultado = operacao.get();
            transaction.commit();
            return resultado;
        } catch (RuntimeException e) {
            if (transaction.isActive()) {
                try {
                    transaction.rollback();
                } catch (RuntimeException falhaRollback) {
                    e.addSuppressed(falhaRollback);
                }
            }
            throw e;
        }
    }
}
