package controller;

import enumerator.Especie;
import model.Pet;
import service.PetService;

import java.time.LocalDate;
import java.util.ArrayList;

public class PetController {

    private PetService service;

    public PetController(PetService service) {
        this.service = service;
    }

    public void adicionar(int id, String nome, Especie especie, String raca, LocalDate nascimento, int idCliente){
        this.service.adicionar(id, nome, especie, raca, nascimento, idCliente);
    }

    public ArrayList<Pet> listar(){
        return this.service.listar();
    }

    public Pet buscar(int id){
        return this.service.buscar(id);
    }

    public boolean remover(int id){
        return this.service.remover(id);
    }
}
