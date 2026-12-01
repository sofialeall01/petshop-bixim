package service;

import enumerator.Especie;
import model.Cliente;
import model.Pet;
import repository.Repository;

import java.time.LocalDate;
import java.util.ArrayList;

public class PetService {

    private Repository<Pet> repository;
    private Repository<Cliente> repositoryCliente;

    public PetService(Repository<Pet> repository, Repository<Cliente> repositoryCliente) {
        this.repository = repository;
        this.repositoryCliente = repositoryCliente;
    }

    public void adicionar(int id, String nome, Especie especie, String raca, LocalDate nascimento, int idCliente) {
        Cliente dono = repositoryCliente.buscarPorId(idCliente);

        // Regra: um pet não pode existir sem um cliente
        if (dono == null) {
            throw new IllegalArgumentException("Cliente não encontrado!");
        }

        repository.adicionar(new Pet(id, nome, especie, raca, dono, nascimento));
    }

    public Pet buscar(int id) {
        return repository.buscarPorId(id);
    }

    public ArrayList<Pet> listar() {
        return repository.listar();
    }

    public boolean alterar(int id, Pet pet) {
        return repository.alterar(id, pet);
    }

    public boolean remover(int id) {
        return repository.remover(id);
    }
}
