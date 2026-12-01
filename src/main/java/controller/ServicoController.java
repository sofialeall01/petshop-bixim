package controller;

import model.Servico;
import model.ServicoExterno;
import model.ServicoInterno;
import service.ServicoService;

import java.util.ArrayList;

public class ServicoController {

    private ServicoService service;

    public ServicoController(ServicoService service) {
        this.service = service;
    }

    public void adicionar(int id, String descricao, double valor, String responsavel, double valorTerceirizado) {
        Servico servico;
        if (responsavel == null || responsavel.isBlank()) {
            servico = new ServicoExterno(
                    id,
                    descricao,
                    valor,
                    valorTerceirizado);
        } else {
            servico = new ServicoInterno(
                    id,
                    descricao,
                    valor,
                    responsavel);
        }
        this.service.adicionar(servico);
    }

    public ArrayList<Servico> listar() {
        return this.service.listar();
    }

    public Servico buscar(int id) {
        return this.service.buscar(id);
    }

    public boolean remover(int id) {
        return this.service.remover(id);
    }
}
