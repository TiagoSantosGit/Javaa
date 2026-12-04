package br.com.JPAUtil;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.util.Map;
import javax.persistence.Persistence;
import org.junit.Test;

public class JPAUtilTest {
    @Test
    public void inicializaUnidadeEFechaRecursosSemPostgreSql() {
        var factory = Persistence.createEntityManagerFactory("meuprimeiroprojetojsf", Map.of(
                "javax.persistence.jdbc.url", "jdbc:h2:mem:",
                "javax.persistence.jdbc.driver", "org.h2.Driver",
                "javax.persistence.jdbc.user", "sa",
                "javax.persistence.jdbc.password", "",
                "hibernate.dialect", "org.hibernate.dialect.H2Dialect",
                "hibernate.hbm2ddl.auto", "create-drop",
                "hibernate.hbm2ddl.halt_on_error", "true",
                "hibernate.connection.driver_class", "org.h2.Driver",
                "hibernate.connection.url", "jdbc:h2:mem:jsf",
                "hibernate.connection.username", "sa"));
        var jpa = new JPAUtil(factory);

        var gerenciador = jpa.getEntityManager();
        try {
            assertEquals(4, factory.getMetamodel().getEntities().size());
            assertEquals(1, ((Number) gerenciador.createNativeQuery("select 1").getSingleResult()).intValue());
        } finally {
            jpa.fecharEntityManager(gerenciador);
            jpa.fecharFactory();
        }

        assertFalse(gerenciador.isOpen());
        assertFalse(factory.isOpen());
    }
}
