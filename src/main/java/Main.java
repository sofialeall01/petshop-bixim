/*
Sofia Maria de Jesus Leal
Camily Leal Silva
 */
import controller.ClienteController;
import controller.PetController;
import controller.ServicoController;
import controller.ServicoPrestadoController;
import model.Cliente;
import model.Pet;
import model.Servico;
import model.ServicoPrestado;
import repository.mysql.ClienteRepositoryMysql;
import repository.mysql.PetRepositoryMysql;
import repository.Repository;
import repository.mysql.ServicoPrestadoRepositoryMysql;
import repository.mysql.ServicoRepositoryMysql;
import service.ServicoPrestadoService;
import visao.cmd.*;
import visao.gui.*;


public class Main {
    public static void main(String[] args) {

        // Repositories: declarados pela interface
        ClienteRepositoryMysql clienteRepository = new ClienteRepositoryMysql();
        PetRepositoryMysql petRepository = new PetRepositoryMysql();
        ServicoRepositoryMysql servicoRepository = new ServicoRepositoryMysql();
        ServicoPrestadoRepositoryMysql servicoPrestadoRepository = new ServicoPrestadoRepositoryMysql();
        ServicoPrestadoService servicoPrestadoService = new service.ServicoPrestadoService(servicoPrestadoRepository,petRepository, servicoRepository);

        //carregar dados
        clienteRepository.carregarDados("dados/clientes.txt");
        petRepository.carregarDados("dados/pets.txt", clienteRepository);
        servicoRepository.carregarDados("dados/servicos.txt");
        servicoPrestadoRepository.carregarDados("dados/servicosPrestados.txt");


        ClienteController clienteController = new ClienteController(clienteRepository);
        PetController petController = new PetController(petRepository, clienteRepository);
        ServicoController servicoController = new ServicoController(servicoRepository);
        ServicoPrestadoController servicoPrestadoController = new ServicoPrestadoController(petRepository, servicoRepository ,servicoPrestadoService);

        // Interface gráfica (Swing). Para voltar ao terminal, use UI_Cmd com os UiCmd*.
        UI_Gui uiGui =
                new UI_Gui(
                        new UiGuiCliente(clienteController),
                        new UiGuiPet(petController, clienteController),
                        new UiGuiServico(servicoController),
                        new UiGuiServicoPrestado(servicoPrestadoController, clienteController)
                );
        uiGui.iniciar();
        System.exit(0);
    }
}