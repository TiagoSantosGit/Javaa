package projeto.spring.data.aula;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Map;
import jakarta.persistence.Persistence;
import org.junit.Test;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory;
import projeto.spring.data.aula.dao.InterfaceSpringDataUser;
import projeto.spring.data.aula.model.UsuarioSpringData;

public class RepositorioUsuarioTest {
    @Test
    public void consultaEAtualizaUsuariosComParametrosNomeados() {
        try (var factory = Persistence.createEntityManagerFactory("projeto-spring-data-aula", Map.of(
                "jakarta.persistence.jdbc.url", "jdbc:h2:mem:spring_repo",
                "jakarta.persistence.jdbc.driver", "org.h2.Driver",
                "jakarta.persistence.jdbc.user", "sa",
                "jakarta.persistence.jdbc.password", "",
                "hibernate.dialect", "org.hibernate.dialect.H2Dialect",
                "hibernate.hbm2ddl.auto", "create-drop",
                "hibernate.hbm2ddl.halt_on_error", "true"));
                var em = factory.createEntityManager()) {
            InterfaceSpringDataUser repositorio =
                    new JpaRepositoryFactory(em).getRepository(InterfaceSpringDataUser.class);

            em.getTransaction().begin();
            UsuarioSpringData usuario = new UsuarioSpringData();
            usuario.setNome("Ana Souza");
            usuario.setEmail("ana@example.test");
            repositorio.saveAtual(usuario);
            em.flush();
            assertEquals(1, repositorio.buscaPorNome("Sou").size());
            assertEquals(usuario.getId(), repositorio.buscaPorNomeParam("Ana Souza").getId());
            assertTrue(repositorio.buscaPorNome("Outro").isEmpty());

            repositorio.updateEmailPorNome("novo@example.test", "Ana Souza");
            em.clear();
            assertEquals("novo@example.test", repositorio.buscaPorNome("Sou").getFirst().getEmail());

            repositorio.deletePorNome("Ana Souza");
            assertTrue(repositorio.buscaPorNome("Sou").isEmpty());
            em.getTransaction().commit();
        }
    }
}
