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

        UiCmdCliente uiCmdCliente = new UiCmdCliente(clienteController);
        UiCmdPet uiCmdPet = new UiCmdPet(petController, clienteController);
        UiCmdServico uiCmdServico = new UiCmdServico(servicoController);
        UiCmdServicoPrestado uiCmdServicoPrestado = new UiCmdServicoPrestado(servicoPrestadoController, clienteController);


        UI_Cmd uiCmd =
                new UI_Cmd(
                        uiCmdCliente,
                        uiCmdPet,
                        uiCmdServico,
                        uiCmdServicoPrestado
                );
        uiCmd.iniciar();
    }
}