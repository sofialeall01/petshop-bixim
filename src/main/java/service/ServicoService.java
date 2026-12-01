package service;

import model.Servico;
import repository.Repository;

import java.util.ArrayList;

public class ServicoService {

    private Repository<Servico> repository;

    public ServicoService(Repository<Servico> repository) {
        this.repository = repository;
    }

    public void adicionar(Servico servico) {
        repository.adicionar(servico);
    }

    public Servico buscar(int id) {
        return repository.buscarPorId(id);
    }

    public ArrayList<Servico> listar() {
        return repository.listar();
    }

    public boolean alterar(int id, Servico servico) {
        return repository.alterar(id, servico);
    }

    public boolean remover(int id) {
        return repository.remover(id);
    }
}
