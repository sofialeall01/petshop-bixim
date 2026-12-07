package repository;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

import model.Servico;
import model.ServicoExterno;
import model.ServicoInterno;

public class ServicoRepository implements Repository<Servico>{
    private ArrayList<Servico> servicos;

    public ServicoRepository() {
        this.servicos = new ArrayList<>();
    }

    public Servico buscarPorId(int id){
        for (int i = 0; i < servicos.size(); i++) {
            Servico s = servicos.get(i);
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    public ArrayList<Servico> listar(){
        return servicos;
    }

    public void adicionar(Servico servico){
        // ddiciona o objeto diretamente no final do ArrayList
        this.servicos.add(servico);
    }

    public boolean remover(int id) {
        for (int i = 0; i < servicos.size(); i++) {
            Servico s = servicos.get(i);

            if (s.getId() == id) {
                //funçao nativa do arraylist para remover
                servicos.remove(i);
                return true; // Achou, removeu e encerra a função retornando true
            }
        }
        // Se o loop terminar e não achar o ID, retorna false
        return false;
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
                    servico = new ServicoInterno(id, descricao, valor, dadoExtra);
                } else {
                    double valorTerceirizado = Double.parseDouble(dadoExtra);
                    servico = new ServicoExterno(id, descricao, valor, valorTerceirizado);
                }

                // Chama o método adicionar da própria classe ServicoRepository
                this.adicionar(servico);
            }

            System.out.println("Dados de servicos carregados com sucesso!");

        } catch (FileNotFoundException e) {
            System.out.println("Arquivo não encontrado: " + e.getMessage());
        }
    }


}

