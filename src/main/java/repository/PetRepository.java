package repository;

import enumerator.Especie;
import model.Cliente;
import model.Pet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class PetRepository implements Repository<Pet>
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
        String sql = """
        SELECT p.id, p.nome, p.especie, p.raca, p.nascimento,
               c.id AS cliente_id, c.nome AS cliente_nome, c.telefone AS cliente_telefone
        FROM pet p
        INNER JOIN cliente c ON c.id = p.id_cliente
        WHERE p.id = ?
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setInt(1, id);
            ResultSet resultado = comando.executeQuery();
            if (resultado.next()) {
                return montarPet(resultado);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar pet.", e);
        }
        return null;
    }

    @Override
    public ArrayList<Pet> listar() {
        ArrayList<Pet> lista = new ArrayList<>();
        String sql = """
        SELECT p.id, p.nome, p.especie, p.raca, p.nascimento,
               c.id AS cliente_id, c.nome AS cliente_nome, c.telefone AS cliente_telefone
        FROM pet p
        INNER JOIN cliente c ON c.id = p.id_cliente
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando = conexao.prepareStatement(sql);
            ResultSet resultado = comando.executeQuery()
        ) {
            while (resultado.next()) {
                lista.add(montarPet(resultado));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar pets.", e);
        }
        return lista;
    }

    @Override
    public boolean alterar(int id, Pet pet) {
        String sql = """
        UPDATE pet
        SET nome = ?, especie = ?, raca = ?, nascimento = ?, id_cliente = ?
        WHERE id = ?
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setString(1, pet.getNome());
            comando.setString(2, pet.getEspecie().name());
            comando.setString(3, pet.getRaca());
            comando.setObject(4, pet.getNascimento());
            comando.setInt(5, pet.getCliente().getId());
            comando.setInt(6, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar pet.", e);
        }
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

    // Monta o Pet, com o seu Cliente, a partir da linha atual da consulta
    private Pet montarPet(ResultSet resultado) throws SQLException {
        Cliente cliente = new Cliente(
            resultado.getInt("cliente_id"),
            resultado.getString("cliente_nome"),
            resultado.getString("cliente_telefone")
        );
        return new Pet(
            resultado.getInt("id"),
            resultado.getString("nome"),
            Especie.valueOf(resultado.getString("especie")),
            resultado.getString("raca"),
            cliente,
            resultado.getObject("nascimento", LocalDate.class)
        );
    }
}
