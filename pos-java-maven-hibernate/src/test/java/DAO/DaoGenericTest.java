package DAO;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Map;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Persistence;
import Model.UsuarioPessoa;
import org.junit.Test;

public class DaoGenericTest {
    @Test
    public void persisteConsultaAtualizaEExcluiEmH2() {
        try (var factory = Persistence.createEntityManagerFactory("pos-java-maven-hibernate", Map.of(
                "jakarta.persistence.jdbc.url", "jdbc:h2:mem:hibernate_dao",
                "jakarta.persistence.jdbc.driver", "org.h2.Driver",
                "jakarta.persistence.jdbc.user", "sa",
                "jakarta.persistence.jdbc.password", "",
                "hibernate.connection.url", "jdbc:h2:mem:hibernate_dao",
                "hibernate.dialect", "org.hibernate.dialect.H2Dialect",
                "hibernate.hbm2ddl.auto", "create-drop",
                "hibernate.hbm2ddl.halt_on_error", "true"));
                var em = factory.createEntityManager()) {
            DaoGeneric<UsuarioPessoa> dao = new DaoGeneric<>(em);
            UsuarioPessoa pessoa = new UsuarioPessoa();
            pessoa.setNome("Ana");
            dao.salvar(pessoa);
            em.clear();

            assertEquals("Ana", dao.pesquisar2(pessoa.getId(), UsuarioPessoa.class).getNome());
            pessoa.setNome("Beatriz");
            assertEquals("Beatriz", dao.updateMerge(pessoa).getNome());
            assertEquals(1, dao.listar(UsuarioPessoa.class).size());

            assertThrows(IllegalArgumentException.class, () -> dao.salvar(null));
            assertFalse(em.getTransaction().isActive());

            dao.deletarPoID(pessoa);
            assertTrue(dao.listar(UsuarioPessoa.class).isEmpty());
            assertThrows(NoResultException.class, () -> dao.pesquisar2(pessoa.getId(), UsuarioPessoa.class));
        }
    }
}
