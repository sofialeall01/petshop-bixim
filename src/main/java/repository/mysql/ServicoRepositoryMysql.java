package repository.mysql;

import model.Servico;
import model.ServicoExterno;
import model.ServicoInterno;
import repository.Repository;

import java.io.File;
import java.io.FileNotFoundException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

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

        if (id <= 0) {
            return null;
        }

        String sql = """
        SELECT
            s.id,
            s.descricao,
            s.valor,
            si.crmv,
            se.valor_terceirizado
        FROM servico s
        LEFT JOIN servico_interno si ON s.id = si.id
        LEFT JOIN servico_externo se ON s.id = se.id
        WHERE s.id = ?
    """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {

                    int idServico = resultado.getInt("id");
                    String descricao = resultado.getString("descricao");
                    double valor = resultado.getDouble("valor");

                    String crmv = resultado.getString("crmv");

                    if (crmv != null) {

                        return new ServicoInterno(
                                idServico,
                                descricao,
                                valor,
                                crmv
                        );

                    } else {

                        double valorTerceirizado =
                                resultado.getDouble("valor_terceirizado");

                        return new ServicoExterno(
                                idServico,
                                descricao,
                                valor,
                                valorTerceirizado
                        );
                    }
                }

            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar serviço por ID.", e);
        }

        return null;
    }

    @Override
    public ArrayList<Servico> listar() {

        ArrayList<Servico> servicos = new ArrayList<>();

        String sql = """
        SELECT
            s.id,
            s.descricao,
            s.valor,
            si.crmv,
            se.valor_terceirizado
        FROM servico s
        LEFT JOIN servico_interno si ON s.id = si.id
        LEFT JOIN servico_externo se ON s.id = se.id
    """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {

                int id = resultado.getInt("id");
                String descricao = resultado.getString("descricao");
                double valor = resultado.getDouble("valor");

                String crmv = resultado.getString("crmv");

                if (crmv != null) {

                    ServicoInterno servicoInterno = new ServicoInterno(
                            id,
                            descricao,
                            valor,
                            crmv
                    );

                    servicos.add(servicoInterno);

                } else {

                    double valorTerceirizado =
                            resultado.getDouble("valor_terceirizado");

                    ServicoExterno servicoExterno = new ServicoExterno(
                            id,
                            descricao,
                            valor,
                            valorTerceirizado
                    );

                    servicos.add(servicoExterno);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar serviços.", e);
        }

        return servicos;
    }


    @Override
    public boolean remover(int id) {

        String sqlInterno = """
        DELETE FROM servico_interno
        WHERE id = ?
    """;

        String sqlExterno = """
        DELETE FROM servico_externo
        WHERE id = ?
    """;

        String sqlServico = """
        DELETE FROM servico
        WHERE id = ?
    """;

        try (Connection conexao = Conexao.getConexao()) {

            conexao.setAutoCommit(false);

            try {

                // 1. Remover da tabela servico_interno
                try (PreparedStatement comando =
                             conexao.prepareStatement(sqlInterno)) {

                    comando.setInt(1, id);
                    comando.executeUpdate();
                }

                // 2. Remover da tabela servico_externo
                try (PreparedStatement comando =
                             conexao.prepareStatement(sqlExterno)) {

                    comando.setInt(1, id);
                    comando.executeUpdate();
                }

                // 3. Remover da tabela servico
                try (PreparedStatement comando =
                             conexao.prepareStatement(sqlServico)) {

                    comando.setInt(1, id);

                    int linhasAfetadas = comando.executeUpdate();

                    if (linhasAfetadas == 0) {
                        conexao.rollback();
                        return false;
                    }
                }

                conexao.commit();
                return true;

            } catch (SQLException e) {
                conexao.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover serviço.", e);
        }
    }

    public void carregarDados(String caminhoArquivo) {

        File arquivo = new File(caminhoArquivo);

        try (Scanner scanner = new Scanner(arquivo, "UTF-8")) {

            while (scanner.hasNextLine()) {

                String linha = scanner.nextLine();

                if (linha.trim().isEmpty()) {
                    continue;
                }

                String[] dados = linha.split(",");

                int id = Integer.parseInt(dados[0].trim());
                String descricao = dados[1].trim();
                double valor = Double.parseDouble(dados[2].trim());
                String dadoExtra = dados[3].trim();

                Servico servico;

                if (dadoExtra.matches(".*[A-Za-z].*")) {

                    servico = new ServicoInterno(
                            id,
                            descricao,
                            valor,
                            dadoExtra
                    );

                } else {

                    double valorTerceirizado =
                            Double.parseDouble(dadoExtra);

                    servico = new ServicoExterno(
                            id,
                            descricao,
                            valor,
                            valorTerceirizado
                    );
                }

                // Salva o serviço no banco de dados MySQL
                this.adicionar(servico);
            }

            System.out.println("Dados de serviços carregados com sucesso!");

        } catch (FileNotFoundException e) {

            System.out.println("Arquivo não encontrado: " + e.getMessage());

        } catch (NumberFormatException e) {

            System.out.println("Erro na conversão de números: " + e.getMessage());
        }
    }


}
