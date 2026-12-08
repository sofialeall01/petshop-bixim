package repository.mysql;
import model.Cliente;
import repository.Repository;

import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

public class ClienteRepositoryMysql implements Repository<Cliente> {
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
            throw new RuntimeException(
                    "Erro ao inserir cliente.",
                    e
            );
        }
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
                return new Cliente(
                        resultado.getInt("id"),

                        resultado.getString("nome"),
                        resultado.getString("telefone")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao buscar cliente.",
                    e
            );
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
            throw new RuntimeException(
                    "Erro ao listar clientes.",
                    e
            );
        }
        return clientes;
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
            throw new RuntimeException(
                    "Erro ao remover cliente.",
                    e
            );
        }
}
    public void carregarDados(String caminhoArquivo) {
        File arquivo = new File(caminhoArquivo);

        try (Scanner scanner = new Scanner(arquivo, "UTF-8")) {
            while (scanner.hasNextLine()) {
                String linha = scanner.nextLine();
                String[] dados = linha.split(",");

                int id = Integer.parseInt(dados[0].trim());
                String nome = dados[1].trim();
                String telefone = dados[2].trim();

                Cliente cliente = new Cliente(id, nome, telefone);

               
                adicionar(cliente);
            }

            System.out.println("Dados de clientes carregados com sucesso!");

        } catch (FileNotFoundException e) {
            System.out.println("Arquivo não encontrado: " + e.getMessage());
        }
    }
}