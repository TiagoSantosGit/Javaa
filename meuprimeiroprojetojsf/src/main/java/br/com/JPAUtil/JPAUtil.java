package br.com.JPAUtil;

import java.util.Objects;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.context.RequestScoped;
import javax.enterprise.inject.Disposes;
import javax.enterprise.inject.Produces;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

/** Gerencia a fábrica JPA da aplicação e os gerenciadores de cada requisição CDI. */
@ApplicationScoped
public class JPAUtil {
    private EntityManagerFactory factory;

    /** Construtor utilizado pelo CDI antes de iniciar a aplicação. */
    public JPAUtil() {
    }

    /** Inicializa a unidade de persistência configurada para a aplicação web. */
    @PostConstruct
    public void iniciarFactory() {
        factory = Persistence.createEntityManagerFactory("meuprimeiroprojetojsf");
    }

    JPAUtil(EntityManagerFactory factory) {
        this.factory = Objects.requireNonNull(factory, "factory");
    }

    /**
     * Cria um gerenciador JPA associado à requisição CDI.
     * @return novo gerenciador de entidades
     */
    @Produces
    @RequestScoped
    public EntityManager getEntityManager() {
        return factory.createEntityManager();
    }

    /**
     * Libera o gerenciador quando a requisição termina.
     * @param entityManager gerenciador produzido para a requisição
     */
    public void fecharEntityManager(@Disposes EntityManager entityManager) {
        if (entityManager.isOpen()) {
            entityManager.close();
        }
    }

    /**
     * Retorna o identificador conhecido pelo provedor JPA.
     * @param entity entidade mapeada
     * @return identificador da entidade, possivelmente nulo
     */
    public Object getPrimaryKey(Object entity) {
        return factory.getPersistenceUnitUtil().getIdentifier(entity);
    }

    /** Libera a fábrica ao encerrar o contexto da aplicação. */
    @PreDestroy
    public void fecharFactory() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }
}
