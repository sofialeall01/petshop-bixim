package repository;

import enumerator.Especie;
import model.Cliente;
import model.Pet;
import model.Servico;
import model.ServicoExterno;
import model.ServicoInterno;
import model.ServicoPrestado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class ServicoPrestadoRepository implements Repository<ServicoPrestado>
{
    @Override
    public void adicionar(ServicoPrestado servicoPrestado) {
        String sql = """
        INSERT INTO servico_prestado
        (id, data, valor_cobrado, id_pet, id_servico)
        VALUES (?, ?, ?, ?, ?)
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setInt(1, servicoPrestado.getId());
            comando.setObject(2, servicoPrestado.getData());
            comando.setDouble(3, servicoPrestado.getValorCobrado());
            comando.setInt(4, servicoPrestado.getPet().getId());
            comando.setInt(5, servicoPrestado.getServico().getId());
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir serviço prestado.", e);
        }
    }

    @Override
    public ServicoPrestado buscarPorId(int id) {
        String sql = """
        SELECT sp.id, sp.data, sp.valor_cobrado,
               p.id AS pet_id, p.nome AS pet_nome, p.especie, p.raca, p.nascimento,
               c.id AS cliente_id, c.nome AS cliente_nome, c.telefone AS cliente_telefone,
               s.id AS servico_id, s.descricao, s.valor, s.tipo, s.crmv, s.valor_terceirizado
        FROM servico_prestado sp
        INNER JOIN pet p ON p.id = sp.id_pet
        INNER JOIN cliente c ON c.id = p.id_cliente
        INNER JOIN servico s ON s.id = sp.id_servico
        WHERE sp.id = ?
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setInt(1, id);
            ResultSet resultado = comando.executeQuery();
            if (resultado.next()) {
                return montarServicoPrestado(resultado);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar serviço prestado.", e);
        }
        return null;
    }

    @Override
    public ArrayList<ServicoPrestado> listar() {
        ArrayList<ServicoPrestado> lista = new ArrayList<>();
        String sql = """
        SELECT sp.id, sp.data, sp.valor_cobrado,
               p.id AS pet_id, p.nome AS pet_nome, p.especie, p.raca, p.nascimento,
               c.id AS cliente_id, c.nome AS cliente_nome, c.telefone AS cliente_telefone,
               s.id AS servico_id, s.descricao, s.valor, s.tipo, s.crmv, s.valor_terceirizado
        FROM servico_prestado sp
        INNER JOIN pet p ON p.id = sp.id_pet
        INNER JOIN cliente c ON c.id = p.id_cliente
        INNER JOIN servico s ON s.id = sp.id_servico
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando = conexao.prepareStatement(sql);
            ResultSet resultado = comando.executeQuery()
        ) {
            while (resultado.next()) {
                lista.add(montarServicoPrestado(resultado));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar serviços prestados.", e);
        }
        return lista;
    }

    @Override
    public boolean alterar(int id, ServicoPrestado servicoPrestado) {
        String sql = """
        UPDATE servico_prestado
        SET data = ?, valor_cobrado = ?, id_pet = ?, id_servico = ?
        WHERE id = ?
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setObject(1, servicoPrestado.getData());
            comando.setDouble(2, servicoPrestado.getValorCobrado());
            comando.setInt(3, servicoPrestado.getPet().getId());
            comando.setInt(4, servicoPrestado.getServico().getId());
            comando.setInt(5, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar serviço prestado.", e);
        }
    }

    @Override
    public boolean remover(int id) {
        String sql = """
        DELETE FROM servico_prestado
        WHERE id = ?
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover serviço prestado.", e);
        }
    }

    // Monta o ServicoPrestado, com Pet, Cliente e Servico, a partir da linha atual da consulta
    private ServicoPrestado montarServicoPrestado(ResultSet resultado) throws SQLException {
        Cliente cliente = new Cliente(
            resultado.getInt("cliente_id"),
            resultado.getString("cliente_nome"),
            resultado.getString("cliente_telefone")
        );
        Pet pet = new Pet(
            resultado.getInt("pet_id"),
            resultado.getString("pet_nome"),
            Especie.valueOf(resultado.getString("especie")),
            resultado.getString("raca"),
            cliente,
            resultado.getObject("nascimento", LocalDate.class)
        );

        int idServico = resultado.getInt("servico_id");
        String descricao = resultado.getString("descricao");
        double valor = resultado.getDouble("valor");
        Servico servico;
        if (resultado.getString("tipo").equals("INTERNO")) {
            servico = new ServicoInterno(idServico, descricao, valor, resultado.getString("crmv"));
        } else {
            servico = new ServicoExterno(idServico, descricao, valor, resultado.getDouble("valor_terceirizado"));
        }

        return new ServicoPrestado(
            resultado.getInt("id"),
            resultado.getObject("data", LocalDate.class),
            resultado.getDouble("valor_cobrado"),
            pet,
            servico
        );
    }

    public ArrayList<ServicoPrestado> buscarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {

        ArrayList<ServicoPrestado> resultado = new ArrayList<>();
        ArrayList<ServicoPrestado> servicoPrestados = listar();

        for (int i = 0; i < servicoPrestados.size(); i++) {
            LocalDate data = servicoPrestados.get(i).getData();

            if (!data.isBefore(dataInicio) && !data.isAfter(dataFim)) {
                resultado.add(servicoPrestados.get(i));
            }
        }

        return resultado;
    }

    public ArrayList<Pet> buscarBichosPorNomeDono(String nomeDono) {
        ArrayList<Pet> resultado = new ArrayList<>();
        ArrayList<ServicoPrestado> servicoPrestados = listar();

        for (int i = 0; i < servicoPrestados.size(); i++) {
            Pet pet = servicoPrestados.get(i).getPet();

            if (pet.getCliente().getNome().equalsIgnoreCase(nomeDono)) {
                if (!resultado.contains(pet)) { //evita duplicar o pet
                    resultado.add(pet);
                }
            }
        }

        return resultado;
    }

    public ArrayList<ServicoPrestado> buscarPorCliente(Cliente cliente){
        ArrayList<ServicoPrestado> resultado = new ArrayList<>();
        ArrayList<ServicoPrestado> servicoPrestados = listar();

        for (int i = 0; i < servicoPrestados.size(); i++) {
            if(servicoPrestados.get(i).getNomeDonoPet().equalsIgnoreCase(cliente.getNome())){ //reaproveitei o metodo usado em buscarBichosPorNomeDono
               resultado.add(servicoPrestados.get(i));
            }
        }
        return resultado;
    }

    public double maiorValorPorCliente(Cliente cliente) {
        double maior = 0;
        ArrayList<ServicoPrestado> servicoPrestados = listar();

        for (int i = 0; i < servicoPrestados.size(); i++) {
            ServicoPrestado servico = servicoPrestados.get(i);

            if (servico.getNomeDonoPet().equalsIgnoreCase(cliente.getNome())) {
                if (servico.getValorCobrado() > maior) {
                    maior = servico.getValorCobrado();
                }
            }
        }

        return maior;
    }
}
