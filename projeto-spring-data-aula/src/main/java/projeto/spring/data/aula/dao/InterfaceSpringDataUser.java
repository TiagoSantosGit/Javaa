package projeto.spring.data.aula.dao;

import java.util.List;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import projeto.spring.data.aula.model.UsuarioSpringData;

/** Repositório de usuários com consultas e operações de escrita por nome. */
@Repository
public interface InterfaceSpringDataUser extends CrudRepository<UsuarioSpringData, Long> {

    /**
     * Busca usuários cujo nome contém o trecho informado.
     * @param nome trecho do nome
     * @return usuários encontrados
     */
    @Transactional(readOnly = true)
    @Query("select u from UsuarioSpringData u where u.nome like %:nome%")
    List<UsuarioSpringData> buscaPorNome(@Param("nome") String nome);

    /**
     * Busca um usuário por nome exato, com bloqueio de leitura durante a transação.
     * @param nome nome completo a buscar
     * @return usuário encontrado ou {@code null} quando não houver registro
     */
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Transactional(readOnly = true)
    @Query("select u from UsuarioSpringData u where u.nome = :nome")
    UsuarioSpringData buscaPorNomeParam(@Param("nome") String nome);

    /**
     * Salva o estado atual de uma entidade de usuário.
     * @param <S> tipo concreto do usuário
     * @param entity entidade a salvar
     * @return entidade retornada pelo repositório
     */
    default <S extends UsuarioSpringData> S saveAtual(S entity) {
        return save(entity);
    }

    /**
     * Exclui usuários cujo nome corresponde exatamente ao argumento.
     * @param nome nome a remover
     */
    @Modifying
    @Transactional(timeout = 5)
    @Query("delete from UsuarioSpringData u where u.nome = :nome")
    void deletePorNome(@Param("nome") String nome);

    /**
     * Atualiza o e-mail dos usuários com o nome indicado.
     * @param email novo e-mail
     * @param nome nome que identifica os registros
     */
    @Modifying
    @Transactional
    @Query("update UsuarioSpringData u set u.email = :email where u.nome = :nome")
    void updateEmailPorNome(@Param("email") String email, @Param("nome") String nome);
}
