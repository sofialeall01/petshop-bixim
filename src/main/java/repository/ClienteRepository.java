package repository;

import model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ClienteRepository implements Repository<Cliente> 
{
    @Override
    public void adicionar(Cliente cliente) {
        String sql = """
        INSERT INTO cliente
        (id, nome, telefone)
        VALUES (?, ?, ?)
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando =
            conexao.prepareStatement(sql)
        ) {
        comando.setInt(1, cliente.getId());
        comando.setString(2, cliente.getNome());
        comando.setString(3, cliente.getTelefone());
        comando.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir cliente.", e);}
    }

    @Override
    public Cliente buscarPorId(int id) {
        String sql = """
        SELECT id, nome, telefone
        FROM cliente
        WHERE id = ?
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando =
            conexao.prepareStatement(sql)
        ) {
            comando.setInt(1, id);
            ResultSet resultado = comando.executeQuery();
            if (resultado.next()) {
                return new Cliente(resultado.getInt("id"),resultado.getString("nome"),resultado.getString("telefone"));
            }   
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar cliente.",e);
        }
        return null;
    }

    @Override
    public ArrayList<Cliente> listar() {
        ArrayList<Cliente> clientes =
        new ArrayList<>();
        String sql = """
        SELECT id, nome, telefone
        FROM cliente
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando =
            conexao.prepareStatement(sql);
            ResultSet resultado =
            comando.executeQuery()
        ) {
            while (resultado.next()) {
            Cliente cliente = new Cliente(
            resultado.getInt("id"),
            resultado.getString("nome"),
            resultado.getString("telefone")
            );
            clientes.add(cliente);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar clientes.",e);
        }
        return clientes;
    }
        
    @Override
    public boolean alterar(int id, Cliente cliente) {
        String sql = """
        UPDATE cliente
        SET nome = ?, telefone = ?

        WHERE id = ?
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando =
            conexao.prepareStatement(sql)
        ) {
            comando.setString(1, cliente.getNome());
            comando.setString(2, cliente.getTelefone());
            comando.setInt(3, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar cliente.",e);
        }
    }
        
    @Override
    public boolean remover(int id) {
        String sql = """
        DELETE FROM cliente
        WHERE id = ?
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando =
            conexao.prepareStatement(sql)
        ) {
            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover cliente.",e);
        }
    }
}
