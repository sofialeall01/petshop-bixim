package controller;

import java.util.ArrayList;

import model.Cliente;
import service.ClienteService;

public class ClienteController {
    private ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    public Cliente buscar(int id){
        return this.service.buscar(id);
    }

    public ArrayList<Cliente> listar(){
        return this.service.listar();
    }

    public boolean remover(int id){
        return this.service.remover(id);
    }

    public void adicionar( int id, String nome,String telefone){
        Cliente c1 = new Cliente(id, nome, telefone);
        this.service.adicionar(c1);
    }
}
