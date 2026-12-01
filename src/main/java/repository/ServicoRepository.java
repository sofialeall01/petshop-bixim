package repository;

import model.Servico;
import model.ServicoExterno;
import model.ServicoInterno;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ServicoRepository implements Repository<Servico>
{
    @Override
    public void adicionar(Servico servico) {
        String sql = """
        INSERT INTO servico
        (id, descricao, valor, tipo, crmv, valor_terceirizado)
        VALUES (?, ?, ?, ?, ?, ?)
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setInt(1, servico.getId());
            comando.setString(2, servico.getDescricao());
            comando.setDouble(3, servico.getValor());
            preencherDadosDoTipo(comando, 4, servico);
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir serviço.", e);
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
    public boolean alterar(int id, Servico servico) {
        String sql = """
        UPDATE servico
        SET descricao = ?, valor = ?, tipo = ?, crmv = ?, valor_terceirizado = ?
        WHERE id = ?
        """;
        try (
            Connection conexao = Conexao.getConexao();
            PreparedStatement comando = conexao.prepareStatement(sql)
        ) {
            comando.setString(1, servico.getDescricao());
            comando.setDouble(2, servico.getValor());
            preencherDadosDoTipo(comando, 3, servico);
            comando.setInt(6, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar serviço.", e);
        }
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

    // Preenche tipo, crmv e valor_terceirizado, nessa ordem, a partir da posição informada
    private void preencherDadosDoTipo(PreparedStatement comando, int posicao, Servico servico) throws SQLException {
        if (servico instanceof ServicoInterno) {
            comando.setString(posicao, "INTERNO");
            comando.setString(posicao + 1, ((ServicoInterno) servico).getCrmv());
            comando.setObject(posicao + 2, null);
        } else {
            comando.setString(posicao, "EXTERNO");
            comando.setString(posicao + 1, null);
            comando.setDouble(posicao + 2, ((ServicoExterno) servico).getValorterceirizado());
        }
    }

    // A coluna tipo indica qual classe filha de Servico deve ser criada
    private Servico montarServico(ResultSet resultado) throws SQLException {
        int id = resultado.getInt("id");
        String descricao = resultado.getString("descricao");
        double valor = resultado.getDouble("valor");

        if (resultado.getString("tipo").equals("INTERNO")) {
            return new ServicoInterno(id, descricao, valor, resultado.getString("crmv"));
        }
        return new ServicoExterno(id, descricao, valor, resultado.getDouble("valor_terceirizado"));
    }
}
