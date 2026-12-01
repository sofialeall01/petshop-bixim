package service;

import model.Cliente;
import repository.Repository;

import java.util.ArrayList;

public class ClienteService {

    private Repository<Cliente> repository;

    public ClienteService(Repository<Cliente> repository) {
        this.repository = repository;
    }

    public void adicionar(Cliente cliente) {
        repository.adicionar(cliente);
    }

    public Cliente buscar(int id) {
        return repository.buscarPorId(id);
    }

    public ArrayList<Cliente> listar() {
        return repository.listar();
    }

    public boolean alterar(int id, Cliente cliente) {
        return repository.alterar(id, cliente);
    }

    public boolean remover(int id) {
        return repository.remover(id);
    }
}
