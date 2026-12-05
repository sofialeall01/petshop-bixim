package repository.mysql;

import enumerator.Especie;
import model.Cliente;
import model.Pet;
import repository.Repository;

import java.io.File;
import java.io.FileNotFoundException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class PetRepositoryMysql implements Repository<Pet>
{
    @Override
    public void adicionar(Pet pet) {
        String sql = """
        INSERT INTO pet
        (id, nome, especie, raca, nascimento, id_cliente)
        VALUES (?, ?, ?, ?, ?, ?)
        """;
        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setInt(1, pet.getId());
            comando.setString(2, pet.getNome());
            comando.setString(3, pet.getEspecie().name());
            comando.setString(4, pet.getRaca());
            comando.setObject(5, pet.getNascimento());
            comando.setInt(6, pet.getCliente().getId());
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir pet.", e);
        }
    }

    @Override
    public Pet buscarPorId(int id) {

        if (id == 0) {
            return null;
        }

        String sql = """
        SELECT
            p.id,
            p.nome,
            p.especie,
            p.raca,
            p.nascimento,
            c.id AS cliente_id,
            c.nome AS cliente_nome,
            c.telefone AS cliente_telefone
        FROM pet p
        INNER JOIN cliente c ON p.id_cliente = c.id
        WHERE p.id = ?
    """;

        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {

            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {

                    Cliente cliente = new Cliente(
                            resultado.getInt("cliente_id"),
                            resultado.getString("cliente_nome"),
                            resultado.getString("cliente_telefone")
                    );

                    Pet pet = new Pet(
                            resultado.getInt("id"),
                            resultado.getString("nome"),
                            Especie.valueOf(resultado.getString("especie")),
                            resultado.getString("raca"),
                            cliente,
                            resultado.getDate("nascimento").toLocalDate()
                    );

                    return pet;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar pet por ID.", e);
        }

        return null;
    }

    @Override
    public ArrayList<Pet> listar() {

        ArrayList<Pet> pets = new ArrayList<>();

        String sql = """
        SELECT
            p.id,
            p.nome,
            p.especie,
            p.raca,
            p.nascimento,
            c.id AS cliente_id,
            c.nome AS cliente_nome,
            c.telefone AS cliente_telefone
        FROM pet p
        INNER JOIN cliente c ON p.id_cliente = c.id
    """;

        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()
        ) {

            while (resultado.next()) {

                Cliente cliente = new Cliente(
                        resultado.getInt("cliente_id"),
                        resultado.getString("cliente_nome"),
                        resultado.getString("cliente_telefone")
                );

                Pet pet = new Pet(
                        resultado.getInt("id"),
                        resultado.getString("nome"),
                        Especie.valueOf(resultado.getString("especie")),
                        resultado.getString("raca"),
                        cliente,
                        resultado.getDate("nascimento").toLocalDate()
                );

                pets.add(pet);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao listar pets.",
                    e
            );
        }

        return pets;
    }


    @Override
    public boolean remover(int id) {
        String sql = """
        DELETE FROM pet
        WHERE id = ?
        """;
        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover pet.", e);
        }
    }

    public void carregarDados(String caminhoArquivo, Repository<Cliente> clienteRepository) {

        File arquivo = new File(caminhoArquivo);

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try (Scanner scanner = new Scanner(arquivo, "UTF-8")) {

            while (scanner.hasNextLine()) {

                String linha = scanner.nextLine();
                String[] dados = linha.split(",");

                int id = Integer.parseInt(dados[0].trim());
                String nome = dados[1].trim();

                Especie especie = Especie.valueOf(
                        dados[2].trim().toUpperCase()
                );

                String raca = dados[3].trim();

                LocalDate nascimento = LocalDate.parse(
                        dados[4].trim(), formato
                );

                int idCliente = Integer.parseInt(dados[5].trim());

                Cliente cliente = clienteRepository.buscarPorId(idCliente);

                if (cliente != null) {

                    Pet pet = new Pet(
                            id,
                            nome,
                            especie,
                            raca,
                            cliente,
                            nascimento
                    );

                    adicionar(pet);

                } else {
                    System.out.println("Cliente " + idCliente + " não encontrado!");
                }
            }

            System.out.println("Dados de pets carregados com sucesso!");

        } catch (FileNotFoundException e) {
            System.out.println("Arquivo não encontrado: " + e.getMessage());

        } catch (DateTimeParseException e) {
            System.out.println("Erro no formato de data: " + e.getMessage());
        }
    }
}
