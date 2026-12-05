package repository.mysql;

import model.Servico;
import model.ServicoExterno;
import model.ServicoInterno;
import repository.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ServicoRepositoryMysql implements Repository<Servico>
{
    @Override
    public void adicionar(Servico servico) {

        String sqlServico = """
        INSERT INTO servico (id, descricao, valor)
        VALUES (?, ?, ?)
    """;

        try (Connection conexao = Conexao.getConexao()) {

            // 1. Inserir os dados da classe pai
            try (PreparedStatement comando = conexao.prepareStatement(sqlServico)) {

                comando.setInt(1, servico.getId());
                comando.setString(2, servico.getDescricao());
                comando.setDouble(3, servico.getValor());

                comando.executeUpdate();
            }

            // 2. Verificar qual é o tipo de serviço
            if (servico instanceof ServicoInterno servicoInterno) {

                String sqlInterno = """
                INSERT INTO servico_interno (id, crmv)
                VALUES (?, ?)
            """;

                try (PreparedStatement comando = conexao.prepareStatement(sqlInterno)) {

                    comando.setInt(1, servicoInterno.getId());
                    comando.setString(2, servicoInterno.getCrmv());

                    comando.executeUpdate();
                }

            } else if (servico instanceof ServicoExterno servicoExterno) {

                String sqlExterno = """
                INSERT INTO servico_externo (id, valor_terceirizado)
                VALUES (?, ?)
            """;

                try (PreparedStatement comando = conexao.prepareStatement(sqlExterno)) {

                    comando.setInt(1, servicoExterno.getId());
                    comando.setDouble(2, servicoExterno.getValorterceirizado());

                    comando.executeUpdate();
                }

            } else {
                throw new IllegalArgumentException("Tipo de serviço não reconhecido!");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao adicionar serviço.", e);
        }
    }

    @Override
    public Servico buscarPorId(int id) {
        String sql = """
        SELECT id, descricao, valor, tipo, crmv, valor_terceirizado
        FROM servico
        WHERE id = ?
        """;
        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setInt(1, id);
            ResultSet resultado = comando.executeQuery();
            if (resultado.next()) {
                return montarServico(resultado);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar serviço.", e);
        }
        return null;
    }

    @Override
    public ArrayList<Servico> listar() {
        ArrayList<Servico> lista = new ArrayList<>();
        String sql = """
        SELECT id, descricao, valor, tipo, crmv, valor_terceirizado
        FROM servico
        """;
        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()
        ) {
            while (resultado.next()) {
                lista.add(montarServico(resultado));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar serviços.", e);
        }
        return lista;
    }


    @Override
    public boolean remover(int id) {
        String sql = """
        DELETE FROM servico
        WHERE id = ?
        """;
        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover serviço.", e);
        }
    }


}
