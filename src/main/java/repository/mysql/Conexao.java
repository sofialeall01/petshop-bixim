package repository.mysql;

import repository.Repository;

import java.sql.Statement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
public class Conexao {
    private static Connection conexao;
    private Conexao() {
    }
    public static Connection getConexao() {
        try {
            if (conexao == null || conexao.isClosed()) {
                try {
                    String url = "jdbc:mysql://localhost:3306/petshop";
                    String usuario = "root";
                    String senha = "s2004";
                    conexao = DriverManager.getConnection(
                            url,
                            usuario,
                            senha
                    );
                    
                } catch (SQLException e) {
                    throw new RuntimeException(
                            "Erro ao conectar ao banco de dados.",
                            e
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return conexao;
    }
    
public static void limparBanco() {

    String sql = """
        SET FOREIGN_KEY_CHECKS = 0;

        DELETE FROM servico_prestado;
        DELETE FROM servico_interno;
        DELETE FROM servico_externo;
        DELETE FROM pet;
        DELETE FROM servico;
        DELETE FROM cliente;

        SET FOREIGN_KEY_CHECKS = 1;
    """;

    try (Connection conexao = getConexao();
         Statement comando = conexao.createStatement()) {

        comando.execute("SET FOREIGN_KEY_CHECKS = 0");

        comando.executeUpdate("DELETE FROM servico_prestado");
        comando.executeUpdate("DELETE FROM servico_interno");
        comando.executeUpdate("DELETE FROM servico_externo");
        comando.executeUpdate("DELETE FROM pet");
        comando.executeUpdate("DELETE FROM servico");
        comando.executeUpdate("DELETE FROM cliente");

        comando.execute("SET FOREIGN_KEY_CHECKS = 1");

    } catch (SQLException e) {
        throw new RuntimeException("Erro ao limpar o banco de dados.", e);
    }
}


}