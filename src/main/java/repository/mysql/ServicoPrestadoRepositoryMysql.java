package repository.mysql;

import enumerator.Especie;
import model.Cliente;
import model.Pet;
import model.Servico;
import model.ServicoExterno;
import model.ServicoInterno;
import model.ServicoPrestado;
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
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ServicoPrestadoRepositoryMysql implements Repository<ServicoPrestado>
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

        if (id == 0) {
            return null;
        }

        String sql = """
        SELECT
            id,
            data,
            valor_cobrado,
            id_pet,
            id_servico
        FROM servico_prestado
        WHERE id = ?
    """;

        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {

            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {

                    // Recupera o Pet associado ao serviço prestado
                    Repository<Pet> repositoryPet = new PetRepositoryMysql();

                    Pet pet = repositoryPet.buscarPorId(
                            resultado.getInt("id_pet")
                    );

                    // Recupera o Serviço associado ao serviço prestado
                    Repository<Servico> repositoryServico = new ServicoRepositoryMysql();

                    Servico servico = repositoryServico.buscarPorId(
                            resultado.getInt("id_servico")
                    );

                    // Monta o objeto ServicoPrestado
                    ServicoPrestado servicoPrestado = new ServicoPrestado(
                            resultado.getInt("id"),
                            resultado.getDate("data").toLocalDate(),
                            resultado.getDouble("valor_cobrado"),
                            pet,
                            servico
                    );

                    return servicoPrestado;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao buscar serviço prestado por ID.",
                    e
            );
        }

        return null;
    }

    @Override
    public ArrayList<ServicoPrestado> listar() {

        ArrayList<ServicoPrestado> servicosPrestados = new ArrayList<>();

        String sql = """
        SELECT
            id,
            data,
            valor_cobrado,
            id_pet,
            id_servico
        FROM servico_prestado
    """;

        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()
        ) {

            // Primeiro lê todas as linhas (buscar pet/serviço fecha a conexão)
            List<Object[]> linhas = new ArrayList<>();
            while (resultado.next()) {
                linhas.add(new Object[] {
                        resultado.getInt("id"),
                        resultado.getDate("data").toLocalDate(),
                        resultado.getDouble("valor_cobrado"),
                        resultado.getInt("id_pet"),
                        resultado.getInt("id_servico")
                });
            }

            // Depois busca o pet e o serviço de cada linha
            Repository<Pet> repositoryPet = new PetRepositoryMysql();
            Repository<Servico> repositoryServico = new ServicoRepositoryMysql();
            for (Object[] linha : linhas) {
                Pet pet = repositoryPet.buscarPorId((int) linha[3]);
                Servico servico = repositoryServico.buscarPorId((int) linha[4]);
                servicosPrestados.add(new ServicoPrestado(
                        (int) linha[0],
                        (java.time.LocalDate) linha[1],
                        (double) linha[2],
                        pet,
                        servico
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao listar serviços prestados.",
                    e
            );
        }

        return servicosPrestados;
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


    public ArrayList<ServicoPrestado> buscarPorPeriodo(
            LocalDate dataInicio, LocalDate dataFim) {

        ArrayList<ServicoPrestado> resultado = new ArrayList<>();

        Repository<Pet> repositoryPet = new PetRepositoryMysql();
        Repository<Servico> repositoryServico = new ServicoRepositoryMysql();

        String sql = """
        SELECT id, data, valor_cobrado, id_pet, id_servico
        FROM servico_prestado
        WHERE data BETWEEN ? AND ?
    """;

        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {

            comando.setDate(1, java.sql.Date.valueOf(dataInicio));
            comando.setDate(2, java.sql.Date.valueOf(dataFim));

            try (ResultSet rs = comando.executeQuery()) {

                while (rs.next()) {

                    Pet pet = repositoryPet.buscarPorId(rs.getInt("id_pet"));

                    Servico servico = repositoryServico.buscarPorId(
                            rs.getInt("id_servico")
                    );

                    ServicoPrestado servicoPrestado = new ServicoPrestado(
                            rs.getInt("id"),
                            rs.getDate("data").toLocalDate(),
                            rs.getDouble("valor_cobrado"),
                            pet,
                            servico
                    );

                    resultado.add(servicoPrestado);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao buscar serviços prestados por período.", e
            );
        }

        return resultado;
    }

    public ArrayList<Pet> buscarBichosPorNomeDono(String nomeDono) {

        ArrayList<Pet> pets = new ArrayList<>();

        Repository<Pet> repositoryPet = new PetRepositoryMysql();

        String sql = """
        SELECT DISTINCT p.id
        FROM servico_prestado sp
        INNER JOIN pet p ON sp.id_pet = p.id
        INNER JOIN cliente c ON p.id_cliente = c.id
        WHERE c.nome LIKE ?
    """;

        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {

            comando.setString(1, "%" + nomeDono + "%");

            try (ResultSet resultado = comando.executeQuery()) {

                // Lê os ids primeiro (buscar o pet fecha a conexão)
                List<Integer> ids = new ArrayList<>();
                while (resultado.next()) {
                    ids.add(resultado.getInt("id"));
                }
                resultado.close();
                for (int id : ids) {
                    Pet pet = repositoryPet.buscarPorId(id);
                    if (pet != null) {
                        pets.add(pet);
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao buscar pets pelo nome do dono.",
                    e
            );
        }

        return pets;
    }
    public ArrayList<ServicoPrestado> buscarPorCliente(Cliente cliente) {

        ArrayList<ServicoPrestado> servicosPrestados = new ArrayList<>();

        Repository<Pet> repositoryPet = new PetRepositoryMysql();
        Repository<Servico> repositoryServico = new ServicoRepositoryMysql();

        String sql = """
        SELECT
            sp.id,
            sp.data,
            sp.valor_cobrado,
            sp.id_pet,
            sp.id_servico
        FROM servico_prestado sp
        INNER JOIN pet p ON sp.id_pet = p.id
        INNER JOIN cliente c ON p.id_cliente = c.id
        WHERE c.id = ?
    """;

        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {

            comando.setInt(1, cliente.getId());

            try (ResultSet resultado = comando.executeQuery()) {

                // Lê todas as linhas primeiro (buscar pet/serviço fecha a conexão)
                List<Object[]> linhas = new ArrayList<>();
                while (resultado.next()) {
                    linhas.add(new Object[] {
                            resultado.getInt("id"),
                            resultado.getDate("data").toLocalDate(),
                            resultado.getDouble("valor_cobrado"),
                            resultado.getInt("id_pet"),
                            resultado.getInt("id_servico")
                    });
                }
                for (Object[] linha : linhas) {
                    Pet pet = repositoryPet.buscarPorId((int) linha[3]);
                    Servico servico = repositoryServico.buscarPorId((int) linha[4]);
                    servicosPrestados.add(new ServicoPrestado(
                            (int) linha[0],
                            (java.time.LocalDate) linha[1],
                            (double) linha[2],
                            pet,
                            servico
                    ));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao buscar serviços prestados por cliente.",
                    e
            );
        }

        return servicosPrestados;
    }

    public double maiorValorPorCliente(Cliente cliente) {

        String sql = """
        SELECT MAX(sp.valor_cobrado) AS maior_valor
        FROM servico_prestado sp
        INNER JOIN pet p ON sp.id_pet = p.id
        INNER JOIN cliente c ON p.id_cliente = c.id
        WHERE c.id = ?
    """;

        try (
                Connection conexao = Conexao.getConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {

            comando.setInt(1, cliente.getId());

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getDouble("maior_valor");
                }

            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao buscar o maior valor por cliente.",
                    e
            );
        }

        return 0.0;
    }
    public void carregarDados(String caminhoArquivo) {

        File arquivo = new File(caminhoArquivo);

        DateTimeFormatter formato = DateTimeFormatter
                .ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

        try (Scanner scanner = new Scanner(arquivo, "UTF-8")) {

            Repository<Pet> petRepository = new PetRepositoryMysql();
            Repository<Servico> servicoRepository = new ServicoRepositoryMysql();

            while (scanner.hasNextLine()) {

                String linha = scanner.nextLine();
                String[] dados = linha.split(",");

                int id = Integer.parseInt(dados[0].trim());

                LocalDate data = LocalDate.parse(dados[1].trim(), formato);

                double valorCobrado = Double.parseDouble(dados[2].trim());

                int idServico = Integer.parseInt(dados[3].trim());

                int idPet = Integer.parseInt(dados[4].trim());

                Pet pet = petRepository.buscarPorId(idPet);

                Servico servico = servicoRepository.buscarPorId(idServico);

                if (pet != null && servico != null) {

                    ServicoPrestado servicoPrestado =
                            new ServicoPrestado(id, data, valorCobrado, pet, servico);

                    adicionar(servicoPrestado);

                } else {
                    System.out.println("Pet ou Serviço não encontrado! ID: " + id);
                }
            }

            System.out.println("Dados de serviços prestados carregados com sucesso!");

        } catch (FileNotFoundException e) {
            System.out.println("Arquivo não encontrado: " + e.getMessage());

        } catch (DateTimeParseException e) {
            System.out.println("Erro no formato da data: " + e.getMessage());

        } catch (NumberFormatException e) {
            System.out.println("Erro na conversão de números: " + e.getMessage());

        }
    }
}
