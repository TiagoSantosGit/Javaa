package UserPosDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import conexaoJDBC.SingleConnection;
import model.BeanUserfone;
import model.Telefone;
import model.UserPosJava;

/** Persiste usuários e telefones no esquema JDBC do projeto. */
public class UserPosDAO {
    private final Supplier<Connection> conexao;

    /** Usa a conexão compartilhada configurada pela aplicação. */
    public UserPosDAO() {
        conexao = SingleConnection::getConnection;
    }

    /**
     * Usa uma conexão fornecida pelo chamador. O DAO não fecha a conexão.
     *
     * @param connection conexão JDBC para as operações
     */
    public UserPosDAO(Connection connection) {
        Connection fornecida = Objects.requireNonNull(connection, "connection");
        conexao = () -> fornecida;
    }

    /**
     * Insere um usuário com o nome e o e-mail informados.
     *
     * @param usuario dados do usuário
     */
    public void salvar(UserPosJava usuario) {
        gravar("insert into userposjava (nome, email) values (?, ?)", usuario.getNome(), usuario.getEmail());
    }

    /**
     * Lista os usuários em ordem de identificador.
     *
     * @return lista de usuários, vazia se a tabela não tiver registros
     * @throws SQLException quando a consulta falhar
     */
    public List<UserPosJava> listar() throws SQLException {
        List<UserPosJava> usuarios = new ArrayList<>();
        try (var consulta = connection().prepareStatement("select id, nome, email from userposjava order by id");
                var resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                usuarios.add(lerUsuario(resultado));
            }
        }
        return usuarios;
    }

    /**
     * Busca um usuário por identificador.
     *
     * @param id identificador do usuário
     * @return usuário encontrado ou um objeto vazio quando o registro não existir
     * @throws SQLException quando a consulta falhar
     */
    public UserPosJava buscar(int id) throws SQLException {
        try (var consulta = connection().prepareStatement("select id, nome, email from userposjava where id = ?")) {
            consulta.setInt(1, id);
            try (var resultado = consulta.executeQuery()) {
                return resultado.next() ? lerUsuario(resultado) : new UserPosJava();
            }
        }
    }

    /**
     * Atualiza o nome do usuário identificado no argumento.
     *
     * @param usuario usuário com identificador e nome atualizado
     */
    public void atualizar(UserPosJava usuario) {
        gravar("update userposjava set nome = ? where id = ?", usuario.getNome(), usuario.getId());
    }

    /**
     * Exclui um usuário sem excluir seus telefones.
     *
     * @param id identificador do usuário
     */
    public void deletar(long id) {
        gravar("delete from userposjava where id = ?", id);
    }

    /**
     * Insere um telefone vinculado ao identificador de usuário informado.
     *
     * @param telefone número, tipo e vínculo com o usuário
     */
    public void salvarTelefone(Telefone telefone) {
        gravar("insert into telefoneuser (numero, tipo, usuariopessoa) values (?, ?, ?)",
                telefone.getNumero(), telefone.getTipo(), telefone.getUsuario());
    }

    /**
     * Lista o número e os dados de contato do usuário para cada telefone vinculado.
     *
     * @param idUser identificador do usuário
     * @return contatos encontrados, ordenados pelo identificador do telefone
     */
    public List<BeanUserfone> listaUserFone(Long idUser) {
        List<BeanUserfone> contatos = new ArrayList<>();
        String sql = """
                select u.nome, f.numero, u.email
                from telefoneuser f join userposjava u on f.usuariopessoa = u.id
                where u.id = ?
                order by f.id
                """;
        try (var consulta = connection().prepareStatement(sql)) {
            consulta.setObject(1, idUser);
            try (var resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    BeanUserfone contato = new BeanUserfone();
                    contato.setNumero(resultado.getString("numero"));
                    contato.setNome(resultado.getString("nome"));
                    contato.setEmail(resultado.getString("email"));
                    contatos.add(contato);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Falha ao listar os telefones do usuário", e);
        }
        return contatos;
    }

    /**
     * Exclui os telefones e o usuário na mesma transação.
     *
     * @param idUser identificador do usuário a excluir
     * @throws IllegalStateException quando a transação falhar
     */
    public void deleteFonesPorUser(Long idUser) {
        emTransacao(connection -> {
            atualizar(connection, "delete from telefoneuser where usuariopessoa = ?", idUser);
            atualizar(connection, "delete from userposjava where id = ?", idUser);
        });
    }

    private static UserPosJava lerUsuario(ResultSet resultado) throws SQLException {
        UserPosJava usuario = new UserPosJava();
        usuario.setId(resultado.getLong("id"));
        usuario.setNome(resultado.getString("nome"));
        usuario.setEmail(resultado.getString("email"));
        return usuario;
    }

    private Connection connection() {
        return Objects.requireNonNull(conexao.get(), "A conexão JDBC precisa ser configurada");
    }

    private void gravar(String sql, Object... parametros) {
        emTransacao(connection -> atualizar(connection, sql, parametros));
    }

    private void emTransacao(Escrita escrita) {
        Connection connection = connection();
        try {
            boolean autoCommit = connection.getAutoCommit();
            if (autoCommit) {
                connection.setAutoCommit(false);
            }
            boolean transacaoEncerrada = false;
            try {
                escrita.executar(connection);
                connection.commit();
                transacaoEncerrada = true;
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                    transacaoEncerrada = true;
                } catch (SQLException falhaRollback) {
                    e.addSuppressed(falhaRollback);
                }
                throw e;
            } finally {
                if (autoCommit && transacaoEncerrada) {
                    connection.setAutoCommit(true);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Falha na operação de escrita", e);
        }
    }

    private static void atualizar(Connection connection, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement comando = connection.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                comando.setObject(i + 1, parametros[i]);
            }
            comando.executeUpdate();
        }
    }

    @FunctionalInterface
    private interface Escrita {
        void executar(Connection connection) throws SQLException;
    }
}
